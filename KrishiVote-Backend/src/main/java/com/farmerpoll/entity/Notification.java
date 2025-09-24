package com.farmerpoll.entity;

import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_user_id", columnList = "user_id"),
        @Index(name = "idx_notification_type", columnList = "type"),
        @Index(name = "idx_notification_priority", columnList = "priority"),
        @Index(name = "idx_notification_is_read", columnList = "is_read"),
        @Index(name = "idx_notification_created_at", columnList = "created_at"),
        @Index(name = "idx_notification_user_read", columnList = "user_id, is_read"),
        @Index(name = "idx_notification_expiry", columnList = "expiry_date"),
        @Index(name = "idx_notification_related_entity", columnList = "related_entity_type, related_entity_id")
})
public class Notification extends BaseEntity {

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Message is required")
    @Size(min = 1, max = 1000, message = "Message must be between 1 and 1000 characters")
    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @NotNull(message = "Type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private NotificationType type;

    @NotNull(message = "Priority is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private NotificationPriority priority = NotificationPriority.NORMAL;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "action_url", length = 500)
    private String actionUrl;

    @Column(name = "action_text", length = 100)
    private String actionText;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "sent_via_email", nullable = false)
    private Boolean sentViaEmail = false;

    @Column(name = "sent_via_sms", nullable = false)
    private Boolean sentViaSms = false;

    @Column(name = "sent_via_push", nullable = false)
    private Boolean sentViaPush = false;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @Column(name = "sms_sent_at")
    private LocalDateTime smsSentAt;

    @Column(name = "push_sent_at")
    private LocalDateTime pushSentAt;

    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "icon", length = 50)
    private String icon;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "auto_dismiss", nullable = false)
    private Boolean autoDismiss = false;

    @Column(name = "dismiss_after_hours")
    private Integer dismissAfterHours;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    // Additional fields for better functionality
    @Column(name = "is_archived", nullable = false)
    private Boolean isArchived = false;

    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    @Column(name = "is_starred", nullable = false)
    private Boolean isStarred = false;

    @Column(name = "starred_at")
    private LocalDateTime starredAt;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "sent_by")
    private Long sentBy;

    @Column(name = "delivery_status", length = 20)
    private String deliveryStatus = "PENDING";

    @Column(name = "delivery_attempts")
    private Integer deliveryAttempts = 0;

    @Column(name = "last_delivery_attempt")
    private LocalDateTime lastDeliveryAttempt;

    @Column(name = "group_id", length = 100)
    private String groupId;

    @Column(name = "batch_id", length = 100)
    private String batchId;

    @Column(name = "template_id", length = 50)
    private String templateId;

    @Column(name = "localization_key", length = 100)
    private String localizationKey;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "sound", length = 50)
    private String sound;

    @Column(name = "vibration_pattern", length = 100)
    private String vibrationPattern;

    @Column(name = "click_count", nullable = false)
    private Long clickCount = 0L;

    @Column(name = "first_clicked_at")
    private LocalDateTime firstClickedAt;

    @Column(name = "last_clicked_at")
    private LocalDateTime lastClickedAt;

    // Constructors
    public Notification() {}

    public Notification(User user, String title, String message, NotificationType type) {
        this.user = user;
        this.title = title;
        this.message = message;
        this.type = type;
        this.deliveryStatus = "CREATED";
    }

    public Notification(User user, String title, String message, NotificationType type, NotificationPriority priority) {
        this(user, title, message, type);
        this.priority = priority;
    }

    public Notification(User user, String title, String message, NotificationType type,
                        NotificationPriority priority, String actionUrl) {
        this(user, title, message, type, priority);
        this.actionUrl = actionUrl;
    }

    // Helper Methods
    public boolean isExpired() {
        return this.expiryDate != null && LocalDateTime.now().isAfter(this.expiryDate);
    }

    public boolean isHighPriority() {
        return NotificationPriority.HIGH.equals(this.priority) ||
                NotificationPriority.CRITICAL.equals(this.priority);
    }

    public boolean isCritical() {
        return NotificationPriority.CRITICAL.equals(this.priority);
    }

    public boolean isLowPriority() {
        return NotificationPriority.LOW.equals(this.priority);
    }

    public boolean isNormalPriority() {
        return NotificationPriority.NORMAL.equals(this.priority);
    }

    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }

    public void markAsUnread() {
        this.isRead = false;
        this.readAt = null;
    }

    public void markAsStarred() {
        this.isStarred = true;
        this.starredAt = LocalDateTime.now();
    }

    public void unstar() {
        this.isStarred = false;
        this.starredAt = null;
    }

    public void archive() {
        this.isArchived = true;
        this.archivedAt = LocalDateTime.now();
    }

    public void unarchive() {
        this.isArchived = false;
        this.archivedAt = null;
    }

    public void softDelete() {
        this.isDeleted = true;
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.isDeleted = false;
        this.deletedAt = null;
    }

    public boolean shouldAutoDismiss() {
        if (!this.autoDismiss || this.dismissAfterHours == null) {
            return false;
        }
        LocalDateTime dismissTime = this.getCreatedAt().plusHours(this.dismissAfterHours);
        return LocalDateTime.now().isAfter(dismissTime);
    }

    public boolean isActive() {
        return !this.isDeleted && !this.isArchived && !isExpired();
    }

    public boolean hasAction() {
        return this.actionUrl != null && !this.actionUrl.trim().isEmpty();
    }

    public boolean isDelivered() {
        return "DELIVERED".equals(this.deliveryStatus);
    }

    public boolean isPending() {
        return "PENDING".equals(this.deliveryStatus) || "CREATED".equals(this.deliveryStatus);
    }

    public boolean isFailed() {
        return "FAILED".equals(this.deliveryStatus);
    }

    public void setRelatedEntity(String entityType, Long entityId) {
        this.relatedEntityType = entityType;
        this.relatedEntityId = entityId;
    }

    public void incrementClickCount() {
        this.clickCount = (this.clickCount != null ? this.clickCount : 0L) + 1;
        if (this.firstClickedAt == null) {
            this.firstClickedAt = LocalDateTime.now();
        }
        this.lastClickedAt = LocalDateTime.now();
    }

    public void markEmailSent() {
        this.sentViaEmail = true;
        this.emailSentAt = LocalDateTime.now();
        updateDeliveryStatus();
    }

    public void markSmsSent() {
        this.sentViaSms = true;
        this.smsSentAt = LocalDateTime.now();
        updateDeliveryStatus();
    }

    public void markPushSent() {
        this.sentViaPush = true;
        this.pushSentAt = LocalDateTime.now();
        updateDeliveryStatus();
    }

    public void incrementDeliveryAttempt() {
        this.deliveryAttempts = (this.deliveryAttempts != null ? this.deliveryAttempts : 0) + 1;
        this.lastDeliveryAttempt = LocalDateTime.now();
    }

    public void markDelivered() {
        this.deliveryStatus = "DELIVERED";
    }

    public void markFailed() {
        this.deliveryStatus = "FAILED";
        incrementDeliveryAttempt();
    }

    public boolean canRetryDelivery() {
        return "FAILED".equals(this.deliveryStatus) &&
                (this.deliveryAttempts == null || this.deliveryAttempts < 3);
    }

    public long getAgeInMinutes() {
        if (this.getCreatedAt() != null) {
            return java.time.Duration.between(this.getCreatedAt(), LocalDateTime.now()).toMinutes();
        }
        return 0;
    }

    public long getTimeSinceReadInMinutes() {
        if (this.readAt != null) {
            return java.time.Duration.between(this.readAt, LocalDateTime.now()).toMinutes();
        }
        return 0;
    }

    private void updateDeliveryStatus() {
        if (this.sentViaEmail || this.sentViaSms || this.sentViaPush) {
            this.deliveryStatus = "DELIVERED";
        }
    }

    // Static factory methods
    public static Notification createSystemNotification(User user, String title, String message) {
        Notification notification = new Notification(user, title, message, NotificationType.SYSTEM);
        notification.setIcon("system");
        notification.setColor("blue");
        return notification;
    }

    public static Notification createPollNotification(User user, String title, String message, Long pollId) {
        Notification notification = new Notification(user, title, message, NotificationType.POLL_CREATED);
        notification.setRelatedEntity("Poll", pollId);
        notification.setActionUrl("/polls/" + pollId);
        notification.setActionText("View Poll");
        notification.setIcon("poll");
        notification.setColor("green");
        return notification;
    }

    public static Notification createVoteNotification(User user, String title, String message, Long pollId) {
        Notification notification = new Notification(user, title, message, NotificationType.VOTE_CONFIRMATION);
        notification.setRelatedEntity("Poll", pollId);
        notification.setActionUrl("/polls/" + pollId + "/results");
        notification.setActionText("View Results");
        notification.setIcon("vote");
        notification.setColor("orange");
        return notification;
    }

    public static Notification createAccountNotification(User user, String title, String message,
                                                         NotificationPriority priority) {
        Notification notification = new Notification(user, title, message, NotificationType.ACCOUNT_STATUS, priority);
        notification.setIcon("account");
        notification.setColor(priority == NotificationPriority.HIGH ? "red" : "blue");
        return notification;
    }

    public static Notification createUrgentNotification(User user, String title, String message) {
        Notification notification = new Notification(user, title, message, NotificationType.SYSTEM,
                NotificationPriority.CRITICAL);
        notification.setIcon("alert");
        notification.setColor("red");
        notification.setSound("urgent");
        notification.setVibrationPattern("urgent");
        return notification;
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (this.deliveryStatus == null) {
            this.deliveryStatus = "CREATED";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        // Auto-mark as read if clicked
        if (this.clickCount != null && this.clickCount > 0 && !this.isRead) {
            markAsRead();
        }
    }

    // Getters and Setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
        if (isRead && this.readAt == null) {
            this.readAt = LocalDateTime.now();
        } else if (!isRead) {
            this.readAt = null;
        }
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

    public Boolean getSentViaEmail() {
        return sentViaEmail;
    }

    public void setSentViaEmail(Boolean sentViaEmail) {
        this.sentViaEmail = sentViaEmail;
    }

    public Boolean getSentViaSms() {
        return sentViaSms;
    }

    public void setSentViaSms(Boolean sentViaSms) {
        this.sentViaSms = sentViaSms;
    }

    public Boolean getSentViaPush() {
        return sentViaPush;
    }

    public void setSentViaPush(Boolean sentViaPush) {
        this.sentViaPush = sentViaPush;
    }

    public LocalDateTime getEmailSentAt() {
        return emailSentAt;
    }

    public void setEmailSentAt(LocalDateTime emailSentAt) {
        this.emailSentAt = emailSentAt;
    }

    public LocalDateTime getSmsSentAt() {
        return smsSentAt;
    }

    public void setSmsSentAt(LocalDateTime smsSentAt) {
        this.smsSentAt = smsSentAt;
    }

    public LocalDateTime getPushSentAt() {
        return pushSentAt;
    }

    public void setPushSentAt(LocalDateTime pushSentAt) {
        this.pushSentAt = pushSentAt;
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

    public Boolean getAutoDismiss() {
        return autoDismiss;
    }

    public void setAutoDismiss(Boolean autoDismiss) {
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

    // Additional getters and setters for new fields
    public Boolean getIsArchived() {
        return isArchived;
    }

    public void setIsArchived(Boolean isArchived) {
        this.isArchived = isArchived;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public Boolean getIsStarred() {
        return isStarred;
    }

    public void setIsStarred(Boolean isStarred) {
        this.isStarred = isStarred;
    }

    public LocalDateTime getStarredAt() {
        return starredAt;
    }

    public void setStarredAt(LocalDateTime starredAt) {
        this.starredAt = starredAt;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Long getSentBy() {
        return sentBy;
    }

    public void setSentBy(Long sentBy) {
        this.sentBy = sentBy;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public Integer getDeliveryAttempts() {
        return deliveryAttempts;
    }

    public void setDeliveryAttempts(Integer deliveryAttempts) {
        this.deliveryAttempts = deliveryAttempts;
    }

    public LocalDateTime getLastDeliveryAttempt() {
        return lastDeliveryAttempt;
    }

    public void setLastDeliveryAttempt(LocalDateTime lastDeliveryAttempt) {
        this.lastDeliveryAttempt = lastDeliveryAttempt;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getLocalizationKey() {
        return localizationKey;
    }

    public void setLocalizationKey(String localizationKey) {
        this.localizationKey = localizationKey;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getSound() {
        return sound;
    }

    public void setSound(String sound) {
        this.sound = sound;
    }

    public String getVibrationPattern() {
        return vibrationPattern;
    }

    public void setVibrationPattern(String vibrationPattern) {
        this.vibrationPattern = vibrationPattern;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }

    public LocalDateTime getFirstClickedAt() {
        return firstClickedAt;
    }

    public void setFirstClickedAt(LocalDateTime firstClickedAt) {
        this.firstClickedAt = firstClickedAt;
    }

    public LocalDateTime getLastClickedAt() {
        return lastClickedAt;
    }

    public void setLastClickedAt(LocalDateTime lastClickedAt) {
        this.lastClickedAt = lastClickedAt;
    }

    // toString method
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", priority=" + priority +
                ", isRead=" + isRead +
                ", user=" + (user != null ? user.getId() : null) +
                ", createdAt=" + getCreatedAt() +
                '}';
    }

    // equals and hashCode based on ID (inherited from BaseEntity)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Notification notification = (Notification) obj;
        return getId() != null && getId().equals(notification.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
