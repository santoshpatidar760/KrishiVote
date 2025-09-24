package com.farmerpoll.dto.request.notification;

import com.farmerpoll.enums.NotificationPriority;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;

public class UpdateNotificationRequest {

    @Size(min = 1, max = 200, message = "Title must be between 1 and 200 characters")
    private String title;

    @Size(min = 1, max = 1000, message = "Message must be between 1 and 1000 characters")
    private String message;

    private NotificationPriority priority;

    private String category;

    private String actionUrl;

    private String actionText;

    private LocalDateTime expiryDate;

    private String icon;

    private String color;

    private Boolean autoDismiss;

    private Integer dismissAfterHours;

    private String metadata;

    // Constructors
    public UpdateNotificationRequest() {}

    // Getters and Setters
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
