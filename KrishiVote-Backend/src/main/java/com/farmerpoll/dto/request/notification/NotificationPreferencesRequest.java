package com.farmerpoll.dto.request.notification;

public class NotificationPreferencesRequest {

    private Boolean emailEnabled = true;
    private Boolean smsEnabled = false;
    private Boolean pushEnabled = true;
    private Boolean pollNotifications = true;
    private Boolean voteConfirmations = true;
    private Boolean systemNotifications = true;
    private Boolean marketingNotifications = false;
    private String frequency = "IMMEDIATE"; // IMMEDIATE, DAILY, WEEKLY
    private String quietHoursStart = "22:00";
    private String quietHoursEnd = "08:00";

    // Getters and Setters
    public Boolean getEmailEnabled() { return emailEnabled; }
    public void setEmailEnabled(Boolean emailEnabled) { this.emailEnabled = emailEnabled; }
    public Boolean getSmsEnabled() { return smsEnabled; }
    public void setSmsEnabled(Boolean smsEnabled) { this.smsEnabled = smsEnabled; }
    public Boolean getPushEnabled() { return pushEnabled; }
    public void setPushEnabled(Boolean pushEnabled) { this.pushEnabled = pushEnabled; }
    public Boolean getPollNotifications() { return pollNotifications; }
    public void setPollNotifications(Boolean pollNotifications) { this.pollNotifications = pollNotifications; }
    public Boolean getVoteConfirmations() { return voteConfirmations; }
    public void setVoteConfirmations(Boolean voteConfirmations) { this.voteConfirmations = voteConfirmations; }
    public Boolean getSystemNotifications() { return systemNotifications; }
    public void setSystemNotifications(Boolean systemNotifications) { this.systemNotifications = systemNotifications; }
    public Boolean getMarketingNotifications() { return marketingNotifications; }
    public void setMarketingNotifications(Boolean marketingNotifications) { this.marketingNotifications = marketingNotifications; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public String getQuietHoursStart() { return quietHoursStart; }
    public void setQuietHoursStart(String quietHoursStart) { this.quietHoursStart = quietHoursStart; }
    public String getQuietHoursEnd() { return quietHoursEnd; }
    public void setQuietHoursEnd(String quietHoursEnd) { this.quietHoursEnd = quietHoursEnd; }
}
