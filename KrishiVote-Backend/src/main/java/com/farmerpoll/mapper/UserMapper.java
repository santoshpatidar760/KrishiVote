package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.auth.RegisterRequest;
import com.farmerpoll.dto.request.user.UpdateUserRequest;
import com.farmerpoll.dto.response.auth.UserProfileResponse;
import com.farmerpoll.dto.response.user.UserResponse;
import com.farmerpoll.dto.response.user.UserListResponse;
import com.farmerpoll.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    /**
     * Convert User entity to UserResponse DTO
     */
    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setBio(user.getBio());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setIsActive(user.getIsActive());
        response.setIsVerified(user.getIsVerified());
        response.setEmailVerifiedAt(user.getEmailVerifiedAt());
        response.setTwoFactorEnabled(user.getTwoFactorEnabled());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setLastAccessedAt(user.getLastAccessedAt());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }

    /**
     * Convert User entity to UserProfileResponse DTO
     */
    public UserProfileResponse toUserProfileResponse(User user) {
        if (user == null) {
            return null;
        }

        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setBio(user.getBio());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setIsActive(user.getIsActive());
        response.setIsVerified(user.getIsVerified());
        response.setEmailVerifiedAt(user.getEmailVerifiedAt());
        response.setTwoFactorEnabled(user.getTwoFactorEnabled());
        response.setFailedLoginAttempts(user.getFailedLoginAttempts());
        response.setAccountLockedUntil(user.getAccountLockedUntil());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setLastAccessedAt(user.getLastAccessedAt());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }

    /**
     * Convert User entity to UserListResponse DTO
     */
    public UserListResponse toUserListResponse(User user) {
        if (user == null) {
            return null;
        }

        UserListResponse response = new UserListResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setIsActive(user.getIsActive());
        response.setIsVerified(user.getIsVerified());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }

    /**
     * Convert RegisterRequest to User entity
     */
    public User toUser(RegisterRequest request) {
        if (request == null) {
            return null;
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(request.getPassword()); // Will be encoded in service layer
        user.setRole(request.getRole() != null ? request.getRole() : com.farmerpoll.enums.Role.USER);
        user.setIsActive(true);
        user.setIsVerified(false);
        user.setTwoFactorEnabled(false);
        user.setFailedLoginAttempts(0);

        return user;
    }

    /**
     * Update User entity from UpdateUserRequest
     */
    public void updateUserFromRequest(User user, UpdateUserRequest request) {
        if (user == null || request == null) {
            return;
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
    }

    /**
     * Convert list of User entities to list of UserResponse DTOs
     */
    public List<UserResponse> toUserResponseList(List<User> users) {
        if (users == null) {
            return null;
        }

        return users.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of User entities to list of UserListResponse DTOs
     */
    public List<UserListResponse> toUserListResponseList(List<User> users) {
        if (users == null) {
            return null;
        }

        return users.stream()
                .map(this::toUserListResponse)
                .collect(Collectors.toList());
    }
}
