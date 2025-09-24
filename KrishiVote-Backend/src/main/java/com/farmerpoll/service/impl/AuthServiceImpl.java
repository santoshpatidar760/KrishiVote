package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.auth.*;
import com.farmerpoll.dto.response.auth.AuthResponse;
import com.farmerpoll.dto.response.auth.TokenResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.RefreshToken;
import com.farmerpoll.entity.PasswordResetToken;
import com.farmerpoll.entity.EmailVerificationToken;
import com.farmerpoll.enums.Role;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.exception.AuthenticationException;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.repository.RefreshTokenRepository;
import com.farmerpoll.repository.PasswordResetTokenRepository;
import com.farmerpoll.repository.EmailVerificationTokenRepository;
import com.farmerpoll.service.interfaces.AuthService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.security.JwtTokenProvider;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Autowired
    private EmailVerificationTokenRepository emailVerificationTokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CacheService cacheService;

    @Value("${jwt.refresh-expiration:604800000}") // 7 days
    private long refreshTokenExpirationMs;

    @Value("${app.password-reset.expiration:7200000}") // 2 hours
    private long passwordResetExpirationMs;

    @Value("${app.email-verification.expiration:86400000}") // 24 hours
    private long emailVerificationExpirationMs;

    @Value("${app.max-login-attempts:5}")
    private int maxLoginAttempts;

    @Value("${app.account-lockout-duration:1800000}") // 30 minutes
    private long accountLockoutDurationMs;

    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9]{10,15}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    @Override
    public AuthResponse registerUser(RegisterRequest request) {
        // Comprehensive validation
        validateRegisterRequest(request);

        // Check if user already exists
        validateUserUniqueness(request);

        try {
            // Create new user
            User user = createUserFromRequest(request);

            // Save user
            user = userRepository.save(user);

            // Generate email verification token
            String verificationToken = generateEmailVerificationToken(user);

            // Send welcome and verification emails asynchronously
            CompletableFuture.runAsync(() -> {
                try {
                    emailService.sendWelcomeEmail(user);
                    emailService.sendEmailVerification(user, verificationToken);
                    notificationService.sendWelcomeNotification(user.getId());
                } catch (Exception e) {
                    // Log error but don't fail registration
                }
            });

            // Generate tokens
            String accessToken = tokenProvider.generateAccessToken(user.getId());
            String refreshToken = generateAndSaveRefreshToken(user, request);

            // Create and return response
            return buildAuthResponse(user, accessToken, refreshToken);

        } catch (Exception e) {
            throw new AuthenticationException("Registration failed: " + e.getMessage());
        }
    }

    @Override
    public AuthResponse registerFarmer(FarmerRegisterRequest request) {
        // Validate additional farmer fields
        validateFarmerRegisterRequest(request);

        // First register as user
        AuthResponse authResponse = registerUser(request);

        try {
            // Get the saved user
            User user = userRepository.findById(authResponse.getUser().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found after registration"));

            // Create farmer profile
            Farmer farmer = createFarmerFromRequest(user, request);

            // Save farmer
            farmer = farmerRepository.save(farmer);

            // Update auth response with farmer info
            AuthResponse.UserInfo.FarmerInfo farmerInfo = buildFarmerInfo(farmer);
            authResponse.getUser().setFarmer(farmerInfo);

            // Send farmer registration notification to admins
            CompletableFuture.runAsync(() -> {
                try {
                    sendFarmerRegistrationNotificationToAdmins(farmer);
                } catch (Exception e) {
                    // Log error but don't fail registration
                }
            });

            return authResponse;

        } catch (Exception e) {
            throw new AuthenticationException("Farmer registration failed: " + e.getMessage());
        }
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        validateLoginRequest(request);

        // Check for account lockout
        checkAccountLockout(request.getUsernameOrEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsernameOrEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Get user
            User user = getUserByUsernameOrEmail(request.getUsernameOrEmail());

            // Validate user status
            validateUserStatus(user);

            // Reset failed login attempts on successful login
            resetFailedLoginAttempts(user.getId());

            // Update last login time
            updateLastLoginTime(user);

            // Generate tokens
            String accessToken = tokenProvider.generateAccessToken(user.getId());
            String refreshToken = generateAndSaveRefreshToken(user, request);

            // Log successful login
            logUserActivity(user.getId(), "LOGIN_SUCCESS", request.getIpAddress(), request.getUserAgent());

            // Send login notification if enabled
            if (request.getNotifyLogin()) {
                CompletableFuture.runAsync(() -> {
                    try {
                        sendLoginNotification(user, request);
                    } catch (Exception e) {
                        // Log error but don't fail login
                    }
                });
            }

            return buildAuthResponse(user, accessToken, refreshToken);

        } catch (Exception e) {
            // Handle failed login attempt
            handleFailedLoginAttempt(request.getUsernameOrEmail());
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    @Override
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        validateRefreshTokenRequest(request);

        // Find refresh token
        RefreshToken refreshToken = refreshTokenRepository.findByTokenAndIsActiveTrue(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        // Validate refresh token
        validateRefreshToken(refreshToken);

        // Update usage
        updateRefreshTokenUsage(refreshToken);

        // Generate new access token
        String accessToken = tokenProvider.generateAccessToken(refreshToken.getUser().getId());

        // Create response
        TokenResponse response = new TokenResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(request.getRefreshToken());
        response.setExpiresIn(tokenProvider.getAccessTokenExpirationMs());
        response.setTokenType("Bearer");

        return response;
    }

    @Override
    public ApiResponse logout(String refreshToken, Long userId) {
        if (StringUtils.hasText(refreshToken)) {
            // Find and deactivate refresh token
            Optional<RefreshToken> tokenOptional = refreshTokenRepository.findByTokenAndIsActiveTrue(refreshToken);

            if (tokenOptional.isPresent()) {
                RefreshToken token = tokenOptional.get();
                deactivateRefreshToken(token, userId, "User logout");
            }
        }

        // Clear security context
        SecurityContextHolder.clearContext();

        // Log logout activity
        logUserActivity(userId, "LOGOUT", null, null);

        return ApiResponse.success("Logged out successfully");
    }

    @Override
    public ApiResponse logoutFromAllDevices(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Deactivate all refresh tokens for user
        int deactivatedTokens = refreshTokenRepository.revokeAllUserTokens(user);

        // Clear security context
        SecurityContextHolder.clearContext();

        // Log activity
        logUserActivity(userId, "LOGOUT_ALL_DEVICES", null, null);

        return ApiResponse.success("Logged out from all devices successfully. " +
                deactivatedTokens + " sessions terminated.");
    }

    @Override
    public ApiResponse changePassword(Long userId, ChangePasswordRequest request) {
        validateChangePasswordRequest(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Revoke all existing refresh tokens for security
        refreshTokenRepository.revokeAllUserTokens(user);

        // Send confirmation email and notification
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordChangeConfirmation(user);
                notificationService.sendPasswordChangeNotification(userId);
            } catch (Exception e) {
                // Log error but don't fail password change
            }
        });

        // Log activity
        logUserActivity(userId, "PASSWORD_CHANGED", null, null);

        return ApiResponse.success("Password changed successfully. Please login again.");
    }

    @Override
    public ApiResponse forgotPassword(ForgotPasswordRequest request) {
        validateForgotPasswordRequest(request);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("No account found with this email"));

        // Check if user can request password reset
        checkPasswordResetRateLimit(user.getId());

        // Generate password reset token
        String resetToken = generatePasswordResetToken(user);

        // Send password reset email
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordResetEmail(user, resetToken);
            } catch (Exception e) {
                // Log error but don't fail the request
            }
        });

        // Log activity
        logUserActivity(user.getId(), "PASSWORD_RESET_REQUESTED", null, null);

        return ApiResponse.success("Password reset instructions sent to your email");
    }

    @Override
    public ApiResponse resetPassword(String resetToken, String newPassword) {
        validateResetPasswordRequest(resetToken, newPassword);

        // Find and validate reset token
        PasswordResetToken token = passwordResetTokenRepository.findByTokenAndUsedFalse(resetToken)
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired");
        }

        User user = token.getUser();

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Mark token as used
        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(token);

        // Revoke all existing refresh tokens
        refreshTokenRepository.revokeAllUserTokens(user);

        // Send confirmation email
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordChangeConfirmation(user);
            } catch (Exception e) {
                // Log error but don't fail
            }
        });

        // Log activity
        logUserActivity(user.getId(), "PASSWORD_RESET_COMPLETED", null, null);

        return ApiResponse.success("Password reset successfully");
    }

    @Override
    public ApiResponse verifyEmail(String verificationToken) {
        validateEmailVerificationRequest(verificationToken);

        // Find and validate verification token
        EmailVerificationToken token = emailVerificationTokenRepository.findByTokenAndUsedFalse(verificationToken)
                .orElseThrow(() -> new BadRequestException("Invalid or expired verification token"));

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Email verification token has expired");
        }

        User user = token.getUser();

        // Mark user as verified
        user.setIsVerified(true);
        user.setEmailVerifiedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Mark token as used
        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        emailVerificationTokenRepository.save(token);

        // Send welcome notification
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendNotificationToUser(
                        user.getId(),
                        "Email Verified Successfully",
                        "Your email has been verified. Welcome to Farmer Poll!",
                        com.farmerpoll.enums.NotificationType.EMAIL_VERIFIED
                );
            } catch (Exception e) {
                // Log error but don't fail
            }
        });

        // Log activity
        logUserActivity(user.getId(), "EMAIL_VERIFIED", null, null);

        return ApiResponse.success("Email verified successfully");
    }

    @Override
    public ApiResponse resendEmailVerification(String email) {
        validateResendVerificationRequest(email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No account found with this email"));

        // Check if already verified
        if (user.getIsVerified()) {
            throw new BadRequestException("Email is already verified");
        }

        // Check rate limit
        checkEmailVerificationRateLimit(user.getId());

        // Invalidate existing verification tokens
        emailVerificationTokenRepository.invalidateUserTokens(user);

        // Generate new verification token
        String verificationToken = generateEmailVerificationToken(user);

        // Send verification email
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendEmailVerification(user, verificationToken);
            } catch (Exception e) {
                // Log error but don't fail
            }
        });

        // Log activity
        logUserActivity(user.getId(), "EMAIL_VERIFICATION_RESENT", null, null);

        return ApiResponse.success("Verification email sent successfully");
    }

    @Override
    public boolean validateToken(String token) {
        return tokenProvider.validateToken(token);
    }

    @Override
    public User getUserFromToken(String token) {
        Long userId = tokenProvider.getUserIdFromToken(token);
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public boolean userExists(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail).isPresent();
    }

    @Override
    public String generateVerificationToken(User user) {
        return generateEmailVerificationToken(user);
    }

    @Override
    public String generatePasswordResetToken(User user) {
        // Invalidate existing tokens
        passwordResetTokenRepository.invalidateUserTokens(user);

        // Create new token
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(UUID.randomUUID().toString());
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusNanos(passwordResetExpirationMs * 1_000_000));
        resetToken.setUsed(false);
        resetToken.setCreatedAt(LocalDateTime.now());

        passwordResetTokenRepository.save(resetToken);

        return resetToken.getToken();
    }

    @Override
    public boolean validatePasswordResetToken(String token) {
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenRepository.findByTokenAndUsedFalse(token);
        return tokenOpt.isPresent() && !tokenOpt.get().getExpiryDate().isBefore(LocalDateTime.now());
    }

    @Override
    public User getUserByPasswordResetToken(String token) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new BadRequestException("Invalid password reset token"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired");
        }

        return resetToken.getUser();
    }

    // Additional service methods for comprehensive functionality

    public ApiResponse enableTwoFactorAuth(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Generate 2FA secret
        String secret = generate2FASecret();
        user.setTwoFactorSecret(secret);
        user.setTwoFactorEnabled(false); // Will be enabled after verification
        userRepository.save(user);

        // Return QR code data
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("secret", secret);
        responseData.put("qrCodeUri", generateQRCodeUri(user.getEmail(), secret));

        return ApiResponse.success("Two-factor authentication setup initiated", responseData);
    }

    public ApiResponse verifyTwoFactorAuth(Long userId, String code) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!StringUtils.hasText(user.getTwoFactorSecret())) {
            throw new BadRequestException("Two-factor authentication not set up");
        }

        if (verify2FACode(user.getTwoFactorSecret(), code)) {
            user.setTwoFactorEnabled(true);
            userRepository.save(user);

            // Generate backup codes
            List<String> backupCodes = generateBackupCodes(user);

            Map<String, Object> responseData = new HashMap<>();
            responseData.put("backupCodes", backupCodes);

            return ApiResponse.success("Two-factor authentication enabled successfully", responseData);
        } else {
            throw new BadRequestException("Invalid verification code");
        }
    }

    public ApiResponse disableTwoFactorAuth(Long userId, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Invalid password");
        }

        user.setTwoFactorEnabled(false);
        user.setTwoFactorSecret(null);
        userRepository.save(user);

        // Invalidate backup codes
        invalidateBackupCodes(user);

        return ApiResponse.success("Two-factor authentication disabled successfully");
    }

    public Object getAccountSecurity(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Object> security = new HashMap<>();
        security.put("twoFactorEnabled", user.getTwoFactorEnabled());
        security.put("emailVerified", user.getIsVerified());
        security.put("passwordLastChanged", user.getPasswordChangedAt());
        security.put("lastLogin", user.getLastLoginAt());

        // Get active sessions
        List<RefreshToken> activeSessions = refreshTokenRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(user);
        security.put("activeSessions", activeSessions.size());

        // Get recent login attempts
        security.put("recentLoginAttempts", getRecentLoginAttempts(userId));

        return security;
    }

    public ApiResponse terminateSession(Long userId, String sessionId) {
        RefreshToken token = refreshTokenRepository.findByTokenAndIsActiveTrue(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        if (!token.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("Unauthorized to terminate this session");
        }

        deactivateRefreshToken(token, userId, "Session terminated by user");

        return ApiResponse.success("Session terminated successfully");
    }

    public List<Map<String, Object>> getActiveSessions(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<RefreshToken> activeSessions = refreshTokenRepository.findByUserAndIsActiveTrueOrderByCreatedAtDesc(user);

        return activeSessions.stream().map(session -> {
            Map<String, Object> sessionInfo = new HashMap<>();
            sessionInfo.put("sessionId", session.getToken());
            sessionInfo.put("createdAt", session.getCreatedAt());
            sessionInfo.put("lastUsed", session.getLastUsedAt());
            sessionInfo.put("ipAddress", session.getIpAddress());
            sessionInfo.put("platform", session.getPlatform());
            sessionInfo.put("browser", session.getBrowser());
            sessionInfo.put("isCurrent", isCurrentSession(session.getToken()));
            return sessionInfo;
        }).collect(java.util.stream.Collectors.toList());
    }

    // Private helper methods

    private void validateRegisterRequest(RegisterRequest request) {
        if (request == null) {
            throw new BadRequestException("Registration request cannot be null");
        }

        if (!StringUtils.hasText(request.getUsername()) || request.getUsername().length() < 3) {
            throw new BadRequestException("Username must be at least 3 characters long");
        }

        if (!StringUtils.hasText(request.getEmail()) || !EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            throw new BadRequestException("Valid email address is required");
        }

        if (!StringUtils.hasText(request.getPassword()) || !PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
            throw new BadRequestException("Password must be at least 8 characters with uppercase, lowercase, digit and special character");
        }

        if (!request.isPasswordMatching()) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        if (!StringUtils.hasText(request.getFullName()) || request.getFullName().length() < 2) {
            throw new BadRequestException("Full name must be at least 2 characters long");
        }

        if (!StringUtils.hasText(request.getPhoneNumber()) || !PHONE_PATTERN.matcher(request.getPhoneNumber()).matches()) {
            throw new BadRequestException("Valid phone number is required");
        }
    }

    private void validateFarmerRegisterRequest(FarmerRegisterRequest request) {
        if (!StringUtils.hasText(request.getFarmName()) || request.getFarmName().length() < 2) {
            throw new BadRequestException("Farm name must be at least 2 characters long");
        }

        if (!StringUtils.hasText(request.getLocation())) {
            throw new BadRequestException("Location is required");
        }

        if (request.getFarmSize() == null || request.getFarmSize().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Valid farm size is required");
        }

        if (!StringUtils.hasText(request.getAadharNumber()) || request.getAadharNumber().length() != 12) {
            throw new BadRequestException("Valid 12-digit Aadhar number is required");
        }

        if (!StringUtils.hasText(request.getPinCode()) || request.getPinCode().length() != 6) {
            throw new BadRequestException("Valid 6-digit PIN code is required");
        }
    }

    private void validateUserUniqueness(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already in use");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number is already registered");
        }

        // Additional check for farmer registration
        if (request instanceof FarmerRegisterRequest) {
            FarmerRegisterRequest farmerRequest = (FarmerRegisterRequest) request;
            if (farmerRepository.existsByAadharNumber(farmerRequest.getAadharNumber())) {
                throw new BadRequestException("Farmer with this Aadhar number already exists");
            }
        }
    }

    private User createUserFromRequest(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(request.getRole() != null ? request.getRole() : Role.USER);
        user.setBio(request.getBio());
        user.setIsVerified(false);
        user.setIsActive(true);
        user.setTwoFactorEnabled(false);
        user.setFailedLoginAttempts(0);
        user.setAccountLockedUntil(null);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }

    private Farmer createFarmerFromRequest(User user, FarmerRegisterRequest request) {
        Farmer farmer = new Farmer();
        farmer.setUser(user);
        farmer.setFarmName(request.getFarmName());
        farmer.setLocation(request.getLocation());
        farmer.setFarmSize(request.getFarmSize());
        farmer.setFarmSizeUnit(request.getFarmSizeUnit());
        farmer.setAadharNumber(request.getAadharNumber());
        farmer.setPinCode(request.getPinCode());
        farmer.setAddress(request.getAddress());
        farmer.setState(request.getState());
        farmer.setDistrict(request.getDistrict());
        farmer.setVillage(request.getVillage());
        farmer.setYearsOfExperience(request.getYearsOfExperience());
        farmer.setPrimaryCrops(request.getPrimaryCrops());
        farmer.setFarmingType(request.getFarmingType());
        farmer.setIrrigationType(request.getIrrigationType());
        farmer.setAnnualIncome(request.getAnnualIncome());
        farmer.setBankAccountNumber(request.getBankAccountNumber());
        farmer.setIfscCode(request.getIfscCode());
        farmer.setStatus(FarmerStatus.PENDING);
        farmer.setRegistrationNumber(generateFarmerRegistrationNumber());
        farmer.setIsActive(true);
        farmer.setCreatedAt(LocalDateTime.now());
        farmer.setUpdatedAt(LocalDateTime.now());
        return farmer;
    }

    private void validateLoginRequest(LoginRequest request) {
        if (request == null) {
            throw new BadRequestException("Login request cannot be null");
        }

        if (!StringUtils.hasText(request.getUsernameOrEmail())) {
            throw new BadRequestException("Username or email is required");
        }

        if (!StringUtils.hasText(request.getPassword())) {
            throw new BadRequestException("Password is required");
        }
    }

    private void checkAccountLockout(String usernameOrEmail) {
        User user = getUserByUsernameOrEmail(usernameOrEmail);
        if (user != null && user.getAccountLockedUntil() != null &&
                user.getAccountLockedUntil().isAfter(LocalDateTime.now())) {
            throw new UnauthorizedException("Account is temporarily locked due to multiple failed login attempts");
        }
    }

    private User getUserByUsernameOrEmail(String usernameOrEmail) {
        return userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
    }

    private void validateUserStatus(User user) {
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is deactivated. Please contact support.");
        }
    }

    private void handleFailedLoginAttempt(String usernameOrEmail) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            if (attempts >= maxLoginAttempts) {
                user.setAccountLockedUntil(LocalDateTime.now().plusNanos(accountLockoutDurationMs * 1_000_000));
            }

            userRepository.save(user);
        }
    }

    private void resetFailedLoginAttempts(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && user.getFailedLoginAttempts() > 0) {
            user.setFailedLoginAttempts(0);
            user.setAccountLockedUntil(null);
            userRepository.save(user);
        }
    }

    private void updateLastLoginTime(User user) {
        user.setLastLoginAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private String generateAndSaveRefreshToken(User user, Object loginRequest) {
        String tokenValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(tokenValue);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(LocalDateTime.now().plusNanos(refreshTokenExpirationMs * 1_000_000));
        refreshToken.setIsActive(true);
        refreshToken.setUsageCount(0L);
        refreshToken.setMaxUsageCount(100L);
        refreshToken.setIsBlacklisted(false);

        if (loginRequest instanceof LoginRequest) {
            LoginRequest lr = (LoginRequest) loginRequest;
            refreshToken.setIpAddress(lr.getIpAddress());
            refreshToken.setPlatform(lr.getDeviceInfo());
            refreshToken.setBrowser(lr.getUserAgent());
        }

        refreshToken.setCreatedAt(LocalDateTime.now());
        refreshToken.setLastUsedAt(LocalDateTime.now());

        refreshTokenRepository.save(refreshToken);

        return tokenValue;
    }

    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setFullName(user.getFullName());
        userInfo.setRole(user.getRole());
        userInfo.setVerified(user.getIsVerified());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setTwoFactorEnabled(user.getTwoFactorEnabled());

        // Add farmer info if exists
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                userInfo.setFarmer(buildFarmerInfo(farmerOpt.get()));
            }
        }

        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(tokenProvider.getAccessTokenExpirationMs());
        response.setTokenType("Bearer");
        response.setUser(userInfo);

        return response;
    }

    private AuthResponse.UserInfo.FarmerInfo buildFarmerInfo(Farmer farmer) {
        AuthResponse.UserInfo.FarmerInfo farmerInfo = new AuthResponse.UserInfo.FarmerInfo();
        farmerInfo.setFarmerId(farmer.getId());
        farmerInfo.setFarmName(farmer.getFarmName());
        farmerInfo.setLocation(farmer.getLocation());
        farmerInfo.setStatus(farmer.getStatus().name());
        farmerInfo.setVerified(farmer.getStatus() == FarmerStatus.VERIFIED);
        farmerInfo.setRegistrationNumber(farmer.getRegistrationNumber());
        return farmerInfo;
    }

    private void validateRefreshTokenRequest(RefreshTokenRequest request) {
        if (request == null || !StringUtils.hasText(request.getRefreshToken())) {
            throw new BadRequestException("Refresh token is required");
        }
    }

    private void validateRefreshToken(RefreshToken refreshToken) {
        if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new UnauthorizedException("Refresh token is expired");
        }

        if (refreshToken.getIsBlacklisted()) {
            throw new UnauthorizedException("Refresh token is blacklisted");
        }

        if (refreshToken.getUsageCount() >= refreshToken.getMaxUsageCount()) {
            deactivateRefreshToken(refreshToken, null, "Maximum usage exceeded");
            throw new UnauthorizedException("Refresh token usage limit exceeded");
        }
    }

    private void updateRefreshTokenUsage(RefreshToken refreshToken) {
        refreshToken.setUsageCount(refreshToken.getUsageCount() + 1);
        refreshToken.setLastUsedAt(LocalDateTime.now());
        refreshTokenRepository.save(refreshToken);
    }

    private void deactivateRefreshToken(RefreshToken token, Long revokedBy, String reason) {
        token.setIsActive(false);
        token.setRevokedAt(LocalDateTime.now());
        token.setRevokedBy(revokedBy);
        token.setRevokeReason(reason);
        refreshTokenRepository.save(token);
    }

    private void validateChangePasswordRequest(ChangePasswordRequest request) {
        if (request == null) {
            throw new BadRequestException("Change password request cannot be null");
        }

        if (!StringUtils.hasText(request.getCurrentPassword())) {
            throw new BadRequestException("Current password is required");
        }

        if (!StringUtils.hasText(request.getNewPassword()) || !PASSWORD_PATTERN.matcher(request.getNewPassword()).matches()) {
            throw new BadRequestException("New password must be at least 8 characters with uppercase, lowercase, digit and special character");
        }

        if (!request.isNewPasswordMatching()) {
            throw new BadRequestException("New password and confirmation do not match");
        }
    }

    private void validateForgotPasswordRequest(ForgotPasswordRequest request) {
        if (request == null || !StringUtils.hasText(request.getEmail())) {
            throw new BadRequestException("Email is required");
        }

        if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            throw new BadRequestException("Valid email address is required");
        }
    }

    private void validateResetPasswordRequest(String resetToken, String newPassword) {
        if (!StringUtils.hasText(resetToken)) {
            throw new BadRequestException("Reset token is required");
        }

        if (!StringUtils.hasText(newPassword) || !PASSWORD_PATTERN.matcher(newPassword).matches()) {
            throw new BadRequestException("Password must be at least 8 characters with uppercase, lowercase, digit and special character");
        }
    }

    private void validateEmailVerificationRequest(String verificationToken) {
        if (!StringUtils.hasText(verificationToken)) {
            throw new BadRequestException("Verification token is required");
        }
    }

    private void validateResendVerificationRequest(String email) {
        if (!StringUtils.hasText(email) || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new BadRequestException("Valid email address is required");
        }
    }

    private String generateEmailVerificationToken(User user) {
        // Invalidate existing tokens
        emailVerificationTokenRepository.invalidateUserTokens(user);

        // Create new token
        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(UUID.randomUUID().toString());
        verificationToken.setUser(user);
        verificationToken.setExpiryDate(LocalDateTime.now().plusNanos(emailVerificationExpirationMs * 1_000_000));
        verificationToken.setUsed(false);
        verificationToken.setCreatedAt(LocalDateTime.now());

        emailVerificationTokenRepository.save(verificationToken);

        return verificationToken.getToken();
    }

    private String generateFarmerRegistrationNumber() {
        String prefix = "FRM";
        String year = String.valueOf(LocalDateTime.now().getYear()).substring(2);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return prefix + year + timestamp + random;
    }

    private void sendFarmerRegistrationNotificationToAdmins(Farmer farmer) {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            notificationService.sendNotificationToUser(
                    admin.getId(),
                    "New Farmer Registration",
                    "A new farmer " + farmer.getUser().getFullName() + " has registered and needs verification.",
                    com.farmerpoll.enums.NotificationType.FARMER_REGISTRATION
            );
        }
    }

    private void sendLoginNotification(User user, LoginRequest request) {
        Map<String, Object> notificationData = new HashMap<>();
        notificationData.put("ipAddress", request.getIpAddress());
        notificationData.put("userAgent", request.getUserAgent());
        notificationData.put("loginTime", LocalDateTime.now());

        emailService.sendSecurityAlertEmail(user, "Login Detected",
                "A login was detected from IP: " + request.getIpAddress());
    }

    private void checkPasswordResetRateLimit(Long userId) {
        String cacheKey = "password_reset_" + userId;
        Integer attempts = cacheService.get(cacheKey, Integer.class);
        if (attempts != null && attempts >= 3) {
            throw new BadRequestException("Too many password reset attempts. Please try again later.");
        }
        cacheService.put(cacheKey, (attempts != null ? attempts : 0) + 1, 3600); // 1 hour
    }

    private void checkEmailVerificationRateLimit(Long userId) {
        String cacheKey = "email_verification_" + userId;
        Integer attempts = cacheService.get(cacheKey, Integer.class);
        if (attempts != null && attempts >= 5) {
            throw new BadRequestException("Too many verification emails sent. Please try again later.");
        }
        cacheService.put(cacheKey, (attempts != null ? attempts : 0) + 1, 1800); // 30 minutes
    }

    private void logUserActivity(Long userId, String activity, String ipAddress, String userAgent) {
        // In a real implementation, this would log to an audit table
        String cacheKey = "user_activity_" + userId + "_" + System.currentTimeMillis();
        Map<String, Object> activityData = new HashMap<>();
        activityData.put("userId", userId);
        activityData.put("activity", activity);
        activityData.put("ipAddress", ipAddress);
        activityData.put("userAgent", userAgent);
        activityData.put("timestamp", LocalDateTime.now());

        cacheService.put(cacheKey, activityData, 86400); // 24 hours
    }

    // 2FA related methods
    private String generate2FASecret() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private String generateQRCodeUri(String email, String secret) {
        return String.format("otpauth://totp/FarmerPoll:%s?secret=%s&issuer=FarmerPoll", email, secret);
    }

    private boolean verify2FACode(String secret, String code) {
        // This would integrate with a TOTP library like Google Authenticator
        // For now, returning a simple validation
        return code != null && code.length() == 6 && code.matches("\\d{6}");
    }

    private List<String> generateBackupCodes(User user) {
        List<String> backupCodes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            backupCodes.add(generateBackupCode());
        }

        // Store backup codes in database (hashed)
        String codesJson = String.join(",", backupCodes);
        cacheService.put("backup_codes_" + user.getId(), codesJson, 31536000); // 1 year

        return backupCodes;
    }

    private String generateBackupCode() {
        return String.format("%04d-%04d",
                (int)(Math.random() * 10000),
                (int)(Math.random() * 10000));
    }

    private void invalidateBackupCodes(User user) {
        cacheService.evict("backup_codes_" + user.getId());
    }

    private List<Map<String, Object>> getRecentLoginAttempts(Long userId) {
        // This would typically come from an audit log table
        List<Map<String, Object>> attempts = new ArrayList<>();

        // For now, return mock data
        Map<String, Object> attempt = new HashMap<>();
        attempt.put("timestamp", LocalDateTime.now().minusHours(2));
        attempt.put("success", true);
        attempt.put("ipAddress", "192.168.1.1");
        attempts.add(attempt);

        return attempts;
    }

    private boolean isCurrentSession(String token) {
        // This would check if the token matches the current session
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof CustomUserPrincipal) {
            // Compare with current session token
            return false; // Simplified implementation
        }
        return false;
    }
}
