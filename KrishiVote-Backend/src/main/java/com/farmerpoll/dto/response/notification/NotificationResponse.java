package com.farmerpoll.dto.response.notification;

import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificationResponse {

    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private NotificationPriority priority;
    private String category;
    private boolean isRead;
    private String actionUrl;
    private String actionText;
    private LocalDateTime expiryDate;
    private LocalDateTime readAt;
    private boolean sentViaEmail;
    private boolean sentViaPush;
    private boolean sentViaSms;
    private LocalDateTime emailSentAt;
    private LocalDateTime pushSentAt;
    private LocalDateTime smsSentAt;
    private String relatedEntityType;
    private Long relatedEntityId;
    private String icon;
    private String color;
    private boolean autoDismiss;
    private Integer dismissAfterHours;
    private String metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public NotificationResponse() {}

    // Helper methods
    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }

    public boolean isHighPriority() {
        return NotificationPriority.HIGH.equals(priority) || NotificationPriority.CRITICAL.equals(priority);
    }

    public boolean hasAction() {
        return actionUrl != null && !actionUrl.trim().isEmpty();
    }

    public long getHoursUntilExpiry() {
        if (expiryDate == null) return -1;
        return java.time.Duration.between(LocalDateTime.now(), expiryDate).toHours();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public NotificationPriority getPriority() {
        return priority;
    }

    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public String getActionText() {
        return actionText;
    }

    public void setActionText(String actionText) {
        this.actionText = actionText;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    public boolean isSentViaEmail() {
        return sentViaEmail;
    }

    public void setSentViaEmail(boolean sentViaEmail) {
        this.sentViaEmail = sentViaEmail;
    }

    public boolean isSentViaPush() {
        return sentViaPush;
    }

    public void setSentViaPush(boolean sentViaPush) {
        this.sentViaPush = sentViaPush;
    }

    public boolean isSentViaSms() {
        return sentViaSms;
    }

    public void setSentViaSms(boolean sentViaSms) {
        this.sentViaSms = sentViaSms;
    }

    public LocalDateTime getEmailSentAt() {
        return emailSentAt;
    }

    public void setEmailSentAt(LocalDateTime emailSentAt) {
        this.emailSentAt = emailSentAt;
    }

    public LocalDateTime getPushSentAt() {
        return pushSentAt;
    }

    public void setPushSentAt(LocalDateTime pushSentAt) {
        this.pushSentAt = pushSentAt;
    }

    public LocalDateTime getSmsSentAt() {
        return smsSentAt;
    }

    public void setSmsSentAt(LocalDateTime smsSentAt) {
        this.smsSentAt = smsSentAt;
    }

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public Long getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(Long relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isAutoDismiss() {
        return autoDismiss;
    }

    public void setAutoDismiss(boolean autoDismiss) {
        this.autoDismiss = autoDismiss;
    }

    public Integer getDismissAfterHours() {
        return dismissAfterHours;
    }

    public void setDismissAfterHours(Integer dismissAfterHours) {
        this.dismissAfterHours = dismissAfterHours;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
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
