package com.farmerpoll.dto.response.user;

import java.time.LocalDateTime;

public class UserSettingsResponse {

    private Long id;
    private String theme;
    private Boolean emailNotifications;
    private Boolean pushNotifications;
    private Boolean smsNotifications;
    private String language;
    private String timezone;
    private Integer itemsPerPage;
    private Boolean showProfileToPublic;
    private Boolean allowPollNotifications;
    private Boolean allowVoteNotifications;
    private Boolean allowAnalyticsNotifications;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public UserSettingsResponse() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getShowProfileToPublic() {
        return showProfileToPublic;
    }

    public void setShowProfileToPublic(Boolean showProfileToPublic) {
        this.showProfileToPublic = showProfileToPublic;
    }

    public Boolean getAllowPollNotifications() {
        return allowPollNotifications;
    }

    public void setAllowPollNotifications(Boolean allowPollNotifications) {
        this.allowPollNotifications = allowPollNotifications;
    }

    public Boolean getAllowVoteNotifications() {
        return allowVoteNotifications;
    }

    public void setAllowVoteNotifications(Boolean allowVoteNotifications) {
        this.allowVoteNotifications = allowVoteNotifications;
    }

    public Boolean getAllowAnalyticsNotifications() {
        return allowAnalyticsNotifications;
    }

    public void setAllowAnalyticsNotifications(Boolean allowAnalyticsNotifications) {
        this.allowAnalyticsNotifications = allowAnalyticsNotifications;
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
}
