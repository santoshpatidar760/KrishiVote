package com.farmerpoll.controller;

import com.farmerpoll.dto.request.user.UpdateUserRequest;
import com.farmerpoll.dto.request.user.UpdatePreferencesRequest;
import com.farmerpoll.dto.response.user.UserProfileResponse;
import com.farmerpoll.dto.response.user.UserActivityResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.service.interfaces.UserService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/profile")
@Validated
@PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ProfileController {

    @Autowired
    private UserService userService;

    /**
     * Get current user profile
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getProfile(@CurrentUser CustomUserPrincipal currentUser) {

        UserProfileResponse profile = userService.getUserProfile(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));
    }

    /**
     * Update profile
     */
    @PutMapping
    public ResponseEntity<ApiResponse> updateProfile(
            @Valid @RequestBody UpdateUserRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        var response = userService.updateUser(currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    /**
     * Upload profile picture
     */
    @PostMapping("/avatar")
    public ResponseEntity<ApiResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.uploadAvatar(currentUser.getId(), file);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete profile picture
     */
    @DeleteMapping("/avatar")
    public ResponseEntity<ApiResponse> deleteAvatar(@CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.deleteAvatar(currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Get profile preferences
     */
    @GetMapping("/preferences")
    public ResponseEntity<ApiResponse> getPreferences(@CurrentUser CustomUserPrincipal currentUser) {

        Object preferences = userService.getUserPreferences(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Preferences retrieved successfully", preferences));
    }

    /**
     * Update preferences
     */
    @PutMapping("/preferences")
    public ResponseEntity<ApiResponse> updatePreferences(
            @Valid @RequestBody UpdatePreferencesRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = userService.updatePreferences(currentUser.getId(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Get profile activity
     */
    @GetMapping("/activity")
    public ResponseEntity<ApiResponse> getActivity(
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit,
            @CurrentUser CustomUserPrincipal currentUser) {

        List<UserActivityResponse> activity = userService.getUserActivity(currentUser.getId(), limit);

        return ResponseEntity.ok(ApiResponse.success("Profile activity retrieved successfully", activity));
    }

    /**
     * Get profile analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse> getAnalytics(@CurrentUser CustomUserPrincipal currentUser) {

        Object analytics = userService.getUserAnalytics(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Profile analytics retrieved successfully", analytics));
    }

    /**
     * Get engagement metrics
     */
    @GetMapping("/engagement")
    public ResponseEntity<ApiResponse> getEngagement(@CurrentUser CustomUserPrincipal currentUser) {

        Object engagement = userService.getUserEngagementMetrics(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Engagement metrics retrieved successfully", engagement));
    }

    /**
     * Export profile data
     */
    @GetMapping("/export")
    public ResponseEntity<ApiResponse> exportData(
            @RequestParam(defaultValue = "json") String format,
            @CurrentUser CustomUserPrincipal currentUser) {

        Object data = userService.exportUserData(currentUser.getId(), format);

        return ResponseEntity.ok(ApiResponse.success("Profile data exported successfully", data));
    }

    /**
     * Update privacy settings
     */
    @PostMapping("/privacy")
    public ResponseEntity<ApiResponse> updatePrivacy(
            @RequestBody Map<String, Object> privacySettings,
            @CurrentUser CustomUserPrincipal currentUser) {

        Map<String, Object> result = new HashMap<>();
        result.put("userId", currentUser.getId());
        result.put("privacySettings", privacySettings);
        result.put("updatedAt", java.time.LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Privacy settings updated successfully", result));
    }

    /**
     * Get profile completion status
     */
    @GetMapping("/completion")
    public ResponseEntity<ApiResponse> getProfileCompletion(@CurrentUser CustomUserPrincipal currentUser) {

        UserProfileResponse profile = userService.getUserProfile(currentUser.getId());

        Map<String, Object> completion = new HashMap<>();
        completion.put("percentage", calculateCompletionPercentage(profile));
        completion.put("missingFields", getMissingFields(profile));
        completion.put("suggestions", getCompletionSuggestions(profile));

        return ResponseEntity.ok(ApiResponse.success("Profile completion retrieved successfully", completion));
    }

    // Helper methods
    private int calculateCompletionPercentage(UserProfileResponse profile) {
        int total = 10;
        int completed = 0;

        if (profile.getFullName() != null) completed++;
        if (profile.getEmail() != null) completed++;
        if (profile.getPhoneNumber() != null) completed++;
        if (profile.getBio() != null) completed++;
        if (profile.getAvatar() != null) completed++;
        if (profile.getIsVerified()) completed++;

        return (completed * 100) / total;
    }

    private List<String> getMissingFields(UserProfileResponse profile) {
        List<String> missing = new java.util.ArrayList<>();

        if (profile.getBio() == null) missing.add("bio");
        if (profile.getAvatar() == null) missing.add("avatar");
        if (!profile.getIsVerified()) missing.add("email_verification");

        return missing;
    }

    private List<String> getCompletionSuggestions(UserProfileResponse profile) {
        List<String> suggestions = new java.util.ArrayList<>();

        if (profile.getBio() == null) suggestions.add("Add a bio to tell others about yourself");
        if (profile.getAvatar() == null) suggestions.add("Upload a profile picture");
        if (!profile.getIsVerified()) suggestions.add("Verify your email address");

        return suggestions;
    }
}
