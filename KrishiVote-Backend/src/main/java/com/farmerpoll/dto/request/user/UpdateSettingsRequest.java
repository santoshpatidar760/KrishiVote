package com.farmerpoll.dto.request.user;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

public class UpdateSettingsRequest {

    private String theme = "light";

    private Boolean emailNotifications = true;

    private Boolean pushNotifications = true;

    private Boolean smsNotifications = false;

    private String language = "en";

    private String timezone = "UTC";

    @Min(value = 5, message = "Items per page must be at least 5")
    @Max(value = 100, message = "Items per page cannot exceed 100")
    private Integer itemsPerPage = 20;

    private Boolean showProfileToPublic = true;

    private Boolean allowPollNotifications = true;

    private Boolean allowVoteNotifications = true;

    private Boolean allowAnalyticsNotifications = true;

    // Constructors
    public UpdateSettingsRequest() {}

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
}
