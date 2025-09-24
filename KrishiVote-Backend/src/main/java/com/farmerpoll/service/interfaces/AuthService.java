package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.auth.LoginRequest;
import com.farmerpoll.dto.request.auth.RegisterRequest;
import com.farmerpoll.dto.request.auth.FarmerRegisterRequest;
import com.farmerpoll.dto.request.auth.RefreshTokenRequest;
import com.farmerpoll.dto.request.auth.ChangePasswordRequest;
import com.farmerpoll.dto.request.auth.ForgotPasswordRequest;
import com.farmerpoll.dto.response.auth.AuthResponse;
import com.farmerpoll.dto.response.auth.TokenResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.entity.User;

public interface AuthService {

    /**
     * Register a new user with basic role
     */
    AuthResponse registerUser(RegisterRequest request);

    /**
     * Register a new farmer with farmer role and additional details
     */
    AuthResponse registerFarmer(FarmerRegisterRequest request);

    /**
     * Authenticate user and generate tokens
     */
    AuthResponse login(LoginRequest request);

    /**
     * Refresh access token using refresh token
     */
    TokenResponse refreshToken(RefreshTokenRequest request);

    /**
     * Logout user and invalidate tokens
     */
    ApiResponse logout(String refreshToken, Long userId);

    /**
     * Logout from all devices
     */
    ApiResponse logoutFromAllDevices(Long userId);

    /**
     * Change user password
     */
    ApiResponse changePassword(Long userId, ChangePasswordRequest request);

    /**
     * Send password reset email
     */
    ApiResponse forgotPassword(ForgotPasswordRequest request);

    /**
     * Reset password using reset token
     */
    ApiResponse resetPassword(String resetToken, String newPassword);

    /**
     * Verify email using verification token
     */
    ApiResponse verifyEmail(String verificationToken);

    /**
     * Resend email verification
     */
    ApiResponse resendEmailVerification(String email);

    /**
     * Validate access token
     */
    boolean validateToken(String token);

    /**
     * Get user from token
     */
    User getUserFromToken(String token);

    /**
     * Check if user exists by username or email
     */
    boolean userExists(String usernameOrEmail);

    /**
     * Generate new verification token
     */
    String generateVerificationToken(User user);

    /**
     * Generate password reset token
     */
    String generatePasswordResetToken(User user);

    /**
     * Validate password reset token
     */
    boolean validatePasswordResetToken(String token);

    /**
     * Get user by password reset token
     */
    User getUserByPasswordResetToken(String token);
}
