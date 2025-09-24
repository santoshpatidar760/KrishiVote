package com.farmerpoll.controller;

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
import com.farmerpoll.enums.Role;
import com.farmerpoll.enums.UserStatus;
import com.farmerpoll.service.interfaces.UserService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/users")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Create new user (Admin only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> createUser(
            @Valid @RequestBody UpdateUserRequest request) {

        UserResponse response = userService.createUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", response));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or @userService.canAccessUser(#userId, authentication.name)")
    public ResponseEntity<ApiResponse> getUserById(
            @PathVariable Long userId) {

        UserResponse response = userService.getUserById(userId);

        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", response));
    }

    /**
     * Get user by username
     */
    @GetMapping("/username/{username}")
    @PreAuthorize("hasRole('ADMIN') or authentication.name == #username")
    public ResponseEntity<ApiResponse> getUserByUsername(
            @PathVariable String username) {

        UserResponse response = userService.getUserByUsername(username);

        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", response));
    }

    /**
     * Get current user profile
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getCurrentUserProfile(
            @CurrentUser CustomUserPrincipal currentUser) {

        UserProfileResponse response = userService.getUserProfile(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response));
    }

    /**
     * Update user profile
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateCurrentUser(
            @Valid @RequestBody UpdateUserRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        UserResponse response = userService.updateUser(currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    /**
     * Update specific user (Admin only)
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {

        UserResponse response = userService.updateUser(userId, request);

        return ResponseEntity.ok(ApiResponse.success("User updated successfully", response));
    }

    /**
     * Upload avatar
     */
    @PostMapping("/me/avatar")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.uploadAvatar(currentUser.getId(), file);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete avatar
     */
    @DeleteMapping("/me/avatar")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteAvatar(
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.deleteAvatar(currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Update user preferences
     */
    @PutMapping("/me/preferences")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updatePreferences(
            @Valid @RequestBody UpdatePreferencesRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.updatePreferences(currentUser.getId(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get user preferences
     */
    @GetMapping("/me/preferences")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserPreferences(
            @CurrentUser CustomUserPrincipal currentUser) {

        Object preferences = userService.getUserPreferences(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Preferences retrieved successfully", preferences));
    }

    /**
     * Get all users (Admin only)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<UserListResponse> response = userService.getAllUsers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", response));
    }

    /**
     * Get active users (Admin/Moderator only)
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getActiveUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "lastAccessedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<UserListResponse> response = userService.getActiveUsers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Active users retrieved successfully", response));
    }

    /**
     * Get users by role (Admin only)
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUsersByRole(
            @PathVariable Role role,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<UserListResponse> response = userService.getUsersByRole(role, pageable);

        return ResponseEntity.ok(ApiResponse.success("Users by role retrieved successfully", response));
    }

    /**
     * Search users
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());

        PagedResponse<UserListResponse> response = userService.searchUsers(query, pageable);

        return ResponseEntity.ok(ApiResponse.success("Search results retrieved successfully", response));
    }

    /**
     * Filter users with advanced criteria
     */
    @PostMapping("/filter")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> filterUsers(
            @Valid @RequestBody UserFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<UserListResponse> response = userService.filterUsers(filterRequest, pageable);

        return ResponseEntity.ok(ApiResponse.success("Filtered users retrieved successfully", response));
    }

    /**
     * Activate user (Admin only)
     */
    @PostMapping("/{userId}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> activateUser(@PathVariable Long userId) {

        ApiResponse response = userService.activateUser(userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate user (Admin only)
     */
    @PostMapping("/{userId}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deactivateUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason) {

        ApiResponse response = userService.deactivateUser(userId, reason);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete user (Admin only)
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long userId) {

        ApiResponse response = userService.deleteUser(userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Change user role (Admin only)
     */
    @PostMapping("/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> changeUserRole(
            @PathVariable Long userId,
            @RequestParam Role newRole,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.changeUserRole(userId, newRole, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Verify user (Admin only)
     */
    @PostMapping("/{userId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> verifyUser(
            @PathVariable Long userId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.verifyUser(userId, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Get user activity
     */
    @GetMapping("/me/activity")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserActivity(
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @CurrentUser CustomUserPrincipal currentUser) {

        List<UserActivityResponse> response = userService.getUserActivity(currentUser.getId(), limit);

        return ResponseEntity.ok(ApiResponse.success("User activity retrieved successfully", response));
    }

    /**
     * Get user activity (Admin can view any user)
     */
    @GetMapping("/{userId}/activity")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserActivityAdmin(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {

        List<UserActivityResponse> response = userService.getUserActivity(userId, limit);

        return ResponseEntity.ok(ApiResponse.success("User activity retrieved successfully", response));
    }

    /**
     * Get user statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserStatistics() {

        UserStatsResponse response = userService.getUserStatistics();

        return ResponseEntity.ok(ApiResponse.success("User statistics retrieved successfully", response));
    }

    /**
     * Get user engagement metrics
     */
    @GetMapping("/me/engagement")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserEngagement(
            @CurrentUser CustomUserPrincipal currentUser) {

        Object response = userService.getUserEngagementMetrics(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Engagement metrics retrieved successfully", response));
    }

    /**
     * Get user engagement metrics (Admin can view any user)
     */
    @GetMapping("/{userId}/engagement")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserEngagementAdmin(@PathVariable Long userId) {

        Object response = userService.getUserEngagementMetrics(userId);

        return ResponseEntity.ok(ApiResponse.success("Engagement metrics retrieved successfully", response));
    }

    /**
     * Get admin users (Admin only)
     */
    @GetMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAdminUsers() {

        List<UserResponse> response = userService.getAdminUsers();

        return ResponseEntity.ok(ApiResponse.success("Admin users retrieved successfully", response));
    }

    /**
     * Get recent users (Admin/Moderator only)
     */
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getRecentUsers(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {

        List<UserResponse> response = userService.getRecentUsers(limit);

        return ResponseEntity.ok(ApiResponse.success("Recent users retrieved successfully", response));
    }

    /**
     * Get user analytics
     */
    @GetMapping("/me/analytics")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserAnalytics(
            @CurrentUser CustomUserPrincipal currentUser) {

        Object response = userService.getUserAnalytics(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("User analytics retrieved successfully", response));
    }

    /**
     * Update user status (Admin only)
     */
    @PostMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam UserStatus status,
            @RequestParam(required = false) String reason) {

        ApiResponse response = userService.updateUserStatus(userId, status, reason);

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk update user status (Admin only)
     */
    @PostMapping("/bulk-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkUpdateUserStatus(
            @RequestParam List<Long> userIds,
            @RequestParam UserStatus status,
            @RequestParam(required = false) String reason) {

        ApiResponse response = userService.bulkUpdateUserStatus(userIds, status, reason);

        return ResponseEntity.ok(response);
    }

    /**
     * Export user data
     */
    @GetMapping("/me/export")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> exportUserData(
            @RequestParam(defaultValue = "json") String format,
            @CurrentUser CustomUserPrincipal currentUser) {

        Object response = userService.exportUserData(currentUser.getId(), format);

        return ResponseEntity.ok(ApiResponse.success("User data exported successfully", response));
    }

    /**
     * Get user suggestions for search/autocomplete
     */
    @GetMapping("/suggestions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getUserSuggestions(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<Map<String, Object>> response = userService.getUserSuggestions(query, limit);

        return ResponseEntity.ok(ApiResponse.success("User suggestions retrieved successfully", response));
    }

    /**
     * Check username availability
     */
    @GetMapping("/check-username/{username}")
    public ResponseEntity<ApiResponse> checkUsernameAvailability(@PathVariable String username) {

        boolean exists = userService.usernameExists(username);

        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("available", !exists);
        data.put("exists", exists);

        return ResponseEntity.ok(ApiResponse.success("Username availability checked", data));
    }

    /**
     * Check email availability
     */
    @GetMapping("/check-email/{email}")
    public ResponseEntity<ApiResponse> checkEmailAvailability(@PathVariable String email) {

        boolean exists = userService.emailExists(email);

        Map<String, Object> data = new HashMap<>();
        data.put("email", email);
        data.put("available", !exists);
        data.put("exists", exists);

        return ResponseEntity.ok(ApiResponse.success("Email availability checked", data));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "UserService");
        health.put("timestamp", java.time.LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
