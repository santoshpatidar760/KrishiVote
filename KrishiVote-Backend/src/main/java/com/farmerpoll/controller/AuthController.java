package com.farmerpoll.controller;

import com.farmerpoll.dto.request.auth.*;
import com.farmerpoll.dto.response.auth.AuthResponse;
import com.farmerpoll.dto.response.auth.TokenResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.service.interfaces.AuthService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        // Add request metadata
        request.setIpAddress(getClientIpAddress(httpRequest));
        request.setUserAgent(httpRequest.getHeader("User-Agent"));

        AuthResponse response = authService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    /**
     * Register a new farmer
     */
    @PostMapping("/register/farmer")
    public ResponseEntity<ApiResponse> registerFarmer(
            @Valid @RequestBody FarmerRegisterRequest request,
            HttpServletRequest httpRequest) {

        // Add request metadata
        request.setIpAddress(getClientIpAddress(httpRequest));
        request.setUserAgent(httpRequest.getHeader("User-Agent"));

        AuthResponse response = authService.registerFarmer(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Farmer registered successfully. Verification pending.", response));
    }

    /**
     * User login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        // Add request metadata
        request.setIpAddress(getClientIpAddress(httpRequest));
        request.setUserAgent(httpRequest.getHeader("User-Agent"));
        request.setDeviceInfo(extractDeviceInfo(httpRequest));

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Refresh access token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        TokenResponse response = authService.refreshToken(request);

        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }

    /**
     * Logout user
     */
    @PostMapping("/logout")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> logout(
            @RequestBody(required = false) Map<String, String> request,
            @CurrentUser CustomUserPrincipal currentUser) {

        String refreshToken = null;
        if (request != null) {
            refreshToken = request.get("refreshToken");
        }

        ApiResponse response = authService.logout(refreshToken, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Logout from all devices
     */
    @PostMapping("/logout-all")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> logoutFromAllDevices(
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = authService.logoutFromAllDevices(currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Change password
     */
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = authService.changePassword(currentUser.getId(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Forgot password - send reset email
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        ApiResponse response = authService.forgotPassword(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Reset password with token
     */
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(
            @RequestParam @NotBlank String token,
            @RequestParam @NotBlank String newPassword) {

        ApiResponse response = authService.resetPassword(token, newPassword);

        return ResponseEntity.ok(response);
    }

    /**
     * Verify reset password token
     */
    @GetMapping("/reset-password/verify")
    public ResponseEntity<ApiResponse> verifyResetToken(
            @RequestParam @NotBlank String token) {

        boolean isValid = authService.validatePasswordResetToken(token);

        if (isValid) {
            return ResponseEntity.ok(ApiResponse.success("Reset token is valid"));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid or expired reset token"));
        }
    }

    /**
     * Verify email with token
     */
    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse> verifyEmail(
            @RequestParam @NotBlank String token) {

        ApiResponse response = authService.verifyEmail(token);

        return ResponseEntity.ok(response);
    }

    /**
     * Resend email verification
     */
    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse> resendEmailVerification(
            @RequestParam @NotBlank String email) {

        ApiResponse response = authService.resendEmailVerification(email);

        return ResponseEntity.ok(response);
    }

    /**
     * Check if username exists
     */
    @GetMapping("/check-username")
    public ResponseEntity<ApiResponse> checkUsername(
            @RequestParam @NotBlank String username) {

        boolean exists = authService.userExists(username);

        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        data.put("available", !exists);

        return ResponseEntity.ok(ApiResponse.success("Username availability checked", data));
    }

    /**
     * Check if email exists
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponse> checkEmail(
            @RequestParam @NotBlank String email) {

        boolean exists = authService.userExists(email);

        Map<String, Object> data = new HashMap<>();
        data.put("exists", exists);
        data.put("available", !exists);

        return ResponseEntity.ok(ApiResponse.success("Email availability checked", data));
    }

    /**
     * Get current user info from token
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getCurrentUser(
            @CurrentUser CustomUserPrincipal currentUser) {

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", currentUser.getId());
        userInfo.put("username", currentUser.getUsername());
        userInfo.put("email", currentUser.getEmail());
        userInfo.put("role", currentUser.getAuthorities());
        userInfo.put("verified", currentUser.isVerified());

        return ResponseEntity.ok(ApiResponse.success("Current user retrieved", userInfo));
    }

    /**
     * Enable two-factor authentication
     */
    @PostMapping("/2fa/enable")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> enableTwoFactorAuth(
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            ApiResponse response = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .enableTwoFactorAuth(currentUser.getId());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Two-factor authentication not available"));
    }

    /**
     * Verify and activate two-factor authentication
     */
    @PostMapping("/2fa/verify")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> verifyTwoFactorAuth(
            @RequestParam @NotBlank String code,
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            ApiResponse response = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .verifyTwoFactorAuth(currentUser.getId(), code);
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Two-factor authentication not available"));
    }

    /**
     * Disable two-factor authentication
     */
    @PostMapping("/2fa/disable")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> disableTwoFactorAuth(
            @RequestParam @NotBlank String password,
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            ApiResponse response = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .disableTwoFactorAuth(currentUser.getId(), password);
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Two-factor authentication not available"));
    }

    /**
     * Get account security information
     */
    @GetMapping("/security")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAccountSecurity(
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            Object securityInfo = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .getAccountSecurity(currentUser.getId());
            return ResponseEntity.ok(ApiResponse.success("Security information retrieved", securityInfo));
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Security information not available"));
    }

    /**
     * Get active sessions
     */
    @GetMapping("/sessions")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getActiveSessions(
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            Object sessions = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .getActiveSessions(currentUser.getId());
            return ResponseEntity.ok(ApiResponse.success("Active sessions retrieved", sessions));
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Sessions information not available"));
    }

    /**
     * Terminate a specific session
     */
    @DeleteMapping("/sessions/{sessionId}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> terminateSession(
            @PathVariable String sessionId,
            @CurrentUser CustomUserPrincipal currentUser) {

        AuthService authServiceImpl = (AuthService) authService;
        if (authServiceImpl instanceof com.farmerpoll.service.impl.AuthServiceImpl) {
            ApiResponse response = ((com.farmerpoll.service.impl.AuthServiceImpl) authServiceImpl)
                    .terminateSession(currentUser.getId(), sessionId);
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Session termination not available"));
    }

    /**
     * Validate token endpoint
     */
    @PostMapping("/validate-token")
    public ResponseEntity<ApiResponse> validateToken(
            @RequestParam @NotBlank String token) {

        boolean isValid = authService.validateToken(token);

        Map<String, Object> data = new HashMap<>();
        data.put("valid", isValid);

        if (isValid) {
            return ResponseEntity.ok(ApiResponse.success("Token is valid", data));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Token is invalid or expired", data));
        }
    }

    // Helper methods
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP",
                "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"
        };

        for (String headerName : headerNames) {
            String ip = request.getHeader(headerName);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // Get first IP if multiple are present
                return ip.split(",")[0].trim();
            }
        }

        return request.getRemoteAddr();
    }

    private String extractDeviceInfo(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "Unknown";

        if (userAgent.contains("Mobile")) return "Mobile";
        if (userAgent.contains("Tablet")) return "Tablet";
        if (userAgent.contains("iPad")) return "iPad";
        if (userAgent.contains("iPhone")) return "iPhone";
        if (userAgent.contains("Android")) return "Android";

        return "Desktop";
    }
}
