package com.farmerpoll.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken extends BaseEntity {

    @NotNull(message = "User is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @NotBlank(message = "Token is required")
    @Column(name = "token", nullable = false, unique = true, length = 500)
    private String token;

    @NotNull(message = "Expiry date is required")
    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "device_info", length = 500)
    private String deviceInfo;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    @Column(name = "usage_count", nullable = false)
    private Long usageCount = 0L;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @Column(name = "revoked_by")
    private Long revokedBy;

    @Column(name = "revoke_reason", length = 200)
    private String revokeReason;

    @Column(name = "is_blacklisted", nullable = false)
    private Boolean isBlacklisted = false;

    @Column(name = "blacklisted_at")
    private LocalDateTime blacklistedAt;

    @Column(name = "blacklist_reason", length = 200)
    private String blacklistReason;

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "auto_renewed", nullable = false)
    private Boolean autoRenewed = false;

    @Column(name = "parent_token_id")
    private Long parentTokenId;

    @Column(name = "max_usage_count")
    private Long maxUsageCount = 100L;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "platform", length = 50)
    private String platform;

    @Column(name = "browser", length = 100)
    private String browser;

    // Constructors
    public RefreshToken() {}

    public RefreshToken(User user, String token, LocalDateTime expiryDate) {
        this.user = user;
        this.token = token;
        this.expiryDate = expiryDate;
    }

    public RefreshToken(User user, String token, LocalDateTime expiryDate, String deviceInfo, String ipAddress) {
        this(user, token, expiryDate);
        this.deviceInfo = deviceInfo;
        this.ipAddress = ipAddress;
    }

    // Helper Methods
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiryDate);
    }

    public boolean isValid() {
        return this.isActive && !isExpired() && !this.isBlacklisted;
    }

    public boolean isRevoked() {
        return this.revokedAt != null;
    }

    public boolean canBeUsed() {
        return isValid() && !isRevoked() &&
                (this.maxUsageCount == null || this.usageCount < this.maxUsageCount);
    }

    public void markAsUsed() {
        this.usageCount++;
        this.lastUsedAt = LocalDateTime.now();
    }

    public void revoke(Long revokedBy, String reason) {
        this.isActive = false;
        this.revokedAt = LocalDateTime.now();
        this.revokedBy = revokedBy;
        this.revokeReason = reason;
    }

    public void blacklist(String reason) {
        this.isBlacklisted = true;
        this.blacklistedAt = LocalDateTime.now();
        this.blacklistReason = reason;
        this.isActive = false;
    }

    public void extend(LocalDateTime newExpiryDate) {
        this.expiryDate = newExpiryDate;
    }

    public void renew(String newToken, LocalDateTime newExpiryDate) {
        this.parentTokenId = this.getId();
        this.token = newToken;
        this.expiryDate = newExpiryDate;
        this.autoRenewed = true;
        this.usageCount = 0L;
        this.lastUsedAt = null;
    }

    public long getHoursUntilExpiry() {
        return java.time.Duration.between(LocalDateTime.now(), this.expiryDate).toHours();
    }

    public boolean needsRenewal(int hoursBeforeExpiry) {
        return getHoursUntilExpiry() <= hoursBeforeExpiry;
    }

    // Getters and Setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public Long getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Long usageCount) {
        this.usageCount = usageCount;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }

    public Long getRevokedBy() {
        return revokedBy;
    }

    public void setRevokedBy(Long revokedBy) {
        this.revokedBy = revokedBy;
    }

    public String getRevokeReason() {
        return revokeReason;
    }

    public void setRevokeReason(String revokeReason) {
        this.revokeReason = revokeReason;
    }

    public Boolean getIsBlacklisted() {
        return isBlacklisted;
    }

    public void setIsBlacklisted(Boolean isBlacklisted) {
        this.isBlacklisted = isBlacklisted;
    }

    public LocalDateTime getBlacklistedAt() {
        return blacklistedAt;
    }

    public void setBlacklistedAt(LocalDateTime blacklistedAt) {
        this.blacklistedAt = blacklistedAt;
    }

    public String getBlacklistReason() {
        return blacklistReason;
    }

    public void setBlacklistReason(String blacklistReason) {
        this.blacklistReason = blacklistReason;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Boolean getAutoRenewed() {
        return autoRenewed;
    }

    public void setAutoRenewed(Boolean autoRenewed) {
        this.autoRenewed = autoRenewed;
    }

    public Long getParentTokenId() {
        return parentTokenId;
    }

    public void setParentTokenId(Long parentTokenId) {
        this.parentTokenId = parentTokenId;
    }

    public Long getMaxUsageCount() {
        return maxUsageCount;
    }

    public void setMaxUsageCount(Long maxUsageCount) {
        this.maxUsageCount = maxUsageCount;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }
}
