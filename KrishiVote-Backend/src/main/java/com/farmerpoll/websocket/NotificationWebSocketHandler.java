package com.farmerpoll.websocket;

import com.farmerpoll.entity.Notification;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.NotificationType;
import com.farmerpoll.enums.NotificationPriority;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class NotificationWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private WebSocketEventListener webSocketEventListener;

    /**
     * Send notification to specific user
     */
    public void sendNotificationToUser(Long userId, String title, String message,
                                       NotificationType type, NotificationPriority priority) {
        try {
            // Create notification payload
            Map<String, Object> notification = createNotificationPayload(
                    userId, title, message, type, priority, null);

            // Send to user's notification queue
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/notifications",
                    notification
            );

            logger.debug("Sent notification to user {}: {}", userId, title);

            // Update user's unread count
            updateUserUnreadCount(userId);

        } catch (Exception e) {
            logger.error("Error sending notification to user {}: {}", userId, e.getMessage(), e);
        }
    }

    /**
     * Send notification to specific user with additional data
     */
    public void sendNotificationToUser(Long userId, String title, String message,
                                       NotificationType type, NotificationPriority priority,
                                       Map<String, Object> additionalData) {
        try {
            // Create notification payload
            Map<String, Object> notification = createNotificationPayload(
                    userId, title, message, type, priority, additionalData);

            // Send to user's notification queue
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/notifications",
                    notification
            );

            logger.debug("Sent notification with data to user {}: {}", userId, title);

            // Update user's unread count
            updateUserUnreadCount(userId);

        } catch (Exception e) {
            logger.error("Error sending notification with data to user {}: {}", userId, e.getMessage(), e);
        }
    }

    /**
     * Send notification to multiple users
     */
    @Async("notificationTaskExecutor")
    public CompletableFuture<Void> sendNotificationToUsers(List<Long> userIds, String title,
                                                           String message, NotificationType type,
                                                           NotificationPriority priority) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (Long userId : userIds) {
                    sendNotificationToUser(userId, title, message, type, priority);
                }
                logger.info("Sent notifications to {} users: {}", userIds.size(), title);
            } catch (Exception e) {
                logger.error("Error sending notifications to multiple users: {}", e.getMessage(), e);
            }
        });
    }

    /**
     * Broadcast system notification to all connected users
     */
    public void broadcastSystemNotification(String title, String message, NotificationPriority priority) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("id", System.currentTimeMillis());
            notification.put("title", title);
            notification.put("message", message);
            notification.put("type", NotificationType.SYSTEM.name());
            notification.put("priority", priority.name());
            notification.put("timestamp", LocalDateTime.now());
            notification.put("broadcast", true);

            // Send to system notification topic
            messagingTemplate.convertAndSend("/topic/system-notifications", notification);

            logger.info("Broadcasted system notification: {}", title);

        } catch (Exception e) {
            logger.error("Error broadcasting system notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send poll notification to farmers
     */
    public void sendPollNotificationToFarmers(Long pollId, String pollTitle, String message) {
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("id", System.currentTimeMillis());
            notification.put("title", "New Poll Available");
            notification.put("message", message);
            notification.put("type", NotificationType.POLL_CREATED.name());
            notification.put("priority", NotificationPriority.NORMAL.name());
            notification.put("timestamp", LocalDateTime.now());
            notification.put("pollId", pollId);
            notification.put("pollTitle", pollTitle);

            // Send to farmers topic
            messagingTemplate.convertAndSend("/topic/farmers/polls", notification);

            logger.info("Sent poll notification to farmers for poll {}: {}", pollId, pollTitle);

        } catch (Exception e) {
            logger.error("Error sending poll notification to farmers: {}", e.getMessage(), e);
        }
    }

    /**
     * Send vote confirmation to user
     */
    public void sendVoteConfirmation(Long userId, Long pollId, String pollTitle, String selectedOption) {
        try {
            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("pollId", pollId);
            additionalData.put("pollTitle", pollTitle);
            additionalData.put("selectedOption", selectedOption);

            sendNotificationToUser(
                    userId,
                    "Vote Recorded",
                    "Your vote has been successfully recorded for: " + pollTitle,
                    NotificationType.VOTE_CONFIRMATION,
                    NotificationPriority.NORMAL,
                    additionalData
            );

            logger.debug("Sent vote confirmation to user {} for poll {}", userId, pollId);

        } catch (Exception e) {
            logger.error("Error sending vote confirmation: {}", e.getMessage(), e);
        }
    }

    /**
     * Send account verification notification
     */
    public void sendAccountVerificationNotification(Long userId, boolean verified) {
        try {
            String title = verified ? "Account Verified" : "Account Verification Required";
            String message = verified ?
                    "Your account has been successfully verified!" :
                    "Please verify your account to access all features.";

            sendNotificationToUser(
                    userId,
                    title,
                    message,
                    NotificationType.ACCOUNT_STATUS,
                    NotificationPriority.HIGH
            );

            logger.debug("Sent account verification notification to user {}: {}", userId, verified);

        } catch (Exception e) {
            logger.error("Error sending account verification notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send farmer verification notification
     */
    public void sendFarmerVerificationNotification(Long userId, boolean verified, String reason) {
        try {
            String title = verified ? "Farmer Profile Verified" : "Farmer Profile Verification Failed";
            String message = verified ?
                    "Your farmer profile has been verified. You can now participate in polls!" :
                    "Your farmer profile verification was unsuccessful. Reason: " + reason;

            Map<String, Object> additionalData = new HashMap<>();
            additionalData.put("verified", verified);
            if (reason != null) {
                additionalData.put("reason", reason);
            }

            sendNotificationToUser(
                    userId,
                    title,
                    message,
                    NotificationType.FARMER_VERIFIED,
                    NotificationPriority.HIGH,
                    additionalData
            );

            logger.debug("Sent farmer verification notification to user {}: {}", userId, verified);

        } catch (Exception e) {
            logger.error("Error sending farmer verification notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send real-time typing indicator
     */
    public void sendTypingIndicator(String channelId, Long userId, String username, boolean isTyping) {
        try {
            Map<String, Object> typingIndicator = new HashMap<>();
            typingIndicator.put("userId", userId);
            typingIndicator.put("username", username);
            typingIndicator.put("isTyping", isTyping);
            typingIndicator.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/channels/" + channelId + "/typing", typingIndicator);

            logger.debug("Sent typing indicator for user {} in channel {}: {}", userId, channelId, isTyping);

        } catch (Exception e) {
            logger.error("Error sending typing indicator: {}", e.getMessage(), e);
        }
    }

    /**
     * Send user presence update
     */
    public void sendPresenceUpdate(Long userId, String username, String status) {
        try {
            Map<String, Object> presence = new HashMap<>();
            presence.put("userId", userId);
            presence.put("username", username);
            presence.put("status", status);
            presence.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/presence", presence);

            logger.debug("Sent presence update for user {}: {}", userId, status);

        } catch (Exception e) {
            logger.error("Error sending presence update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send notification read receipt
     */
    public void sendNotificationReadReceipt(Long userId, Long notificationId) {
        try {
            Map<String, Object> readReceipt = new HashMap<>();
            readReceipt.put("notificationId", notificationId);
            readReceipt.put("userId", userId);
            readReceipt.put("readAt", LocalDateTime.now());

            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/read-receipts",
                    readReceipt
            );

            logger.debug("Sent read receipt for notification {} to user {}", notificationId, userId);

        } catch (Exception e) {
            logger.error("Error sending read receipt: {}", e.getMessage(), e);
        }
    }

    /**
     * Create notification payload
     */
    private Map<String, Object> createNotificationPayload(Long userId, String title, String message,
                                                          NotificationType type, NotificationPriority priority,
                                                          Map<String, Object> additionalData) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("id", System.currentTimeMillis());
        notification.put("userId", userId);
        notification.put("title", title);
        notification.put("message", message);
        notification.put("type", type.name());
        notification.put("priority", priority.name());
        notification.put("timestamp", LocalDateTime.now());
        notification.put("isRead", false);

        if (additionalData != null) {
            notification.put("data", additionalData);
        }

        return notification;
    }

    /**
     * Update user's unread notification count
     */
    private void updateUserUnreadCount(Long userId) {
        try {
            Long unreadCount = notificationService.getUnreadNotificationsCount(userId);

            Map<String, Object> countUpdate = new HashMap<>();
            countUpdate.put("userId", userId);
            countUpdate.put("unreadCount", unreadCount);
            countUpdate.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    "/queue/unread-count",
                    countUpdate
            );

        } catch (Exception e) {
            logger.error("Error updating unread count for user {}: {}", userId, e.getMessage(), e);
        }
    }

    /**
     * Get active users count for notifications
     */
    public int getActiveNotificationSubscribers() {
        return webSocketEventListener.getActiveConnectionsCount();
    }

    /**
     * Check if user is currently online
     */
    public boolean isUserOnline(Long userId) {
        return webSocketEventListener.getActiveSessions().values().stream()
                .anyMatch(session -> userId.toString().equals(session.getUserId()) && session.isConnected());
    }

    /**
     * Send bulk notifications efficiently
     */
    @Async("notificationTaskExecutor")
    public CompletableFuture<Void> sendBulkNotifications(Map<Long, Map<String, Object>> userNotifications) {
        return CompletableFuture.runAsync(() -> {
            try {
                for (Map.Entry<Long, Map<String, Object>> entry : userNotifications.entrySet()) {
                    Long userId = entry.getKey();
                    Map<String, Object> notificationData = entry.getValue();

                    messagingTemplate.convertAndSendToUser(
                            userId.toString(),
                            "/queue/notifications",
                            notificationData
                    );

                    updateUserUnreadCount(userId);
                }

                logger.info("Sent bulk notifications to {} users", userNotifications.size());

            } catch (Exception e) {
                logger.error("Error sending bulk notifications: {}", e.getMessage(), e);
            }
        });
    }
}
