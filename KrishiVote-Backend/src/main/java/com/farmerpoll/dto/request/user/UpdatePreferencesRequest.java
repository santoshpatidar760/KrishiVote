package com.farmerpoll.dto.request.user;

public class UpdatePreferencesRequest {

    private Boolean emailNotifications = true;
    private Boolean smsNotifications = false;
    private Boolean pushNotifications = true;
    private Boolean pollNotifications = true;
    private Boolean marketingEmails = false;
    private String language = "en";
    private String timezone = "Asia/Kolkata";
    private Boolean privateProfile = false;

    // Getters and Setters
    public Boolean getEmailNotifications() { return emailNotifications; }
    public void setEmailNotifications(Boolean emailNotifications) { this.emailNotifications = emailNotifications; }
    public Boolean getSmsNotifications() { return smsNotifications; }
    public void setSmsNotifications(Boolean smsNotifications) { this.smsNotifications = smsNotifications; }
    public Boolean getPushNotifications() { return pushNotifications; }
    public void setPushNotifications(Boolean pushNotifications) { this.pushNotifications = pushNotifications; }
    public Boolean getPollNotifications() { return pollNotifications; }
    public void setPollNotifications(Boolean pollNotifications) { this.pollNotifications = pollNotifications; }
    public Boolean getMarketingEmails() { return marketingEmails; }
    public void setMarketingEmails(Boolean marketingEmails) { this.marketingEmails = marketingEmails; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public Boolean getPrivateProfile() { return privateProfile; }
    public void setPrivateProfile(Boolean privateProfile) { this.privateProfile = privateProfile; }
}
