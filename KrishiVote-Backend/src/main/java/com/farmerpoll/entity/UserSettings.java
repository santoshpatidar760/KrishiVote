package com.farmerpoll.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "user_settings")
public class UserSettings extends BaseEntity {

    @NotNull(message = "User is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "theme", length = 20, nullable = false)
    private String theme = "light";

    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;

    @Column(name = "push_notifications", nullable = false)
    private Boolean pushNotifications = true;

    @Column(name = "sms_notifications", nullable = false)
    private Boolean smsNotifications = false;

    @Column(name = "language", length = 10, nullable = false)
    private String language = "en";

    @Column(name = "timezone", length = 50, nullable = false)
    private String timezone = "UTC";

    @Column(name = "items_per_page", nullable = false)
    private Integer itemsPerPage = 20;

    @Column(name = "show_profile_to_public", nullable = false)
    private Boolean showProfileToPublic = true;

    @Column(name = "allow_poll_notifications", nullable = false)
    private Boolean allowPollNotifications = true;

    @Column(name = "allow_vote_notifications", nullable = false)
    private Boolean allowVoteNotifications = true;

    @Column(name = "allow_analytics_notifications", nullable = false)
    private Boolean allowAnalyticsNotifications = true;

    // Constructors
    public UserSettings() {}

    public UserSettings(User user) {
        this.user = user;
    }

    // Getters and Setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
}
