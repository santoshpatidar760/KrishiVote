package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.auth.ChangePasswordRequest;
import com.farmerpoll.dto.request.user.UpdateProfileRequest;
import com.farmerpoll.dto.response.auth.UserProfileResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {

    /**
     * Get complete user profile with farmer details if exists
     */
    UserProfileResponse getCompleteProfile(Long userId);

    /**
     * Update user profile information
     */
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * Upload and update profile avatar
     */
    UserProfileResponse uploadProfileAvatar(Long userId, MultipartFile avatarFile);

    /**
     * Remove profile avatar
     */
    ApiResponse removeProfileAvatar(Long userId);

    /**
     * Change user password with validation
     */
    ApiResponse changePassword(Long userId, ChangePasswordRequest request);

    /**
     * Get profile completion percentage
     */
    Double getProfileCompletionPercentage(Long userId);

    /**
     * Get profile activity summary
     */
    Object getProfileActivitySummary(Long userId);

    /**
     * Update profile bio
     */
    ApiResponse updateBio(Long userId, String bio);

    /**
     * Update contact information
     */
    ApiResponse updateContactInfo(Long userId, String phoneNumber);

    /**
     * Verify phone number
     */
    ApiResponse verifyPhoneNumber(Long userId, String verificationCode);

    /**
     * Send phone verification code
     */
    ApiResponse sendPhoneVerificationCode(Long userId);

    /**
     * Get profile security settings
     */
    Object getSecuritySettings(Long userId);

    /**
     * Update security settings
     */
    ApiResponse updateSecuritySettings(Long userId, Object securitySettings);

    /**
     * Enable two-factor authentication
     */
    ApiResponse enableTwoFactorAuth(Long userId);

    /**
     * Disable two-factor authentication
     */
    ApiResponse disableTwoFactorAuth(Long userId);

    /**
     * Get profile privacy settings
     */
    Object getPrivacySettings(Long userId);

    /**
     * Update profile privacy settings
     */
    ApiResponse updatePrivacySettings(Long userId, Object privacySettings);
}
