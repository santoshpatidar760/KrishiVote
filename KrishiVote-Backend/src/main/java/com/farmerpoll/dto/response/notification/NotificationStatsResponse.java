package com.farmerpoll.dto.response.notification;

import java.util.Map;

public class NotificationStatsResponse {

    private Long totalNotifications;
    private Long unreadNotifications;
    private Long readNotifications;
    private Long highPriorityNotifications;
    private Long criticalNotifications;
    private Map<String, Long> notificationsByType;
    private Map<String, Long> notificationsByPriority;
    private Map<String, Long> notificationsByCategory;
    private Double readRate;
    private Long notificationsThisWeek;
    private Long notificationsThisMonth;
    private Long expiredNotifications;
    private String mostCommonType;
    private Double averageReadTime;
    private Long actionableNotifications;
    private Long actionsCompleted;

    // Constructors
    public NotificationStatsResponse() {}

    // Getters and Setters
    public Long getTotalNotifications() {
        return totalNotifications;
    }

    public void setTotalNotifications(Long totalNotifications) {
        this.totalNotifications = totalNotifications;
    }

    public Long getUnreadNotifications() {
        return unreadNotifications;
    }

    public void setUnreadNotifications(Long unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }

    public Long getReadNotifications() {
        return readNotifications;
    }

    public void setReadNotifications(Long readNotifications) {
        this.readNotifications = readNotifications;
    }

    public Long getHighPriorityNotifications() {
        return highPriorityNotifications;
    }

    public void setHighPriorityNotifications(Long highPriorityNotifications) {
        this.highPriorityNotifications = highPriorityNotifications;
    }

    public Long getCriticalNotifications() {
        return criticalNotifications;
    }

    public void setCriticalNotifications(Long criticalNotifications) {
        this.criticalNotifications = criticalNotifications;
    }

    public Map<String, Long> getNotificationsByType() {
        return notificationsByType;
    }

    public void setNotificationsByType(Map<String, Long> notificationsByType) {
        this.notificationsByType = notificationsByType;
    }

    public Map<String, Long> getNotificationsByPriority() {
        return notificationsByPriority;
    }

    public void setNotificationsByPriority(Map<String, Long> notificationsByPriority) {
        this.notificationsByPriority = notificationsByPriority;
    }

    public Map<String, Long> getNotificationsByCategory() {
        return notificationsByCategory;
    }

    public void setNotificationsByCategory(Map<String, Long> notificationsByCategory) {
        this.notificationsByCategory = notificationsByCategory;
    }

    public Double getReadRate() {
        return readRate;
    }

    public void setReadRate(Double readRate) {
        this.readRate = readRate;
    }

    public Long getNotificationsThisWeek() {
        return notificationsThisWeek;
    }

    public void setNotificationsThisWeek(Long notificationsThisWeek) {
        this.notificationsThisWeek = notificationsThisWeek;
    }

    public Long getNotificationsThisMonth() {
        return notificationsThisMonth;
    }

    public void setNotificationsThisMonth(Long notificationsThisMonth) {
        this.notificationsThisMonth = notificationsThisMonth;
    }

    public Long getExpiredNotifications() {
        return expiredNotifications;
    }

    public void setExpiredNotifications(Long expiredNotifications) {
        this.expiredNotifications = expiredNotifications;
    }

    public String getMostCommonType() {
        return mostCommonType;
    }

    public void setMostCommonType(String mostCommonType) {
        this.mostCommonType = mostCommonType;
    }

    public Double getAverageReadTime() {
        return averageReadTime;
    }

    public void setAverageReadTime(Double averageReadTime) {
        this.averageReadTime = averageReadTime;
    }

    public Long getActionableNotifications() {
        return actionableNotifications;
    }

    public void setActionableNotifications(Long actionableNotifications) {
        this.actionableNotifications = actionableNotifications;
    }

    public Long getActionsCompleted() {
        return actionsCompleted;
    }

    public void setActionsCompleted(Long actionsCompleted) {
        this.actionsCompleted = actionsCompleted;
    }
}
