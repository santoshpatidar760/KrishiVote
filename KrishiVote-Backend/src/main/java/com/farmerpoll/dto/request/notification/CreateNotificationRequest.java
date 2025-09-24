package com.farmerpoll.dto.request.notification;

import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public class CreateNotificationRequest {

    private List<Long> userIds;

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;

    @NotBlank(message = "Message is required")
    @Size(min = 1, max = 1000, message = "Message must be between 1 and 1000 characters")
    private String message;

    @NotNull(message = "Type is required")
    private NotificationType type;

    private NotificationPriority priority = NotificationPriority.NORMAL;

    private String category;

    private String actionUrl;

    private String actionText;

    private LocalDateTime expiryDate;

    private Boolean sendViaEmail = false;

    private Boolean sendViaPush = true;

    private Boolean sendViaSms = false;

    private String relatedEntityType;

    private Long relatedEntityId;

    private String icon;

    private String color;

    private Boolean autoDismiss = false;

    private Integer dismissAfterHours;

    private String metadata;

    // Constructors
    public CreateNotificationRequest() {}

    public CreateNotificationRequest(String title, String message, NotificationType type) {
        this.title = title;
        this.message = message;
        this.type = type;
    }

    // Getters and Setters
    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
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

    public Boolean getSendViaEmail() {
        return sendViaEmail;
    }

    public void setSendViaEmail(Boolean sendViaEmail) {
        this.sendViaEmail = sendViaEmail;
    }

    public Boolean getSendViaPush() {
        return sendViaPush;
    }

    public void setSendViaPush(Boolean sendViaPush) {
        this.sendViaPush = sendViaPush;
    }

    public Boolean getSendViaSms() {
        return sendViaSms;
    }

    public void setSendViaSms(Boolean sendViaSms) {
        this.sendViaSms = sendViaSms;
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
}
