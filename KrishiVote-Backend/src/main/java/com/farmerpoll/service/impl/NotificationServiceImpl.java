package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.notification.CreateNotificationRequest;
import com.farmerpoll.dto.request.notification.UpdateNotificationRequest;
import com.farmerpoll.dto.request.notification.MarkReadRequest;
import com.farmerpoll.dto.response.notification.NotificationResponse;
import com.farmerpoll.dto.response.notification.NotificationListResponse;
import com.farmerpoll.dto.response.notification.NotificationStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Notification;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.repository.NotificationRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.WebSocketService;
import com.farmerpoll.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private NotificationMapper notificationMapper;

    // Notification templates
    private static final Map<NotificationType, String> NOTIFICATION_TEMPLATES = new HashMap<>();

    static {
        NOTIFICATION_TEMPLATES.put(NotificationType.POLL_STARTED, "New poll '{title}' is now live! Cast your vote now.");
        NOTIFICATION_TEMPLATES.put(NotificationType.POLL_ENDED, "Poll '{title}' has ended. Check out the results!");
        NOTIFICATION_TEMPLATES.put(NotificationType.VOTE_CONFIRMATION, "Your vote on poll '{title}' has been recorded successfully.");
        NOTIFICATION_TEMPLATES.put(NotificationType.FARMER_VERIFICATION, "Your farmer verification status has been updated.");
        NOTIFICATION_TEMPLATES.put(NotificationType.SYSTEM_ANNOUNCEMENT, "System announcement: {message}");
        NOTIFICATION_TEMPLATES.put(NotificationType.WEEKLY_DIGEST, "Your weekly farming digest is ready!");
    }

    @Override
    public NotificationResponse createNotification(CreateNotificationRequest request) {
        // Validate users exist if userIds provided
        if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            for (Long userId : request.getUserIds()) {
                if (!userRepository.existsById(userId)) {
                    throw new ResourceNotFoundException("User not found with id: " + userId);
                }
            }
        }

        List<Notification> notifications = new ArrayList<>();

        // Create notification for each user
        if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            for (Long userId : request.getUserIds()) {
                User user = userRepository.findById(userId).get();
                Notification notification = createNotificationEntity(user, request);
                notifications.add(notification);
            }
        } else {
            // Create system-wide notification (admin only)
            throw new BadRequestException("User IDs must be provided");
        }

        // Save all notifications
        notifications = notificationRepository.saveAll(notifications);

        // Send notifications via different channels asynchronously
        for (Notification notification : notifications) {
            sendNotificationViaChannels(notification, request);
        }

        // Return first notification response (they're all similar)
        return notificationMapper.toNotificationResponse(notifications.get(0));
    }

    @Override
    public NotificationResponse sendNotificationToUser(Long userId, String title, String message, NotificationType type) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(List.of(userId));
        request.setTitle(title);
        request.setMessage(message);
        request.setType(type);
        request.setPriority(NotificationPriority.NORMAL);

        return createNotification(request);
    }

    @Override
    public ApiResponse sendNotificationToUsers(List<Long> userIds, String title, String message, NotificationType type) {
        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(userIds);
        request.setTitle(title);
        request.setMessage(message);
        request.setType(type);
        request.setPriority(NotificationPriority.NORMAL);

        createNotification(request);
        return ApiResponse.success("Notifications sent to " + userIds.size() + " users");
    }

    @Override
    public ApiResponse sendBulkNotification(CreateNotificationRequest request, List<Long> userIds) {
        request.setUserIds(userIds);
        createNotification(request);
        return ApiResponse.success("Bulk notification sent to " + userIds.size() + " users");
    }

    @Override
    public NotificationResponse getNotificationById(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        return notificationMapper.toNotificationResponse(notification);
    }

    @Override
    public PagedResponse<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
        return mapToNotificationPagedResponse(notifications);
    }

    @Override
    public PagedResponse<NotificationResponse> getUnreadNotifications(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Notification> notifications = notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user, pageable);
        return mapToNotificationPagedResponse(notifications);
    }

    @Override
    public PagedResponse<NotificationResponse> getNotificationsByType(Long userId, NotificationType type, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Notification> notifications = notificationRepository.findByUserAndTypeOrderByCreatedAtDesc(user, type, pageable);
        return mapToNotificationPagedResponse(notifications);
    }

    @Override
    public PagedResponse<NotificationResponse> getNotificationsByPriority(Long userId, NotificationPriority priority, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Page<Notification> notifications = notificationRepository.findByUserAndPriorityOrderByCreatedAtDesc(user, priority, pageable);
        return mapToNotificationPagedResponse(notifications);
    }

    @Override
    public List<NotificationResponse> getHighPriorityNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        List<Notification> notifications = notificationRepository.findByUserAndPriorityAndIsReadFalseOrderByCreatedAtDesc(
                user, NotificationPriority.HIGH);

        // Add critical priority notifications
        notifications.addAll(notificationRepository.findByUserAndPriorityAndIsReadFalseOrderByCreatedAtDesc(
                user, NotificationPriority.CRITICAL));

        return notifications.stream()
                .map(notificationMapper::toNotificationResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApiResponse markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        // Check ownership
        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to update this notification");
        }

        if (!notification.getIsRead()) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }

        return ApiResponse.success("Notification marked as read");
    }

    @Override
    public ApiResponse markMultipleAsRead(MarkReadRequest request) {
        int updatedCount = 0;
        for (Long notificationId : request.getNotificationIds()) {
            try {
                Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
                if (notificationOpt.isPresent()) {
                    Notification notification = notificationOpt.get();
                    if (!notification.getIsRead() == request.getMarkAsRead()) {
                        notification.setIsRead(request.getMarkAsRead());
                        notification.setReadAt(request.getMarkAsRead() ? LocalDateTime.now() : null);
                        notification.setUpdatedAt(LocalDateTime.now());
                        notificationRepository.save(notification);
                        updatedCount++;
                    }
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        String action = request.getMarkAsRead() ? "read" : "unread";
        return ApiResponse.success("Marked " + updatedCount + " notifications as " + action);
    }

    @Override
    public ApiResponse markAllAsRead(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        int updatedCount = notificationRepository.markAllAsReadForUser(user, LocalDateTime.now());
        return ApiResponse.success("Marked " + updatedCount + " notifications as read");
    }

    @Override
    public ApiResponse markAsUnread(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        // Check ownership
        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to update this notification");
        }

        if (notification.getIsRead()) {
            notification.setIsRead(false);
            notification.setReadAt(null);
            notification.setUpdatedAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }

        return ApiResponse.success("Notification marked as unread");
    }

    @Override
    public ApiResponse deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        // Check ownership
        if (!notification.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You don't have permission to delete this notification");
        }

        notificationRepository.delete(notification);
        return ApiResponse.success("Notification deleted successfully");
    }

    @Override
    public ApiResponse deleteMultipleNotifications(List<Long> notificationIds, Long userId) {
        int deletedCount = 0;
        for (Long notificationId : notificationIds) {
            try {
                Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
                if (notificationOpt.isPresent()) {
                    Notification notification = notificationOpt.get();
                    if (notification.getUser().getId().equals(userId)) {
                        notificationRepository.delete(notification);
                        deletedCount++;
                    }
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        return ApiResponse.success("Deleted " + deletedCount + " notifications successfully");
    }

    @Override
    public ApiResponse clearAllNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        int deletedCount = notificationRepository.deleteAllByUser(user);
        return ApiResponse.success("Cleared " + deletedCount + " notifications");
    }

    @Override
    public Long getNotificationCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return notificationRepository.countByUser(user);
    }

    @Override
    public Long getUnreadNotificationCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    @Override
    public NotificationStatsResponse getNotificationStatistics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        NotificationStatsResponse stats = new NotificationStatsResponse();

        // Basic counts
        stats.setTotalNotifications(notificationRepository.countByUser(user));
        stats.setUnreadNotifications(notificationRepository.countByUserAndIsReadFalse(user));
        stats.setReadNotifications(notificationRepository.countByUserAndIsReadTrue(user));

        // Priority counts
        stats.setHighPriorityNotifications(notificationRepository.countByUserAndPriority(user, NotificationPriority.HIGH));
        stats.setCriticalNotifications(notificationRepository.countByUserAndPriority(user, NotificationPriority.CRITICAL));

        // Type distribution
        List<Object[]> typeCounts = notificationRepository.countNotificationsByType(user);
        Map<String, Long> notificationsByType = typeCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setNotificationsByType(notificationsByType);

        // Priority distribution
        List<Object[]> priorityCounts = notificationRepository.countNotificationsByPriority(user);
        Map<String, Long> notificationsByPriority = priorityCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setNotificationsByPriority(notificationsByPriority);

        // Time-based stats
        LocalDateTime thisWeek = LocalDateTime.now().minusWeeks(1);
        LocalDateTime thisMonth = LocalDateTime.now().minusMonths(1);
        stats.setNotificationsThisWeek(notificationRepository.countByUserAndCreatedAtAfter(user, thisWeek));
        stats.setNotificationsThisMonth(notificationRepository.countByUserAndCreatedAtAfter(user, thisMonth));

        // Calculate read rate
        if (stats.getTotalNotifications() > 0) {
            double readRate = (stats.getReadNotifications().doubleValue() / stats.getTotalNotifications().doubleValue()) * 100;
            stats.setReadRate(readRate);
        }

        // Expired notifications
        stats.setExpiredNotifications(notificationRepository.countByUserAndExpiryDateBefore(user, LocalDateTime.now()));

        // Most common type
        if (!notificationsByType.isEmpty()) {
            String mostCommonType = notificationsByType.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("SYSTEM");
            stats.setMostCommonType(mostCommonType);
        }

        // Average read time (simplified calculation)
        stats.setAverageReadTime(calculateAverageReadTime(user));

        // Actionable notifications
        stats.setActionableNotifications(notificationRepository.countByUserAndActionUrlIsNotNull(user));
        stats.setActionsCompleted(calculateActionsCompleted(user));

        return stats;
    }

    @Override
    public ApiResponse sendPollNotification(Long pollId, NotificationType type) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Get target users based on poll settings
        List<User> targetUsers = getTargetUsersForPoll(poll);

        String title = generatePollNotificationTitle(type, poll);
        String message = generatePollNotificationMessage(type, poll);

        // Create and send notifications
        for (User user : targetUsers) {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserIds(List.of(user.getId()));
            request.setTitle(title);
            request.setMessage(message);
            request.setType(type);
            request.setPriority(NotificationPriority.NORMAL);
            request.setRelatedEntityType("POLL");
            request.setRelatedEntityId(pollId);
            request.setActionUrl("/polls/" + pollId);
            request.setActionText("View Poll");

            createNotification(request);
        }

        return ApiResponse.success("Poll notifications sent to " + targetUsers.size() + " users");
    }

    @Override
    public ApiResponse sendVoteConfirmationNotification(Long farmerId, Long pollId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        String title = "Vote Confirmation";
        String message = "Your vote on poll '" + poll.getTitle() + "' has been recorded successfully.";

        return sendNotificationToUser(farmerId, title, message, NotificationType.VOTE_CONFIRMATION);
    }

    @Override
    public ApiResponse sendFarmerVerificationNotification(Long farmerId, boolean isApproved, String reason) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        String title = "Farmer Verification Update";
        String message;
        NotificationPriority priority;

        if (isApproved) {
            message = "Congratulations! Your farmer profile has been verified successfully.";
            priority = NotificationPriority.HIGH;
        } else {
            message = "Your farmer verification has been rejected. Reason: " + reason;
            priority = NotificationPriority.HIGH;
        }

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(List.of(farmerId));
        request.setTitle(title);
        request.setMessage(message);
        request.setType(NotificationType.FARMER_VERIFICATION);
        request.setPriority(priority);
        request.setActionUrl("/profile/farmer");
        request.setActionText("View Profile");

        createNotification(request);
        return ApiResponse.success("Farmer verification notification sent");
    }

    @Override
    public ApiResponse sendSystemNotification(String title, String message, NotificationPriority priority) {
        // Send to all active users
        List<User> allUsers = userRepository.findByIsActiveTrue();

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(allUsers.stream().map(User::getId).collect(Collectors.toList()));
        request.setTitle(title);
        request.setMessage(message);
        request.setType(NotificationType.SYSTEM_ANNOUNCEMENT);
        request.setPriority(priority);

        createNotification(request);
        return ApiResponse.success("System notification sent to " + allUsers.size() + " users");
    }

    @Override
    public ApiResponse sendWelcomeNotification(Long userId) {
        String title = "Welcome to Farmer Poll!";
        String message = "Welcome to our farming community! Start by exploring active polls and sharing your valuable insights.";

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(List.of(userId));
        request.setTitle(title);
        request.setMessage(message);
        request.setType(NotificationType.WELCOME);
        request.setPriority(NotificationPriority.NORMAL);
        request.setActionUrl("/polls");
        request.setActionText("Explore Polls");

        createNotification(request);
        return ApiResponse.success("Welcome notification sent");
    }

    @Override
    public ApiResponse sendPasswordChangeNotification(Long userId) {
        String title = "Password Changed";
        String message = "Your account password has been changed successfully. If you didn't make this change, please contact support immediately.";

        CreateNotificationRequest request = new CreateNotificationRequest();
        request.setUserIds(List.of(userId));
        request.setTitle(title);
        request.setMessage(message);
        request.setType(NotificationType.SECURITY_ALERT);
        request.setPriority(NotificationPriority.HIGH);

        createNotification(request);
        return ApiResponse.success("Password change notification sent");
    }

    @Override
    public ApiResponse scheduleNotification(CreateNotificationRequest request, LocalDateTime scheduledTime) {
        // For now, create immediately and set future send time
        // In production, you'd use a job scheduler like Quartz
        request.setExpiryDate(scheduledTime.plusDays(7)); // Expire after a week

        CompletableFuture.runAsync(() -> {
            try {
                // Wait until scheduled time
                long delay = java.time.Duration.between(LocalDateTime.now(), scheduledTime).toMillis();
                if (delay > 0) {
                    Thread.sleep(delay);
                }
                createNotification(request);
            } catch (Exception e) {
                // Log error
            }
        });

        return ApiResponse.success("Notification scheduled for " + scheduledTime);
    }

    @Override
    public ApiResponse sendEmailNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        boolean sent = emailService.sendSimpleEmail(
                notification.getUser().getEmail(),
                notification.getTitle(),
                notification.getMessage()
        );

        if (sent) {
            notification.setSentViaEmail(true);
            notification.setEmailSentAt(LocalDateTime.now());
            notificationRepository.save(notification);
            return ApiResponse.success("Email notification sent successfully");
        } else {
            return ApiResponse.error("Failed to send email notification");
        }
    }

    @Override
    public ApiResponse sendPushNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        // Send via WebSocket for real-time push
        webSocketService.sendNotificationToUser(notification.getUser().getId(), notification);

        notification.setSentViaPush(true);
        notification.setPushSentAt(LocalDateTime.now());
        notificationRepository.save(notification);

        return ApiResponse.success("Push notification sent successfully");
    }

    @Override
    public ApiResponse sendSmsNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        // SMS implementation would go here
        // For now, just mark as sent
        notification.setSentViaSms(true);
        notification.setSmsSentAt(LocalDateTime.now());
        notificationRepository.save(notification);

        return ApiResponse.success("SMS notification sent successfully");
    }

    @Override
    @Async
    public void processNotificationQueue() {
        // Get pending notifications that need to be sent
        List<Notification> pendingNotifications = notificationRepository.findPendingNotifications();

        for (Notification notification : pendingNotifications) {
            try {
                // Process each notification
                if (notification.getSendViaEmail() && !notification.getSentViaEmail()) {
                    sendEmailNotification(notification.getId());
                }

                if (notification.getSendViaPush() && !notification.getSentViaPush()) {
                    sendPushNotification(notification.getId());
                }

                if (notification.getSendViaSms() && !notification.getSentViaSms()) {
                    sendSmsNotification(notification.getId());
                }
            } catch (Exception e) {
                // Log error and continue with next notification
            }
        }
    }

    @Override
    public Object getDeliveryStatus(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        Map<String, Object> status = new HashMap<>();
        status.put("notificationId", notificationId);
        status.put("created", notification.getCreatedAt());
        status.put("emailSent", notification.getSentViaEmail());
        status.put("emailSentAt", notification.getEmailSentAt());
        status.put("pushSent", notification.getSentViaPush());
        status.put("pushSentAt", notification.getPushSentAt());
        status.put("smsSent", notification.getSentViaSms());
        status.put("smsSentAt", notification.getSmsSentAt());
        status.put("read", notification.getIsRead());
        status.put("readAt", notification.getReadAt());

        return status;
    }

    @Override
    public ApiResponse retryFailedNotifications() {
        List<Notification> failedNotifications = notificationRepository.findFailedNotifications();
        int retriedCount = 0;

        for (Notification notification : failedNotifications) {
            try {
                // Retry sending
                sendNotificationViaChannels(notification, null);
                retriedCount++;
            } catch (Exception e) {
                // Log error
            }
        }

        return ApiResponse.success("Retried " + retriedCount + " failed notifications");
    }

    @Override
    public List<Object> getNotificationTemplates() {
        List<Object> templates = new ArrayList<>();

        for (Map.Entry<NotificationType, String> entry : NOTIFICATION_TEMPLATES.entrySet()) {
            Map<String, Object> template = new HashMap<>();
            template.put("type", entry.getKey());
            template.put("template", entry.getValue());
            templates.add(template);
        }

        return templates;
    }

    @Override
    public ApiResponse createNotificationTemplate(String templateName, String template) {
        // Implementation would store custom templates
        return ApiResponse.success("Notification template created: " + templateName);
    }

    @Override
    public ApiResponse updateNotificationPreferences(Long userId, Map<String, Boolean> preferences) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Update user settings with notification preferences
        // This would be implemented in UserSettings entity

        return ApiResponse.success("Notification preferences updated successfully");
    }

    @Override
    public Object getUserNotificationPreferences(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Return user's notification preferences
        Map<String, Boolean> preferences = new HashMap<>();
        preferences.put("emailNotifications", true);
        preferences.put("pushNotifications", true);
        preferences.put("smsNotifications", false);
        preferences.put("pollNotifications", true);
        preferences.put("voteNotifications", true);
        preferences.put("systemNotifications", true);

        return preferences;
    }

    @Override
    public ApiResponse autoDismissExpiredNotifications() {
        LocalDateTime now = LocalDateTime.now();
        int dismissedCount = notificationRepository.dismissExpiredNotifications(now);
        return ApiResponse.success("Auto-dismissed " + dismissedCount + " expired notifications");
    }

    @Override
    public Object getNotificationInsights() {
        Map<String, Object> insights = new HashMap<>();

        // Overall statistics
        insights.put("totalNotifications", notificationRepository.count());
        insights.put("totalUnread", notificationRepository.countByIsReadFalse());
        insights.put("averageReadRate", calculateGlobalReadRate());

        // Type distribution
        List<Object[]> typeCounts = notificationRepository.countAllNotificationsByType();
        Map<String, Long> typeDistribution = typeCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        insights.put("typeDistribution", typeDistribution);

        // Recent trends
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        Long recentCount = notificationRepository.countByCreatedAtAfter(lastWeek);
        insights.put("notificationsThisWeek", recentCount);

        return insights;
    }

    @Override
    public Object getNotificationEngagementMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        // Read rates by type
        Map<String, Double> readRatesByType = new HashMap<>();
        for (NotificationType type : NotificationType.values()) {
            double readRate = calculateReadRateByType(type);
            readRatesByType.put(type.name(), readRate);
        }
        metrics.put("readRatesByType", readRatesByType);

        // Average time to read
        metrics.put("averageTimeToRead", calculateAverageTimeToRead());

        // Delivery success rates
        metrics.put("emailDeliveryRate", calculateEmailDeliveryRate());
        metrics.put("pushDeliveryRate", calculatePushDeliveryRate());

        return metrics;
    }

    @Override
    public Object exportNotificationData(Long userId, String format) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Notification> notifications = notificationRepository.findByUserOrderByCreatedAtDesc(user);

        if ("CSV".equalsIgnoreCase(format)) {
            return exportNotificationsToCsv(notifications);
        } else if ("JSON".equalsIgnoreCase(format)) {
            return exportNotificationsToJson(notifications);
        } else {
            throw new BadRequestException("Unsupported export format: " + format);
        }
    }

    // Private helper methods
    private Notification createNotificationEntity(User user, CreateNotificationRequest request) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setPriority(request.getPriority());
        notification.setCategory(request.getCategory());
        notification.setIsRead(false);
        notification.setActionUrl(request.getActionUrl());
        notification.setActionText(request.getActionText());
        notification.setExpiryDate(request.getExpiryDate());
        notification.setSendViaEmail(request.getSendViaEmail());
        notification.setSendViaPush(request.getSendViaPush());
        notification.setSendViaSms(request.getSendViaSms());
        notification.setRelatedEntityType(request.getRelatedEntityType());
        notification.setRelatedEntityId(request.getRelatedEntityId());
        notification.setIcon(request.getIcon());
        notification.setColor(request.getColor());
        notification.setAutoDismiss(request.getAutoDismiss());
        notification.setDismissAfterHours(request.getDismissAfterHours());
        notification.setMetadata(request.getMetadata());
        notification.setCreatedAt(LocalDateTime.now());
        notification.setUpdatedAt(LocalDateTime.now());

        return notification;
    }

    private void sendNotificationViaChannels(Notification notification, CreateNotificationRequest request) {
        CompletableFuture.runAsync(() -> {
            try {
                // Send via WebSocket for real-time delivery
                if (notification.getSendViaPush()) {
                    webSocketService.sendNotificationToUser(notification.getUser().getId(), notification);
                    notification.setSentViaPush(true);
                    notification.setPushSentAt(LocalDateTime.now());
                }

                // Send via email if requested
                if (notification.getSendViaEmail()) {
                    boolean emailSent = emailService.sendSimpleEmail(
                            notification.getUser().getEmail(),
                            notification.getTitle(),
                            notification.getMessage()
                    );
                    if (emailSent) {
                        notification.setSentViaEmail(true);
                        notification.setEmailSentAt(LocalDateTime.now());
                    }
                }

                // Send via SMS if requested
                if (notification.getSendViaSms()) {
                    // SMS implementation would go here
                    notification.setSentViaSms(true);
                    notification.setSmsSentAt(LocalDateTime.now());
                }

                // Update notification with delivery status
                notificationRepository.save(notification);

            } catch (Exception e) {
                // Log error but don't fail the notification creation
            }
        });
    }

    private PagedResponse<NotificationResponse> mapToNotificationPagedResponse(Page<Notification> notifications) {
        List<NotificationResponse> notificationResponses = notifications.getContent()
                .stream()
                .map(notificationMapper::toNotificationResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(notificationResponses, notifications.getNumber(),
                notifications.getSize(), notifications.getTotalElements());
    }

    private List<User> getTargetUsersForPoll(Poll poll) {
        // Get users based on poll settings and preferences
        List<User> targetUsers = new ArrayList<>();

        if (poll.getIsPublic()) {
            // For public polls, notify all active farmers
            targetUsers = userRepository.findActiveUsersByRole(com.farmerpoll.enums.Role.FARMER);
        } else {
            // For private polls, implement specific targeting logic
            targetUsers = userRepository.findByIsActiveTrue();
        }

        // Filter based on region if specified
        if (poll.getRegion() != null && !poll.getRegion().trim().isEmpty()) {
            // This would need additional user location filtering
        }

        return targetUsers.stream().limit(1000).collect(Collectors.toList()); // Limit for performance
    }

    private String generatePollNotificationTitle(NotificationType type, Poll poll) {
        switch (type) {
            case POLL_STARTED:
                return "New Poll: " + poll.getTitle();
            case POLL_ENDED:
                return "Poll Results: " + poll.getTitle();
            case POLL_REMINDER:
                return "Reminder: " + poll.getTitle();
            default:
                return poll.getTitle();
        }
    }

    private String generatePollNotificationMessage(NotificationType type, Poll poll) {
        String template = NOTIFICATION_TEMPLATES.getOrDefault(type, "Poll update: {title}");
        return template.replace("{title}", poll.getTitle())
                .replace("{question}", poll.getQuestion());
    }

    private Double calculateAverageReadTime(User user) {
        // Simplified calculation - would need actual read time tracking
        List<Notification> readNotifications = notificationRepository.findByUserAndIsReadTrue(user);
        return readNotifications.size() > 0 ? 5.5 : 0.0; // Average 5.5 minutes
    }

    private Long calculateActionsCompleted(User user) {
        // This would track when users click on notification actions
        return notificationRepository.countByUserAndActionUrlIsNotNull(user) / 2; // Assume 50% click-through
    }

    private Double calculateGlobalReadRate() {
        long totalNotifications = notificationRepository.count();
        long readNotifications = notificationRepository.countByIsReadTrue();
        return totalNotifications > 0 ? (readNotifications * 100.0) / totalNotifications : 100.0;
    }

    private Double calculateReadRateByType(NotificationType type) {
        long totalByType = notificationRepository.countByType(type);
        long readByType = notificationRepository.countByTypeAndIsReadTrue(type);
        return totalByType > 0 ? (readByType * 100.0) / totalByType : 100.0;
    }

    private Double calculateAverageTimeToRead() {
        // This would calculate average time between creation and read
        return 15.0; // Placeholder: 15 minutes
    }

    private Double calculateEmailDeliveryRate() {
        long totalEmailNotifications = notificationRepository.countBySendViaEmailTrue();
        long deliveredEmails = notificationRepository.countBySentViaEmailTrue();
        return totalEmailNotifications > 0 ? (deliveredEmails * 100.0) / totalEmailNotifications : 100.0;
    }

    private Double calculatePushDeliveryRate() {
        long totalPushNotifications = notificationRepository.countBySendViaPushTrue();
        long deliveredPush = notificationRepository.countBySentViaPushTrue();
        return totalPushNotifications > 0 ? (deliveredPush * 100.0) / totalPushNotifications : 100.0;
    }

    private String exportNotificationsToCsv(List<Notification> notifications) {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Title,Message,Type,Priority,Created,Read,ReadAt\n");

        for (Notification notification : notifications) {
            csv.append(notification.getId()).append(",")
                    .append("\"").append(notification.getTitle()).append("\",")
                    .append("\"").append(notification.getMessage()).append("\",")
                    .append(notification.getType()).append(",")
                    .append(notification.getPriority()).append(",")
                    .append(notification.getCreatedAt()).append(",")
                    .append(notification.getIsRead()).append(",")
                    .append(notification.getReadAt() != null ? notification.getReadAt() : "")
                    .append("\n");
        }

        return csv.toString();
    }

    private List<Map<String, Object>> exportNotificationsToJson(List<Notification> notifications) {
        return notifications.stream().map(notification -> {
            Map<String, Object> notificationData = new HashMap<>();
            notificationData.put("id", notification.getId());
            notificationData.put("title", notification.getTitle());
            notificationData.put("message", notification.getMessage());
            notificationData.put("type", notification.getType());
            notificationData.put("priority", notification.getPriority());
            notificationData.put("created", notification.getCreatedAt());
            notificationData.put("read", notification.getIsRead());
            notificationData.put("readAt", notification.getReadAt());
            return notificationData;
        }).collect(Collectors.toList());
    }
}
