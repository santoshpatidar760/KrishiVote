package com.farmerpoll.dto.request.notification;

import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import java.time.LocalDateTime;

public class NotificationFilterRequest {

    private NotificationType type;
    private NotificationPriority priority;
    private Boolean isRead;
    private LocalDateTime dateFrom;
    private LocalDateTime dateTo;
    private String category;
    private String sortBy = "createdAt";
    private String sortDirection = "desc";

    // Getters and Setters
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    public NotificationPriority getPriority() { return priority; }
    public void setPriority(NotificationPriority priority) { this.priority = priority; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    public LocalDateTime getDateFrom() { return dateFrom; }
    public void setDateFrom(LocalDateTime dateFrom) { this.dateFrom = dateFrom; }
    public LocalDateTime getDateTo() { return dateTo; }
    public void setDateTo(LocalDateTime dateTo) { this.dateTo = dateTo; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public String getSortDirection() { return sortDirection; }
    public void setSortDirection(String sortDirection) { this.sortDirection = sortDirection; }
}
