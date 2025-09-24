package com.farmerpoll.dto.response.auth;

import com.farmerpoll.enums.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserInfo user;
    private LocalDateTime timestamp;

    // Inner class for user information
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private Role role;
        private boolean isVerified;
        private String avatar;
        private FarmerInfo farmer;

        // Inner class for farmer information
        public static class FarmerInfo {
            private Long farmerId;
            private String farmName;
            private String location;
            private String status;
            private boolean isVerified;

            // Constructors
            public FarmerInfo() {}

            // Getters and Setters
            public Long getFarmerId() {
                return farmerId;
            }

            public void setFarmerId(Long farmerId) {
                this.farmerId = farmerId;
            }

            public String getFarmName() {
                return farmName;
            }

            public void setFarmName(String farmName) {
                this.farmName = farmName;
            }

            public String getLocation() {
                return location;
            }

            public void setLocation(String location) {
                this.location = location;
            }

            public String getStatus() {
                return status;
            }

            public void setStatus(String status) {
                this.status = status;
            }

            public boolean isVerified() {
                return isVerified;
            }

            public void setVerified(boolean verified) {
                isVerified = verified;
            }
        }

        // Constructors
        public UserInfo() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }

        public boolean isVerified() {
            return isVerified;
        }

        public void setVerified(boolean verified) {
            isVerified = verified;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }

        public FarmerInfo getFarmer() {
            return farmer;
        }

        public void setFarmer(FarmerInfo farmer) {
            this.farmer = farmer;
        }
    }

    // Constructors
    public AuthResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public AuthResponse(String accessToken, String refreshToken, Long expiresIn, UserInfo user) {
        this();
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
        this.user = user;
    }

    // Getters and Setters
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserInfo getUser() {
        return user;
    }

    public void setUser(UserInfo user) {
        this.user = user;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
