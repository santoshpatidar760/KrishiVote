package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.user.UpdateProfileRequest;
import com.farmerpoll.dto.request.user.UpdateSettingsRequest;
import com.farmerpoll.dto.response.user.UserResponse;
import com.farmerpoll.dto.response.user.UserListResponse;
import com.farmerpoll.dto.response.user.UserSettingsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.Role;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface UserService {

    /**
     * Get user by ID
     */
    UserResponse getUserById(Long userId);

    /**
     * Get user by username
     */
    UserResponse getUserByUsername(String username);

    /**
     * Get user by email
     */
    UserResponse getUserByEmail(String email);

    /**
     * Get current user profile
     */
    UserResponse getCurrentUserProfile(Long userId);

    /**
     * Update user profile
     */
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * Upload user avatar
     */
    UserResponse uploadAvatar(Long userId, MultipartFile avatarFile);

    /**
     * Delete user avatar
     */
    ApiResponse deleteAvatar(Long userId);

    /**
     * Get all users with pagination
     */
    PagedResponse<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Get users by role
     */
    PagedResponse<UserResponse> getUsersByRole(Role role, Pageable pageable);

    /**
     * Search users by term
     */
    PagedResponse<UserResponse> searchUsers(String searchTerm, Pageable pageable);

    /**
     * Get verified users
     */
    PagedResponse<UserResponse> getVerifiedUsers(Pageable pageable);

    /**
     * Get active users
     */
    PagedResponse<UserResponse> getActiveUsers(Pageable pageable);

    /**
     * Get users registered after date
     */
    List<UserResponse> getUsersRegisteredAfter(LocalDateTime afterDate);

    /**
     * Get users with recent login
     */
    List<UserResponse> getUsersWithRecentLogin(LocalDateTime afterDate);

    /**
     * Activate user account
     */
    ApiResponse activateUser(Long userId);

    /**
     * Deactivate user account
     */
    ApiResponse deactivateUser(Long userId);

    /**
     * Delete user account
     */
    ApiResponse deleteUser(Long userId);

    /**
     * Get user statistics
     */
    Object getUserStatistics();

    /**
     * Get users count by role
     */
    Object getUserCountByRole();

    /**
     * Check if username is available
     */
    boolean isUsernameAvailable(String username);

    /**
     * Check if email is available
     */
    boolean isEmailAvailable(String email);

    /**
     * Update user last login time
     */
    void updateLastLoginTime(Long userId);

    /**
     * Get user settings
     */
    UserSettingsResponse getUserSettings(Long userId);

    /**
     * Update user settings
     */
    UserSettingsResponse updateUserSettings(Long userId, UpdateSettingsRequest request);

    /**
     * Reset user settings to default
     */
    ApiResponse resetSettingsToDefault(Long userId);

    /**
     * Get users for notification
     */
    List<User> getUsersForNotification(String notificationType);

    /**
     * Bulk update user status
     */
    ApiResponse bulkUpdateUserStatus(List<Long> userIds, boolean isActive);
}
