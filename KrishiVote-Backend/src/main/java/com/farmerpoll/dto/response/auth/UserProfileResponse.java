package com.farmerpoll.dto.response.auth;

import com.farmerpoll.enums.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserProfileResponse {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String phoneNumber;
    private Role role;
    private boolean isVerified;
    private boolean isActive;
    private String avatar;
    private String bio;
    private LocalDateTime emailVerifiedAt;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private UserSettingsInfo settings;
    private FarmerProfileInfo farmer;
    private ProfileStats stats;

    // Inner class for user settings
    public static class UserSettingsInfo {
        private String theme;
        private Boolean emailNotifications;
        private Boolean pushNotifications;
        private Boolean smsNotifications;
        private String language;
        private String timezone;
        private Integer itemsPerPage;

        // Constructors
        public UserSettingsInfo() {}

        // Getters and Setters
        public String getTheme() {
            return theme;
        }

        public void setTheme(String theme) {
            this.theme = theme;
        }

        public Boolean getEmailNotifications() {
            return emailNotifications;
        }

        public void setEmailNotifications(Boolean emailNotifications) {
            this.emailNotifications = emailNotifications;
        }

        public Boolean getPushNotifications() {
            return pushNotifications;
        }

        public void setPushNotifications(Boolean pushNotifications) {
            this.pushNotifications = pushNotifications;
        }

        public Boolean getSmsNotifications() {
            return smsNotifications;
        }

        public void setSmsNotifications(Boolean smsNotifications) {
            this.smsNotifications = smsNotifications;
        }

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }

        public String getTimezone() {
            return timezone;
        }

        public void setTimezone(String timezone) {
            this.timezone = timezone;
        }

        public Integer getItemsPerPage() {
            return itemsPerPage;
        }

        public void setItemsPerPage(Integer itemsPerPage) {
            this.itemsPerPage = itemsPerPage;
        }
    }

    // Inner class for farmer profile
    public static class FarmerProfileInfo {
        private Long id;
        private String farmName;
        private String location;
        private String farmSize;
        private String status;
        private boolean isVerified;
        private String registrationNumber;
        private Integer yearsOfExperience;
        private String primaryCrops;

        // Constructors
        public FarmerProfileInfo() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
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

        public String getFarmSize() {
            return farmSize;
        }

        public void setFarmSize(String farmSize) {
            this.farmSize = farmSize;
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

        public String getRegistrationNumber() {
            return registrationNumber;
        }

        public void setRegistrationNumber(String registrationNumber) {
            this.registrationNumber = registrationNumber;
        }

        public Integer getYearsOfExperience() {
            return yearsOfExperience;
        }

        public void setYearsOfExperience(Integer yearsOfExperience) {
            this.yearsOfExperience = yearsOfExperience;
        }

        public String getPrimaryCrops() {
            return primaryCrops;
        }

        public void setPrimaryCrops(String primaryCrops) {
            this.primaryCrops = primaryCrops;
        }
    }

    // Inner class for profile statistics
    public static class ProfileStats {
        private Long totalPolls;
        private Long totalVotes;
        private Long pollsCreated;
        private Double profileCompletion;
        private Integer unreadNotifications;

        // Constructors
        public ProfileStats() {}

        // Getters and Setters
        public Long getTotalPolls() {
            return totalPolls;
        }

        public void setTotalPolls(Long totalPolls) {
            this.totalPolls = totalPolls;
        }

        public Long getTotalVotes() {
            return totalVotes;
        }

        public void setTotalVotes(Long totalVotes) {
            this.totalVotes = totalVotes;
        }

        public Long getPollsCreated() {
            return pollsCreated;
        }

        public void setPollsCreated(Long pollsCreated) {
            this.pollsCreated = pollsCreated;
        }

        public Double getProfileCompletion() {
            return profileCompletion;
        }

        public void setProfileCompletion(Double profileCompletion) {
            this.profileCompletion = profileCompletion;
        }

        public Integer getUnreadNotifications() {
            return unreadNotifications;
        }

        public void setUnreadNotifications(Integer unreadNotifications) {
            this.unreadNotifications = unreadNotifications;
        }
    }

    // Constructors
    public UserProfileResponse() {}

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public LocalDateTime getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public void setEmailVerifiedAt(LocalDateTime emailVerifiedAt) {
        this.emailVerifiedAt = emailVerifiedAt;
    }

    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(LocalDateTime lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public UserSettingsInfo getSettings() {
        return settings;
    }

    public void setSettings(UserSettingsInfo settings) {
        this.settings = settings;
    }

    public FarmerProfileInfo getFarmer() {
        return farmer;
    }

    public void setFarmer(FarmerProfileInfo farmer) {
        this.farmer = farmer;
    }

    public ProfileStats getStats() {
        return stats;
    }

    public void setStats(ProfileStats stats) {
        this.stats = stats;
    }
}
