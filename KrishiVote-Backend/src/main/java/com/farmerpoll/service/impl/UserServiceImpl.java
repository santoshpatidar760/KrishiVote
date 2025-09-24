package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.user.UpdateUserRequest;
import com.farmerpoll.dto.request.user.UpdatePreferencesRequest;
import com.farmerpoll.dto.request.user.UserFilterRequest;
import com.farmerpoll.dto.response.user.UserResponse;
import com.farmerpoll.dto.response.user.UserListResponse;
import com.farmerpoll.dto.response.user.UserStatsResponse;
import com.farmerpoll.dto.response.user.UserProfileResponse;
import com.farmerpoll.dto.response.user.UserActivityResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.UserPreferences;
import com.farmerpoll.entity.UserActivity;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.enums.Role;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.enums.UserStatus;
import com.farmerpoll.enums.ActivityType;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.repository.UserPreferencesRepository;
import com.farmerpoll.repository.UserActivityRepository;
import com.farmerpoll.repository.VoteRepository;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.repository.NotificationRepository;
import com.farmerpoll.service.interfaces.UserService;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;
import org.springframework.scheduling.annotation.Async;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;
import java.math.BigDecimal;
import java.util.regex.Pattern;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private UserPreferencesRepository userPreferencesRepository;

    @Autowired
    private UserActivityRepository userActivityRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.admin.default-email:admin@farmerpoll.com}")
    private String defaultAdminEmail;

    @Value("${app.user.avatar.max-size:5242880}") // 5MB
    private long maxAvatarSize;

    @Value("${app.user.bio.max-length:500}")
    private int maxBioLength;

    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9]{10,15}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._-]{3,20}$");

    @Override
    public UserResponse createUser(UpdateUserRequest request) {
        validateCreateUserRequest(request);

        // Check if user already exists
        validateUserUniqueness(request);

        try {
            // Create new user
            User user = new User();
            updateUserFromRequest(user, request);

            // Set default values
            user.setIsVerified(false);
            user.setIsActive(true);
            user.setTwoFactorEnabled(false);
            user.setFailedLoginAttempts(0);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());

            // Save user
            user = userRepository.save(user);

            // Create default preferences
            createDefaultPreferences(user);

            // Log activity
            logUserActivity(user.getId(), ActivityType.USER_CREATED, null, null);

            return userMapper.toUserResponse(user);

        } catch (Exception e) {
            throw new BadRequestException("Failed to create user: " + e.getMessage());
        }
    }

    @Override
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Update last accessed time
        updateLastAccessTime(user);

        return userMapper.toUserResponse(user);
    }

    @Override
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        return userMapper.toUserResponse(user);
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        return userMapper.toUserResponse(user);
    }

    @Override
    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserProfileResponse profile = new UserProfileResponse();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setEmail(user.getEmail());
        profile.setFullName(user.getFullName());
        profile.setPhoneNumber(user.getPhoneNumber());
        profile.setBio(user.getBio());
        profile.setAvatar(user.getAvatar());
        profile.setRole(user.getRole());
        profile.setIsVerified(user.getIsVerified());
        profile.setIsActive(user.getIsActive());
        profile.setTwoFactorEnabled(user.getTwoFactorEnabled());
        profile.setJoinedDate(user.getCreatedAt());
        profile.setLastLoginAt(user.getLastLoginAt());
        profile.setLastAccessedAt(user.getLastAccessedAt());

        // Add farmer info if user is a farmer
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                Farmer farmer = farmerOpt.get();
                UserProfileResponse.FarmerProfile farmerProfile = new UserProfileResponse.FarmerProfile();
                farmerProfile.setFarmerId(farmer.getId());
                farmerProfile.setFarmName(farmer.getFarmName());
                farmerProfile.setLocation(farmer.getLocation());
                farmerProfile.setFarmSize(farmer.getFarmSize());
                farmerProfile.setFarmSizeUnit(farmer.getFarmSizeUnit());
                farmerProfile.setYearsOfExperience(farmer.getYearsOfExperience());
                farmerProfile.setPrimaryCrops(farmer.getPrimaryCrops());
                farmerProfile.setFarmingType(farmer.getFarmingType());
                farmerProfile.setIrrigationType(farmer.getIrrigationType());
                farmerProfile.setStatus(farmer.getStatus());
                farmerProfile.setRegistrationNumber(farmer.getRegistrationNumber());
                farmerProfile.setVerifiedAt(farmer.getVerifiedAt());
                profile.setFarmerProfile(farmerProfile);
            }
        }

        // Add user statistics
        UserProfileResponse.UserStats stats = getUserStatistics(userId);
        profile.setStats(stats);

        // Add user preferences
        UserPreferences preferences = getUserPreferences(userId);
        if (preferences != null) {
            UserProfileResponse.Preferences userPrefs = new UserProfileResponse.Preferences();
            userPrefs.setLanguage(preferences.getLanguage());
            userPrefs.setTimezone(preferences.getTimezone());
            userPrefs.setNotificationPreferences(parseNotificationPreferences(preferences.getNotificationPreferences()));
            userPrefs.setPrivacySettings(parsePrivacySettings(preferences.getPrivacySettings()));
            userPrefs.setTheme(preferences.getTheme());
            profile.setPreferences(userPrefs);
        }

        return profile;
    }

    @Override
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        validateUpdateUserRequest(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check uniqueness for changed fields
        validateUpdateUniqueness(user, request);

        try {
            // Update user fields
            updateUserFromRequest(user, request);
            user.setUpdatedAt(LocalDateTime.now());

            // Save user
            user = userRepository.save(user);

            // Log activity
            logUserActivity(userId, ActivityType.PROFILE_UPDATED, null, null);

            // Send notification if email changed
            if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                CompletableFuture.runAsync(() -> {
                    try {
                        emailService.sendSimpleEmail(request.getEmail(),
                                "Email Updated",
                                "Your email address has been updated successfully.");
                    } catch (Exception e) {
                        // Log error but don't fail update
                    }
                });
            }

            return userMapper.toUserResponse(user);

        } catch (Exception e) {
            throw new BadRequestException("Failed to update user: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse uploadAvatar(Long userId, MultipartFile file) {
        validateAvatarFile(file);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        try {
            // Upload avatar using file storage service
            var fileResponse = fileStorageService.uploadAvatar(file, userId);

            // Update user avatar URL
            user.setAvatar(fileResponse.getFileUrl());
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            // Log activity
            logUserActivity(userId, ActivityType.AVATAR_UPDATED, null, null);

            return ApiResponse.success("Avatar uploaded successfully",
                    Map.of("avatarUrl", fileResponse.getFileUrl()));

        } catch (Exception e) {
            throw new BadRequestException("Failed to upload avatar: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse deleteAvatar(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getAvatar() != null) {
            user.setAvatar(null);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            // Log activity
            logUserActivity(userId, ActivityType.AVATAR_DELETED, null, null);
        }

        return ApiResponse.success("Avatar deleted successfully");
    }

    @Override
    public ApiResponse updatePreferences(Long userId, UpdatePreferencesRequest request) {
        validatePreferencesRequest(request);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        try {
            UserPreferences preferences = userPreferencesRepository.findByUser(user)
                    .orElseGet(() -> createDefaultPreferences(user));

            // Update preferences
            if (request.getLanguage() != null) {
                preferences.setLanguage(request.getLanguage());
            }
            if (request.getTimezone() != null) {
                preferences.setTimezone(request.getTimezone());
            }
            if (request.getTheme() != null) {
                preferences.setTheme(request.getTheme());
            }
            if (request.getNotificationPreferences() != null) {
                preferences.setNotificationPreferences(serializeNotificationPreferences(request.getNotificationPreferences()));
            }
            if (request.getPrivacySettings() != null) {
                preferences.setPrivacySettings(serializePrivacySettings(request.getPrivacySettings()));
            }

            preferences.setUpdatedAt(LocalDateTime.now());
            userPreferencesRepository.save(preferences);

            // Log activity
            logUserActivity(userId, ActivityType.PREFERENCES_UPDATED, null, null);

            return ApiResponse.success("Preferences updated successfully");

        } catch (Exception e) {
            throw new BadRequestException("Failed to update preferences: " + e.getMessage());
        }
    }

    @Override
    public Object getUserPreferences(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        UserPreferences preferences = userPreferencesRepository.findByUser(user)
                .orElseGet(() -> createDefaultPreferences(user));

        Map<String, Object> preferencesMap = new HashMap<>();
        preferencesMap.put("language", preferences.getLanguage());
        preferencesMap.put("timezone", preferences.getTimezone());
        preferencesMap.put("theme", preferences.getTheme());
        preferencesMap.put("notificationPreferences", parseNotificationPreferences(preferences.getNotificationPreferences()));
        preferencesMap.put("privacySettings", parsePrivacySettings(preferences.getPrivacySettings()));
        preferencesMap.put("lastUpdated", preferences.getUpdatedAt());

        return preferencesMap;
    }

    @Override
    public PagedResponse<UserListResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return mapToUserListPagedResponse(users);
    }

    @Override
    public PagedResponse<UserListResponse> getActiveUsers(Pageable pageable) {
        Page<User> users = userRepository.findByIsActiveTrue(pageable);
        return mapToUserListPagedResponse(users);
    }

    @Override
    public PagedResponse<UserListResponse> getUsersByRole(Role role, Pageable pageable) {
        Page<User> users = userRepository.findByRole(role, pageable);
        return mapToUserListPagedResponse(users);
    }

    @Override
    public PagedResponse<UserListResponse> searchUsers(String searchTerm, Pageable pageable) {
        Page<User> users = userRepository.findBySearchTerm(searchTerm, pageable);
        return mapToUserListPagedResponse(users);
    }

    @Override
    public PagedResponse<UserListResponse> filterUsers(UserFilterRequest filterRequest, Pageable pageable) {
        Specification<User> spec = createUserFilterSpecification(filterRequest);
        Page<User> users = userRepository.findAll(spec, pageable);
        return mapToUserListPagedResponse(users);
    }

    @Override
    public ApiResponse activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getIsActive()) {
            throw new BadRequestException("User is already active");
        }

        user.setIsActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Send activation notification
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendAccountReactivationEmail(user);
                notificationService.sendNotificationToUser(
                        userId,
                        "Account Activated",
                        "Your account has been activated successfully.",
                        com.farmerpoll.enums.NotificationType.ACCOUNT_STATUS
                );
            } catch (Exception e) {
                // Log error but don't fail activation
            }
        });

        // Log activity
        logUserActivity(userId, ActivityType.ACCOUNT_ACTIVATED, null, null);

        return ApiResponse.success("User activated successfully");
    }

    @Override
    public ApiResponse deactivateUser(Long userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getIsActive()) {
            throw new BadRequestException("User is already deactivated");
        }

        // Prevent deactivating the last admin
        if (user.getRole() == Role.ADMIN) {
            long activeAdminCount = userRepository.countByRoleAndIsActiveTrue(Role.ADMIN);
            if (activeAdminCount <= 1) {
                throw new BadRequestException("Cannot deactivate the last admin user");
            }
        }

        user.setIsActive(false);
        user.setDeactivatedAt(LocalDateTime.now());
        user.setDeactivationReason(reason);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Send deactivation notification
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendAccountSuspensionEmail(user, reason);
                notificationService.sendNotificationToUser(
                        userId,
                        "Account Deactivated",
                        "Your account has been deactivated. Reason: " + reason,
                        com.farmerpoll.enums.NotificationType.ACCOUNT_STATUS
                );
            } catch (Exception e) {
                // Log error but don't fail deactivation
            }
        });

        // Log activity
        logUserActivity(userId, ActivityType.ACCOUNT_DEACTIVATED, reason, null);

        return ApiResponse.success("User deactivated successfully");
    }

    @Override
    public ApiResponse deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Prevent deleting the last admin
        if (user.getRole() == Role.ADMIN) {
            long activeAdminCount = userRepository.countByRoleAndIsActiveTrue(Role.ADMIN);
            if (activeAdminCount <= 1) {
                throw new BadRequestException("Cannot delete the last admin user");
            }
        }

        // Check if user has votes
        long voteCount = voteRepository.countByFarmer_User(user);
        if (voteCount > 0) {
            throw new BadRequestException("Cannot delete user with existing votes. Deactivate instead.");
        }

        // Soft delete - mark as deleted
        user.setIsActive(false);
        user.setDeletedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Log activity
        logUserActivity(userId, ActivityType.ACCOUNT_DELETED, null, null);

        return ApiResponse.success("User marked as deleted successfully");
    }

    @Override
    public ApiResponse changeUserRole(Long userId, Role newRole, Long changedBy) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User changerUser = userRepository.findById(changedBy)
                .orElseThrow(() -> new ResourceNotFoundException("Changer user not found"));

        // Validate role change permissions
        validateRoleChangePermissions(changerUser, user, newRole);

        Role oldRole = user.getRole();
        user.setRole(newRole);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Send role change notification
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendNotificationToUser(
                        userId,
                        "Role Updated",
                        "Your role has been changed from " + oldRole + " to " + newRole,
                        com.farmerpoll.enums.NotificationType.ROLE_CHANGED
                );
            } catch (Exception e) {
                // Log error but don't fail role change
            }
        });

        // Log activity
        logUserActivity(userId, ActivityType.ROLE_CHANGED, oldRole + " to " + newRole, changedBy);

        return ApiResponse.success("User role changed successfully from " + oldRole + " to " + newRole);
    }

    @Override
    public ApiResponse verifyUser(Long userId, Long verifiedBy) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getIsVerified()) {
            throw new BadRequestException("User is already verified");
        }

        user.setIsVerified(true);
        user.setEmailVerifiedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Send verification notification
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendNotificationToUser(
                        userId,
                        "Account Verified",
                        "Your account has been verified successfully.",
                        com.farmerpoll.enums.NotificationType.EMAIL_VERIFIED
                );
            } catch (Exception e) {
                // Log error but don't fail verification
            }
        });

        // Log activity
        logUserActivity(userId, ActivityType.ACCOUNT_VERIFIED, null, verifiedBy);

        return ApiResponse.success("User verified successfully");
    }

    @Override
    public List<UserActivityResponse> getUserActivity(Long userId, int limit) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<UserActivity> activities = userActivityRepository.findByUserOrderByCreatedAtDesc(
                user, org.springframework.data.domain.PageRequest.of(0, limit));

        return activities.stream()
                .map(this::mapToUserActivityResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserStatsResponse getUserStatistics() {
        UserStatsResponse stats = new UserStatsResponse();

        // Basic counts
        stats.setTotalUsers(userRepository.count());
        stats.setActiveUsers(userRepository.countByIsActiveTrue());
        stats.setVerifiedUsers(userRepository.countByIsVerifiedTrue());
        stats.setInactiveUsers(userRepository.countByIsActiveFalse());

        // Users by role
        Map<String, Long> usersByRole = new HashMap<>();
        for (Role role : Role.values()) {
            Long count = userRepository.countByRole(role);
            usersByRole.put(role.name(), count);
        }
        stats.setUsersByRole(usersByRole);

        // Registration trends
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime lastMonth = thisMonth.minusMonths(1);

        stats.setNewUsersThisMonth(userRepository.countByCreatedAtBetween(thisMonth, LocalDateTime.now()));
        stats.setNewUsersLastMonth(userRepository.countByCreatedAtBetween(lastMonth, thisMonth));

        // Activity statistics
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        stats.setActiveUsersLastWeek(userRepository.countByLastAccessedAtAfter(lastWeek));

        // Login statistics
        LocalDateTime today = LocalDateTime.now().truncatedTo(java.time.temporal.ChronoUnit.DAYS);
        stats.setLoginsToday(userRepository.countByLastLoginAtAfter(today));

        // Two-factor authentication
        stats.setTwoFactorEnabledUsers(userRepository.countByTwoFactorEnabledTrue());

        // Average statistics
        stats.setAverageSessionDuration(calculateAverageSessionDuration());

        // Growth rate
        if (stats.getNewUsersLastMonth() > 0) {
            double growthRate = ((stats.getNewUsersThisMonth() - stats.getNewUsersLastMonth()) * 100.0) / stats.getNewUsersLastMonth();
            stats.setGrowthRate(growthRate);
        }

        return stats;
    }

    @Override
    public Object getUserEngagementMetrics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("userId", userId);
        metrics.put("username", user.getUsername());

        // Login metrics
        metrics.put("lastLogin", user.getLastLoginAt());
        metrics.put("lastAccessed", user.getLastAccessedAt());
        metrics.put("joinedDate", user.getCreatedAt());

        // Activity counts
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                Farmer farmer = farmerOpt.get();
                Long totalVotes = voteRepository.countByFarmer(farmer);
                metrics.put("totalVotes", totalVotes);

                LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
                Long recentVotes = voteRepository.countByFarmerAndTimestampAfter(farmer, lastMonth);
                metrics.put("votesLastMonth", recentVotes);

                if (totalVotes > 0) {
                    Double avgConfidence = voteRepository.getAverageConfidenceLevel(farmer);
                    metrics.put("averageConfidenceLevel", avgConfidence);
                }
            }
        }

        // Notification engagement
        Long totalNotifications = notificationRepository.countByUser(user);
        Long readNotifications = notificationRepository.countByUserAndIsReadTrue(user);
        metrics.put("totalNotifications", totalNotifications);
        metrics.put("readNotifications", readNotifications);

        if (totalNotifications > 0) {
            double readRate = (readNotifications * 100.0) / totalNotifications;
            metrics.put("notificationReadRate", readRate);
        }

        // Session information
        metrics.put("sessionCount", calculateSessionCount(userId));
        metrics.put("averageSessionDuration", calculateUserAverageSessionDuration(userId));

        // Engagement score
        metrics.put("engagementScore", calculateEngagementScore(user));

        return metrics;
    }

    @Override
    public boolean userExists(String username, String email) {
        return userRepository.existsByUsername(username) || userRepository.existsByEmail(email);
    }

    @Override
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public List<UserResponse> getAdminUsers() {
        List<User> admins = userRepository.findByRoleAndIsActiveTrue(Role.ADMIN);
        return admins.stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getRecentUsers(int limit) {
        List<User> recentUsers = userRepository.findByIsActiveTrueOrderByCreatedAtDesc(
                org.springframework.data.domain.PageRequest.of(0, limit));
        return recentUsers.stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Object getUserAnalytics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("userId", userId);
        analytics.put("username", user.getUsername());
        analytics.put("role", user.getRole());
        analytics.put("joinedDate", user.getCreatedAt());

        // Activity timeline (last 30 days)
        List<Map<String, Object>> activityTimeline = generateActivityTimeline(user);
        analytics.put("activityTimeline", activityTimeline);

        // Usage patterns
        Map<String, Object> usagePatterns = generateUsagePatterns(user);
        analytics.put("usagePatterns", usagePatterns);

        // Engagement metrics
        Map<String, Object> engagement = generateEngagementMetrics(user);
        analytics.put("engagement", engagement);

        // Feature usage
        Map<String, Object> featureUsage = generateFeatureUsage(user);
        analytics.put("featureUsage", featureUsage);

        return analytics;
    }

    @Override
    public ApiResponse updateUserStatus(Long userId, UserStatus status, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String previousStatus = user.getIsActive() ? "ACTIVE" : "INACTIVE";

        switch (status) {
            case ACTIVE:
                user.setIsActive(true);
                user.setDeactivatedAt(null);
                user.setDeactivationReason(null);
                break;
            case INACTIVE:
                user.setIsActive(false);
                user.setDeactivatedAt(LocalDateTime.now());
                user.setDeactivationReason(reason);
                break;
            case SUSPENDED:
                user.setIsActive(false);
                user.setDeactivatedAt(LocalDateTime.now());
                user.setDeactivationReason("SUSPENDED: " + reason);
                break;
        }

        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Send notification
        CompletableFuture.runAsync(() -> {
            try {
                String message = "Your account status has been changed from " + previousStatus + " to " + status;
                if (reason != null) {
                    message += ". Reason: " + reason;
                }

                notificationService.sendNotificationToUser(
                        userId,
                        "Account Status Updated",
                        message,
                        com.farmerpoll.enums.NotificationType.ACCOUNT_STATUS
                );
            } catch (Exception e) {
                // Log error but don't fail status update
            }
        });

        // Log activity
        logUserActivity(userId, ActivityType.STATUS_CHANGED, previousStatus + " to " + status, null);

        return ApiResponse.success("User status updated successfully");
    }

    @Override
    public ApiResponse bulkUpdateUserStatus(List<Long> userIds, UserStatus status, String reason) {
        int updatedCount = 0;
        for (Long userId : userIds) {
            try {
                updateUserStatus(userId, status, reason);
                updatedCount++;
            } catch (Exception e) {
                // Log error but continue with next user
            }
        }

        return ApiResponse.success("Updated " + updatedCount + " users successfully");
    }

    @Override
    public Object exportUserData(Long userId, String format) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Object> userData = new HashMap<>();

        // Basic user information
        userData.put("personalInfo", buildPersonalInfo(user));

        // Preferences
        UserPreferences preferences = userPreferencesRepository.findByUser(user).orElse(null);
        if (preferences != null) {
            userData.put("preferences", buildPreferencesData(preferences));
        }

        // Activity history
        List<UserActivity> activities = userActivityRepository.findByUserOrderByCreatedAtDesc(user);
        userData.put("activityHistory", buildActivityData(activities));

        // Farmer specific data
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                userData.put("farmerProfile", buildFarmerData(farmerOpt.get()));

                // Voting history
                List<Vote> votes = voteRepository.findByFarmer_UserOrderByTimestampDesc(user);
                userData.put("votingHistory", buildVotingData(votes));
            }
        }

        // Export metadata
        userData.put("exportDate", LocalDateTime.now());
        userData.put("format", format);

        return userData;
    }

    @Override
    @Async("userTaskExecutor")
    public CompletableFuture<Void> updateLastAccessTime(Long userId) {
        return CompletableFuture.runAsync(() -> {
            try {
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    user.setLastAccessedAt(LocalDateTime.now());
                    userRepository.save(user);
                }
            } catch (Exception e) {
                // Log error but don't fail
            }
        });
    }

    @Override
    public List<Map<String, Object>> getUserSuggestions(String query, int limit) {
        List<User> users = userRepository.findByFullNameContainingIgnoreCaseOrUsernameContainingIgnoreCase(
                query, query, org.springframework.data.domain.PageRequest.of(0, limit));

        return users.stream().map(user -> {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("id", user.getId());
            suggestion.put("username", user.getUsername());
            suggestion.put("fullName", user.getFullName());
            suggestion.put("avatar", user.getAvatar());
            suggestion.put("role", user.getRole());
            suggestion.put("isVerified", user.getIsVerified());
            return suggestion;
        }).collect(Collectors.toList());
    }

    // Private helper methods

    private void validateCreateUserRequest(UpdateUserRequest request) {
        if (request == null) {
            throw new BadRequestException("User request cannot be null");
        }

        if (!StringUtils.hasText(request.getUsername()) || !USERNAME_PATTERN.matcher(request.getUsername()).matches()) {
            throw new BadRequestException("Username must be 3-20 characters long and contain only letters, numbers, dots, underscores, and hyphens");
        }

        if (!StringUtils.hasText(request.getEmail()) || !EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            throw new BadRequestException("Valid email address is required");
        }

        if (!StringUtils.hasText(request.getFullName()) || request.getFullName().length() < 2) {
            throw new BadRequestException("Full name must be at least 2 characters long");
        }

        if (StringUtils.hasText(request.getPhoneNumber()) && !PHONE_PATTERN.matcher(request.getPhoneNumber()).matches()) {
            throw new BadRequestException("Valid phone number is required");
        }

        if (StringUtils.hasText(request.getBio()) && request.getBio().length() > maxBioLength) {
            throw new BadRequestException("Bio cannot exceed " + maxBioLength + " characters");
        }
    }

    private void validateUpdateUserRequest(UpdateUserRequest request) {
        if (request == null) {
            throw new BadRequestException("Update request cannot be null");
        }

        if (request.getUsername() != null && !USERNAME_PATTERN.matcher(request.getUsername()).matches()) {
            throw new BadRequestException("Username must be 3-20 characters long and contain only letters, numbers, dots, underscores, and hyphens");
        }

        if (request.getEmail() != null && !EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            throw new BadRequestException("Valid email address is required");
        }

        if (request.getFullName() != null && request.getFullName().length() < 2) {
            throw new BadRequestException("Full name must be at least 2 characters long");
        }

        if (request.getPhoneNumber() != null && !PHONE_PATTERN.matcher(request.getPhoneNumber()).matches()) {
            throw new BadRequestException("Valid phone number is required");
        }

        if (request.getBio() != null && request.getBio().length() > maxBioLength) {
            throw new BadRequestException("Bio cannot exceed " + maxBioLength + " characters");
        }
    }

    private void validateUserUniqueness(UpdateUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already in use");
        }

        if (StringUtils.hasText(request.getPhoneNumber()) && userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number is already registered");
        }
    }

    private void validateUpdateUniqueness(User existingUser, UpdateUserRequest request) {
        if (request.getUsername() != null && !request.getUsername().equals(existingUser.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new BadRequestException("Username is already taken");
            }
        }

        if (request.getEmail() != null && !request.getEmail().equals(existingUser.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BadRequestException("Email is already in use");
            }
        }

        if (request.getPhoneNumber() != null && !request.getPhoneNumber().equals(existingUser.getPhoneNumber())) {
            if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new BadRequestException("Phone number is already registered");
            }
        }
    }

    private void updateUserFromRequest(User user, UpdateUserRequest request) {
        if (request.getUsername() != null) {
            user.setUsername(request.getUsername());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
    }

    private void validateAvatarFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Avatar file is required");
        }

        if (file.getSize() > maxAvatarSize) {
            throw new BadRequestException("Avatar file size cannot exceed " + (maxAvatarSize / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Avatar must be an image file");
        }
    }

    private void validatePreferencesRequest(UpdatePreferencesRequest request) {
        if (request == null) {
            throw new BadRequestException("Preferences request cannot be null");
        }

        // Validate language
        if (request.getLanguage() != null) {
            List<String> supportedLanguages = Arrays.asList("en", "hi", "mr", "gu", "ta", "te", "kn", "ml", "bn", "pa");
            if (!supportedLanguages.contains(request.getLanguage())) {
                throw new BadRequestException("Unsupported language: " + request.getLanguage());
            }
        }

        // Validate timezone
        if (request.getTimezone() != null) {
            try {
                java.time.ZoneId.of(request.getTimezone());
            } catch (Exception e) {
                throw new BadRequestException("Invalid timezone: " + request.getTimezone());
            }
        }

        // Validate theme
        if (request.getTheme() != null) {
            List<String> supportedThemes = Arrays.asList("light", "dark", "auto");
            if (!supportedThemes.contains(request.getTheme())) {
                throw new BadRequestException("Unsupported theme: " + request.getTheme());
            }
        }
    }

    private UserPreferences createDefaultPreferences(User user) {
        UserPreferences preferences = new UserPreferences();
        preferences.setUser(user);
        preferences.setLanguage("en");
        preferences.setTimezone("Asia/Kolkata");
        preferences.setTheme("light");

        // Default notification preferences
        Map<String, Boolean> notificationPrefs = new HashMap<>();
        notificationPrefs.put("email", true);
        notificationPrefs.put("push", true);
        notificationPrefs.put("sms", false);
        notificationPrefs.put("pollNotifications", true);
        notificationPrefs.put("voteConfirmations", true);
        notificationPrefs.put("systemAnnouncements", true);
        preferences.setNotificationPreferences(serializeNotificationPreferences(notificationPrefs));

        // Default privacy settings
        Map<String, Object> privacySettings = new HashMap<>();
        privacySettings.put("profileVisibility", "public");
        privacySettings.put("showEmail", false);
        privacySettings.put("showPhoneNumber", false);
        privacySettings.put("showVotingActivity", true);
        preferences.setPrivacySettings(serializePrivacySettings(privacySettings));

        preferences.setCreatedAt(LocalDateTime.now());
        preferences.setUpdatedAt(LocalDateTime.now());

        return userPreferencesRepository.save(preferences);
    }

    private void updateLastAccessTime(User user) {
        user.setLastAccessedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private UserProfileResponse.UserStats getUserStatistics(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return null;

        UserProfileResponse.UserStats stats = new UserProfileResponse.UserStats();

        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                Farmer farmer = farmerOpt.get();
                Long totalVotes = voteRepository.countByFarmer(farmer);
                stats.setTotalVotes(totalVotes);

                LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
                Long votesThisMonth = voteRepository.countByFarmerAndTimestampAfter(farmer, lastMonth);
                stats.setVotesThisMonth(votesThisMonth);

                if (totalVotes > 0) {
                    Long votesWithReasons = voteRepository.countByFarmerAndReasonIsNotNullAndIsActiveTrue(farmer);
                    Double reasoningRate = (votesWithReasons * 100.0) / totalVotes;
                    stats.setReasoningRate(reasoningRate);
                }
            }
        }

        // Notification statistics
        Long totalNotifications = notificationRepository.countByUser(user);
        Long unreadNotifications = notificationRepository.countByUserAndIsReadFalse(user);
        stats.setTotalNotifications(totalNotifications);
        stats.setUnreadNotifications(unreadNotifications);

        // Activity statistics
        List<UserActivity> recentActivities = userActivityRepository.findByUserAndCreatedAtAfter(
                user, LocalDateTime.now().minusWeeks(1));
        stats.setRecentActivities((long) recentActivities.size());

        // Login streak (simplified)
        stats.setLoginStreak(calculateLoginStreak(user));

        return stats;
    }

    private Map<String, Boolean> parseNotificationPreferences(String notificationPrefs) {
        if (notificationPrefs == null) return new HashMap<>();

        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(notificationPrefs, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Boolean>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private Map<String, Object> parsePrivacySettings(String privacySettings) {
        if (privacySettings == null) return new HashMap<>();

        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(privacySettings, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private String serializeNotificationPreferences(Map<String, Boolean> preferences) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(preferences);
        } catch (Exception e) {
            return "{}";
        }
    }

    private String serializePrivacySettings(Map<String, Object> settings) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(settings);
        } catch (Exception e) {
            return "{}";
        }
    }

    private PagedResponse<UserListResponse> mapToUserListPagedResponse(Page<User> users) {
        List<UserListResponse> userResponses = users.getContent()
                .stream()
                .map(this::mapToUserListResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(userResponses, users.getNumber(), users.getSize(), users.getTotalElements());
    }

    private UserListResponse mapToUserListResponse(User user) {
        UserListResponse response = new UserListResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setIsActive(user.getIsActive());
        response.setIsVerified(user.getIsVerified());
        response.setAvatar(user.getAvatar());
        response.setJoinedDate(user.getCreatedAt());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setLastAccessedAt(user.getLastAccessedAt());

        // Add farmer status if user is a farmer
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                response.setFarmerStatus(farmerOpt.get().getStatus());
            }
        }

        return response;
    }

    private Specification<User> createUserFilterSpecification(UserFilterRequest filterRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Role filter
            if (filterRequest.getRoles() != null && !filterRequest.getRoles().isEmpty()) {
                predicates.add(root.get("role").in(filterRequest.getRoles()));
            }

            // Status filters
            if (filterRequest.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), filterRequest.getIsActive()));
            }

            if (filterRequest.getIsVerified() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isVerified"), filterRequest.getIsVerified()));
            }

            // Date range filters
            if (filterRequest.getJoinedAfter() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), filterRequest.getJoinedAfter()));
            }

            if (filterRequest.getJoinedBefore() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), filterRequest.getJoinedBefore()));
            }

            // Last login filter
            if (filterRequest.getLastLoginAfter() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("lastLoginAt"), filterRequest.getLastLoginAfter()));
            }

            // Search term filter
            if (StringUtils.hasText(filterRequest.getSearchTerm())) {
                String searchPattern = "%" + filterRequest.getSearchTerm().toLowerCase() + "%";
                Predicate usernameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("username")), searchPattern);
                Predicate nameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("fullName")), searchPattern);
                Predicate emailMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), searchPattern);

                predicates.add(criteriaBuilder.or(usernameMatch, nameMatch, emailMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void validateRoleChangePermissions(User changer, User target, Role newRole) {
        // Only admins can change roles
        if (changer.getRole() != Role.ADMIN) {
            throw new UnauthorizedException("Only admins can change user roles");
        }

        // Cannot change own role to non-admin if they're the last admin
        if (changer.getId().equals(target.getId()) && target.getRole() == Role.ADMIN && newRole != Role.ADMIN) {
            long adminCount = userRepository.countByRoleAndIsActiveTrue(Role.ADMIN);
            if (adminCount <= 1) {
                throw new BadRequestException("Cannot change role of the last admin user");
            }
        }
    }

    private UserActivityResponse mapToUserActivityResponse(UserActivity activity) {
        UserActivityResponse response = new UserActivityResponse();
        response.setId(activity.getId());
        response.setActivityType(activity.getActivityType());
        response.setDescription(activity.getDescription());
        response.setIpAddress(activity.getIpAddress());
        response.setUserAgent(activity.getUserAgent());
        response.setCreatedAt(activity.getCreatedAt());
        response.setMetadata(activity.getMetadata());
        return response;
    }

    private void logUserActivity(Long userId, ActivityType activityType, String description, Long performedBy) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                UserActivity activity = new UserActivity();
                activity.setUser(user);
                activity.setActivityType(activityType);
                activity.setDescription(description);
                activity.setPerformedBy(performedBy);
                activity.setCreatedAt(LocalDateTime.now());

                userActivityRepository.save(activity);
            }
        } catch (Exception e) {
            // Log error but don't fail the main operation
        }
    }

    private Double calculateAverageSessionDuration() {
        // This would calculate based on actual session data
        // For now, returning a mock value
        return 25.5; // minutes
    }

    private Integer calculateSessionCount(Long userId) {
        // This would come from session tracking
        return 150; // mock value
    }

    private Double calculateUserAverageSessionDuration(Long userId) {
        // This would come from session tracking
        return 22.3; // mock value
    }

    private Double calculateEngagementScore(User user) {
        double score = 0.0;

        // Login frequency (30%)
        if (user.getLastLoginAt() != null) {
            long daysSinceLastLogin = java.time.Duration.between(user.getLastLoginAt(), LocalDateTime.now()).toDays();
            if (daysSinceLastLogin <= 1) score += 30;
            else if (daysSinceLastLogin <= 7) score += 20;
            else if (daysSinceLastLogin <= 30) score += 10;
        }

        // Profile completeness (20%)
        int profileFields = 0;
        if (StringUtils.hasText(user.getFullName())) profileFields++;
        if (StringUtils.hasText(user.getBio())) profileFields++;
        if (StringUtils.hasText(user.getAvatar())) profileFields++;
        if (StringUtils.hasText(user.getPhoneNumber())) profileFields++;
        if (user.getIsVerified()) profileFields++;
        score += (profileFields * 4); // 20% max

        // Activity level (30%)
        if (user.getRole() == Role.FARMER) {
            Optional<Farmer> farmerOpt = farmerRepository.findByUser(user);
            if (farmerOpt.isPresent()) {
                Long voteCount = voteRepository.countByFarmer(farmerOpt.get());
                if (voteCount > 50) score += 30;
                else if (voteCount > 20) score += 20;
                else if (voteCount > 5) score += 10;
            }
        }

        // Notification engagement (20%)
        Long totalNotifications = notificationRepository.countByUser(user);
        Long readNotifications = notificationRepository.countByUserAndIsReadTrue(user);
        if (totalNotifications > 0) {
            double readRate = (readNotifications * 100.0) / totalNotifications;
            score += (readRate * 0.2);
        }

        return Math.min(score, 100.0);
    }

    private Integer calculateLoginStreak(User user) {
        // This would calculate consecutive login days
        // For now, returning a mock value
        return 7;
    }

    private List<Map<String, Object>> generateActivityTimeline(User user) {
        List<Map<String, Object>> timeline = new ArrayList<>();

        // Generate activity data for last 30 days
        for (int i = 29; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            Map<String, Object> dayActivity = new HashMap<>();
            dayActivity.put("date", date.toLocalDate());

            // Get activity count for this day
            List<UserActivity> dayActivities = userActivityRepository.findByUserAndCreatedAtBetween(
                    user, date.truncatedTo(java.time.temporal.ChronoUnit.DAYS),
                    date.truncatedTo(java.time.temporal.ChronoUnit.DAYS).plusDays(1));

            dayActivity.put("activityCount", dayActivities.size());
            dayActivity.put("activities", dayActivities.stream()
                    .map(activity -> Map.of("type", activity.getActivityType(), "time", activity.getCreatedAt()))
                    .collect(Collectors.toList()));

            timeline.add(dayActivity);
        }

        return timeline;
    }

    private Map<String, Object> generateUsagePatterns(User user) {
        Map<String, Object> patterns = new HashMap<>();

        // Login patterns by hour
        Map<Integer, Integer> loginsByHour = new HashMap<>();
        for (int hour = 0; hour < 24; hour++) {
            // This would come from actual login tracking
            loginsByHour.put(hour, (int) (Math.random() * 10));
        }
        patterns.put("loginsByHour", loginsByHour);

        // Most active day of week
        patterns.put("mostActiveDay", "Tuesday");

        // Average session duration
        patterns.put("averageSessionDuration", calculateUserAverageSessionDuration(user.getId()));

        return patterns;
    }

    private Map<String, Object> generateEngagementMetrics(User user) {
        Map<String, Object> engagement = new HashMap<>();

        engagement.put("engagementScore", calculateEngagementScore(user));
        engagement.put("loginFrequency", "Daily");
        engagement.put("featureUsage", 85.0);
        engagement.put("responseRate", 78.5);

        return engagement;
    }

    private Map<String, Object> generateFeatureUsage(User user) {
        Map<String, Object> features = new HashMap<>();

        features.put("voting", 95);
        features.put("polls", 80);
        features.put("notifications", 60);
        features.put("profile", 75);
        features.put("settings", 40);

        return features;
    }

    private Map<String, Object> buildPersonalInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("username", user.getUsername());
        info.put("email", user.getEmail());
        info.put("fullName", user.getFullName());
        info.put("phoneNumber", user.getPhoneNumber());
        info.put("bio", user.getBio());
        info.put("role", user.getRole());
        info.put("joinedDate", user.getCreatedAt());
        info.put("isVerified", user.getIsVerified());
        info.put("isActive", user.getIsActive());
        return info;
    }

    private Map<String, Object> buildPreferencesData(UserPreferences preferences) {
        Map<String, Object> data = new HashMap<>();
        data.put("language", preferences.getLanguage());
        data.put("timezone", preferences.getTimezone());
        data.put("theme", preferences.getTheme());
        data.put("notificationPreferences", parseNotificationPreferences(preferences.getNotificationPreferences()));
        data.put("privacySettings", parsePrivacySettings(preferences.getPrivacySettings()));
        return data;
    }

    private List<Map<String, Object>> buildActivityData(List<UserActivity> activities) {
        return activities.stream().map(activity -> {
            Map<String, Object> activityData = new HashMap<>();
            activityData.put("type", activity.getActivityType());
            activityData.put("description", activity.getDescription());
            activityData.put("timestamp", activity.getCreatedAt());
            activityData.put("ipAddress", activity.getIpAddress());
            return activityData;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> buildFarmerData(Farmer farmer) {
        Map<String, Object> data = new HashMap<>();
        data.put("farmName", farmer.getFarmName());
        data.put("location", farmer.getLocation());
        data.put("farmSize", farmer.getFarmSize());
        data.put("farmSizeUnit", farmer.getFarmSizeUnit());
        data.put("yearsOfExperience", farmer.getYearsOfExperience());
        data.put("primaryCrops", farmer.getPrimaryCrops());
        data.put("farmingType", farmer.getFarmingType());
        data.put("irrigationType", farmer.getIrrigationType());
        data.put("status", farmer.getStatus());
        data.put("registrationNumber", farmer.getRegistrationNumber());
        data.put("registeredAt", farmer.getCreatedAt());
        data.put("verifiedAt", farmer.getVerifiedAt());
        return data;
    }

    private List<Map<String, Object>> buildVotingData(List<Vote> votes) {
        return votes.stream().map(vote -> {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("pollTitle", vote.getPoll().getTitle());
            voteData.put("selectedOption", vote.getPollOption().getOptionText());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("confidenceLevel", vote.getConfidenceLevel());
            voteData.put("hasReason", vote.getReason() != null);
            voteData.put("weight", vote.getWeight());
            return voteData;
        }).collect(Collectors.toList());
    }
}
