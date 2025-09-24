package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.notification.CreateNotificationRequest;
import com.farmerpoll.dto.request.notification.UpdateNotificationRequest;
import com.farmerpoll.dto.request.notification.MarkReadRequest;
import com.farmerpoll.dto.response.notification.NotificationResponse;
import com.farmerpoll.dto.response.notification.NotificationListResponse;
import com.farmerpoll.dto.response.notification.NotificationStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface NotificationService {

    /**
     * Create a notification
     */
    NotificationResponse createNotification(CreateNotificationRequest request);

    /**
     * Send notification to user
     */
    NotificationResponse sendNotificationToUser(Long userId, String title, String message, NotificationType type);

    /**
     * Send notification to multiple users
     */
    ApiResponse sendNotificationToUsers(List<Long> userIds, String title, String message, NotificationType type);

    /**
     * Send bulk notification
     */
    ApiResponse sendBulkNotification(CreateNotificationRequest request, List<Long> userIds);

    /**
     * Get notification by ID
     */
    NotificationResponse getNotificationById(Long notificationId);

    /**
     * Get user notifications
     */
    PagedResponse<NotificationResponse> getUserNotifications(Long userId, Pageable pageable);

    /**
     * Get unread notifications
     */
    PagedResponse<NotificationResponse> getUnreadNotifications(Long userId, Pageable pageable);

    /**
     * Get notifications by type
     */
    PagedResponse<NotificationResponse> getNotificationsByType(Long userId, NotificationType type, Pageable pageable);

    /**
     * Get notifications by priority
     */
    PagedResponse<NotificationResponse> getNotificationsByPriority(Long userId, NotificationPriority priority, Pageable pageable);

    /**
     * Get high priority notifications
     */
    List<NotificationResponse> getHighPriorityNotifications(Long userId);

    /**
     * Mark notification as read
     */
    ApiResponse markAsRead(Long notificationId, Long userId);

    /**
     * Mark multiple notifications as read
     */
    ApiResponse markMultipleAsRead(MarkReadRequest request);

    /**
     * Mark all notifications as read
     */
    ApiResponse markAllAsRead(Long userId);

    /**
     * Mark notification as unread
     */
    ApiResponse markAsUnread(Long notificationId, Long userId);

    /**
     * Delete notification
     */
    ApiResponse deleteNotification(Long notificationId, Long userId);

    /**
     * Delete multiple notifications
     */
    ApiResponse deleteMultipleNotifications(List<Long> notificationIds, Long userId);

    /**
     * Clear all notifications
     */
    ApiResponse clearAllNotifications(Long userId);

    /**
     * Get notification count
     */
    Long getNotificationCount(Long userId);

    /**
     * Get unread notification count
     */
    Long getUnreadNotificationCount(Long userId);

    /**
     * Get notification statistics
     */
    NotificationStatsResponse getNotificationStatistics(Long userId);

    /**
     * Send poll notification
     */
    ApiResponse sendPollNotification(Long pollId, NotificationType type);

    /**
     * Send vote confirmation notification
     */
    ApiResponse sendVoteConfirmationNotification(Long farmerId, Long pollId);

    /**
     * Send farmer verification notification
     */
    ApiResponse sendFarmerVerificationNotification(Long farmerId, boolean isApproved, String reason);

    /**
     * Send system notification
     */
    ApiResponse sendSystemNotification(String title, String message, NotificationPriority priority);

    /**
     * Send welcome notification
     */
    ApiResponse sendWelcomeNotification(Long userId);

    /**
     * Send password change notification
     */
    ApiResponse sendPasswordChangeNotification(Long userId);

    /**
     * Schedule notification
     */
    ApiResponse scheduleNotification(CreateNotificationRequest request, java.time.LocalDateTime scheduledTime);

    /**
     * Send email notification
     */
    ApiResponse sendEmailNotification(Long notificationId);

    /**
     * Send push notification
     */
    ApiResponse sendPushNotification(Long notificationId);

    /**
     * Send SMS notification
     */
    ApiResponse sendSmsNotification(Long notificationId);

    /**
     * Process notification queue
     */
    void processNotificationQueue();

    /**
     * Get delivery status
     */
    Object getDeliveryStatus(Long notificationId);

    /**
     * Retry failed notifications
     */
    ApiResponse retryFailedNotifications();

    /**
     * Get notification templates
     */
    List<Object> getNotificationTemplates();

    /**
     * Create notification template
     */
    ApiResponse createNotificationTemplate(String templateName, String template);

    /**
     * Update user notification preferences
     */
    ApiResponse updateNotificationPreferences(Long userId, Map<String, Boolean> preferences);

    /**
     * Get user notification preferences
     */
    Object getUserNotificationPreferences(Long userId);

    /**
     * Auto-dismiss expired notifications
     */
    ApiResponse autoDismissExpiredNotifications();

    /**
     * Get notification insights
     */
    Object getNotificationInsights();

    /**
     * Get notification engagement metrics
     */
    Object getNotificationEngagementMetrics();

    /**
     * Export notification data
     */
    Object exportNotificationData(Long userId, String format);
}
