package com.farmerpoll.dto.request.notification;

import javax.validation.constraints.NotEmpty;
import java.util.List;

public class MarkReadRequest {

    @NotEmpty(message = "Notification IDs are required")
    private List<Long> notificationIds;

    private Boolean markAsRead = true;

    // Constructors
    public MarkReadRequest() {}

    public MarkReadRequest(List<Long> notificationIds) {
        this.notificationIds = notificationIds;
    }

    public MarkReadRequest(List<Long> notificationIds, Boolean markAsRead) {
        this.notificationIds = notificationIds;
        this.markAsRead = markAsRead;
    }

    // Getters and Setters
    public List<Long> getNotificationIds() {
        return notificationIds;
    }

    public void setNotificationIds(List<Long> notificationIds) {
        this.notificationIds = notificationIds;
    }

    public Boolean getMarkAsRead() {
        return markAsRead;
    }

    public void setMarkAsRead(Boolean markAsRead) {
        this.markAsRead = markAsRead;
    }
}
