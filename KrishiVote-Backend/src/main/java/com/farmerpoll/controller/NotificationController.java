package com.farmerpoll.controller;

import com.farmerpoll.dto.request.notification.CreateNotificationRequest;
import com.farmerpoll.dto.request.notification.NotificationPreferencesRequest;
import com.farmerpoll.dto.request.notification.NotificationFilterRequest;
import com.farmerpoll.dto.response.notification.NotificationResponse;
import com.farmerpoll.dto.response.notification.NotificationStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/notifications")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * Get current user's notifications
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getMyNotifications(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) Boolean unreadOnly,
            @CurrentUser CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<NotificationResponse> response;
        if (Boolean.TRUE.equals(unreadOnly)) {
            response = notificationService.getUnreadNotifications(currentUser.getId(), pageable);
        } else {
            response = notificationService.getUserNotifications(currentUser.getId(), pageable);
        }

        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully", response));
    }

    /**
     * Get unread notifications count
     */
    @GetMapping("/me/unread-count")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUnreadCount(@CurrentUser CustomUserPrincipal currentUser) {

        Long count = notificationService.getUnreadNotificationsCount(currentUser.getId());

        Map<String, Object> response = new HashMap<>();
        response.put("unreadCount", count);
        response.put("userId", currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Unread notifications count retrieved", response));
    }

    /**
     * Get notification by ID
     */
    @GetMapping("/{notificationId}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationById(
            @PathVariable Long notificationId,
            @CurrentUser CustomUserPrincipal currentUser) {

        NotificationResponse response = notificationService.getNotificationById(notificationId, currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Notification retrieved successfully", response));
    }

    /**
     * Mark notification as read
     */
    @PostMapping("/{notificationId}/read")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAsRead(
            @PathVariable Long notificationId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.markAsRead(notificationId, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Mark notification as unread
     */
    @PostMapping("/{notificationId}/unread")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAsUnread(
            @PathVariable Long notificationId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.markAsUnread(notificationId, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Mark all notifications as read
     */
    @PostMapping("/me/mark-all-read")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAllAsRead(@CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.markAllAsRead(currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Delete notification
     */
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteNotification(
            @PathVariable Long notificationId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.deleteNotification(notificationId, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk mark notifications as read
     */
    @PostMapping("/bulk-read")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkMarkAsRead(
            @RequestParam List<Long> notificationIds,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.bulkMarkAsRead(notificationIds, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk delete notifications
     */
    @PostMapping("/bulk-delete")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkDeleteNotifications(
            @RequestParam List<Long> notificationIds,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.bulkDeleteNotifications(notificationIds, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Clear all notifications
     */
    @PostMapping("/me/clear-all")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> clearAllNotifications(@CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.clearAllNotifications(currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Get notifications by type
     */
    @GetMapping("/me/type/{type}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationsByType(
            @PathVariable NotificationType type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @CurrentUser CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<NotificationResponse> response = notificationService.getNotificationsByType(
                currentUser.getId(), type, pageable);

        return ResponseEntity.ok(ApiResponse.success("Notifications by type retrieved successfully", response));
    }

    /**
     * Get notifications by priority
     */
    @GetMapping("/me/priority/{priority}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationsByPriority(
            @PathVariable NotificationPriority priority,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @CurrentUser CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<NotificationResponse> response = notificationService.getNotificationsByPriority(
                currentUser.getId(), priority, pageable);

        return ResponseEntity.ok(ApiResponse.success("Notifications by priority retrieved successfully", response));
    }

    /**
     * Filter notifications with advanced criteria
     */
    @PostMapping("/me/filter")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> filterNotifications(
            @Valid @RequestBody NotificationFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @CurrentUser CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<NotificationResponse> response = notificationService.filterUserNotifications(
                currentUser.getId(), filterRequest, pageable);

        return ResponseEntity.ok(ApiResponse.success("Filtered notifications retrieved successfully", response));
    }

    /**
     * Get notification preferences
     */
    @GetMapping("/me/preferences")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationPreferences(
            @CurrentUser CustomUserPrincipal currentUser) {

        Object preferences = notificationService.getNotificationPreferences(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Notification preferences retrieved successfully", preferences));
    }

    /**
     * Update notification preferences
     */
    @PutMapping("/me/preferences")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateNotificationPreferences(
            @Valid @RequestBody NotificationPreferencesRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.updateNotificationPreferences(
                currentUser.getId(), request);

        return ResponseEntity.ok(response);
    }

    /**
     * Subscribe to notification type
     */
    @PostMapping("/me/subscribe/{type}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> subscribeToNotificationType(
            @PathVariable NotificationType type,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.subscribeToNotificationType(
                currentUser.getId(), type);

        return ResponseEntity.ok(response);
    }

    /**
     * Unsubscribe from notification type
     */
    @PostMapping("/me/unsubscribe/{type}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> unsubscribeFromNotificationType(
            @PathVariable NotificationType type,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.unsubscribeFromNotificationType(
                currentUser.getId(), type);

        return ResponseEntity.ok(response);
    }

    /**
     * Enable/disable push notifications
     */
    @PostMapping("/me/push-notifications/{enabled}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updatePushNotifications(
            @PathVariable boolean enabled,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.updatePushNotifications(currentUser.getId(), enabled);

        return ResponseEntity.ok(response);
    }

    /**
     * Enable/disable email notifications
     */
    @PostMapping("/me/email-notifications/{enabled}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateEmailNotifications(
            @PathVariable boolean enabled,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.updateEmailNotifications(currentUser.getId(), enabled);

        return ResponseEntity.ok(response);
    }

    // Admin endpoints

    /**
     * Create system notification (Admin only)
     */
    @PostMapping("/system")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> createSystemNotification(
            @Valid @RequestBody CreateNotificationRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = notificationService.createSystemNotification(
                request.getTitle(), request.getMessage(), request.getPriority(), currentUser.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Send notification to specific users (Admin only)
     */
    @PostMapping("/send")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> sendNotificationToUsers(
            @RequestParam List<Long> userIds,
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String message,
            @RequestParam(defaultValue = "NORMAL") NotificationPriority priority,
            @RequestParam(defaultValue = "SYSTEM") NotificationType type) {

        ApiResponse response = notificationService.sendNotificationToUsers(
                userIds, title, message, type, priority);

        return ResponseEntity.ok(response);
    }

    /**
     * Send notification to users by role (Admin only)
     */
    @PostMapping("/send-by-role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> sendNotificationByRole(
            @RequestParam com.farmerpoll.enums.Role role,
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String message,
            @RequestParam(defaultValue = "NORMAL") NotificationPriority priority) {

        ApiResponse response = notificationService.sendNotificationToRole(
                role, title, message, priority);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all notifications (Admin only)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllNotifications(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<NotificationResponse> response = notificationService.getAllNotifications(pageable);

        return ResponseEntity.ok(ApiResponse.success("All notifications retrieved successfully", response));
    }

    /**
     * Get notification statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationStatistics() {

        NotificationStatsResponse response = notificationService.getNotificationStatistics();

        return ResponseEntity.ok(ApiResponse.success("Notification statistics retrieved successfully", response));
    }

    /**
     * Get notification insights (Admin only)
     */
    @GetMapping("/insights")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationInsights() {

        Object insights = notificationService.getNotificationInsights();

        return ResponseEntity.ok(ApiResponse.success("Notification insights retrieved successfully", insights));
    }

    /**
     * Get user's notification settings (Admin can view any user)
     */
    @GetMapping("/users/{userId}/preferences")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserNotificationPreferences(@PathVariable Long userId) {

        Object preferences = notificationService.getNotificationPreferences(userId);

        return ResponseEntity.ok(ApiResponse.success("User notification preferences retrieved successfully", preferences));
    }

    /**
     * Delete notification by ID (Admin only)
     */
    @DeleteMapping("/admin/{notificationId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteNotificationAdmin(@PathVariable Long notificationId) {

        ApiResponse response = notificationService.deleteNotificationAdmin(notificationId);

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk delete notifications (Admin only)
     */
    @PostMapping("/admin/bulk-delete")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkDeleteNotificationsAdmin(
            @RequestParam List<Long> notificationIds) {

        ApiResponse response = notificationService.bulkDeleteNotificationsAdmin(notificationIds);

        return ResponseEntity.ok(response);
    }

    /**
     * Mark notification as read for all users (Admin only)
     */
    @PostMapping("/admin/{notificationId}/mark-read-all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAsReadForAllUsers(@PathVariable Long notificationId) {

        ApiResponse response = notificationService.markAsReadForAllUsers(notificationId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get notification delivery status (Admin only)
     */
    @GetMapping("/{notificationId}/delivery-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationDeliveryStatus(@PathVariable Long notificationId) {

        Object status = notificationService.getNotificationDeliveryStatus(notificationId);

        return ResponseEntity.ok(ApiResponse.success("Notification delivery status retrieved successfully", status));
    }

    /**
     * Resend failed notifications (Admin only)
     */
    @PostMapping("/admin/resend-failed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> resendFailedNotifications() {

        ApiResponse response = notificationService.resendFailedNotifications();

        return ResponseEntity.ok(response);
    }

    /**
     * Schedule notification (Admin only)
     */
    @PostMapping("/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> scheduleNotification(
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String message,
            @RequestParam @NotNull LocalDateTime scheduledTime,
            @RequestParam List<Long> userIds,
            @RequestParam(defaultValue = "NORMAL") NotificationPriority priority) {

        ApiResponse response = notificationService.scheduleNotification(
                title, message, scheduledTime, userIds, priority);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get scheduled notifications (Admin only)
     */
    @GetMapping("/scheduled")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getScheduledNotifications(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("scheduledTime").ascending());

        Object response = notificationService.getScheduledNotifications(pageable);

        return ResponseEntity.ok(ApiResponse.success("Scheduled notifications retrieved successfully", response));
    }

    /**
     * Cancel scheduled notification (Admin only)
     */
    @PostMapping("/scheduled/{scheduleId}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> cancelScheduledNotification(@PathVariable Long scheduleId) {

        ApiResponse response = notificationService.cancelScheduledNotification(scheduleId);

        return ResponseEntity.ok(response);
    }

    /**
     * Export notifications (Admin only)
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> exportNotifications(
            @RequestParam(defaultValue = "json") String format,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate) {

        Object response = notificationService.exportNotifications(format, fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success("Notifications exported successfully", response));
    }

    /**
     * Test notification delivery (Admin only)
     */
    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> testNotificationDelivery(
            @RequestParam Long userId,
            @RequestParam @NotBlank String message) {

        ApiResponse response = notificationService.sendTestNotification(userId, message);

        return ResponseEntity.ok(response);
    }

    /**
     * Get notification templates (Admin only)
     */
    @GetMapping("/templates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getNotificationTemplates() {

        List<Object> templates = notificationService.getNotificationTemplates();

        return ResponseEntity.ok(ApiResponse.success("Notification templates retrieved successfully", templates));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "NotificationService");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
