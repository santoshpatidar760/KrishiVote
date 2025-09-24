package com.farmerpoll.service.impl;

import com.farmerpoll.entity.Notification;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.entity.User;
import com.farmerpoll.service.interfaces.WebSocketService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.config.WebSocketConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.messaging.simp.user.SimpUser;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class WebSocketServiceImpl implements WebSocketService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private SimpUserRegistry userRegistry;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private ObjectMapper objectMapper;

    // Active user sessions tracking
    private final Map<String, UserSession> activeSessions = new ConcurrentHashMap<>();

    // Channel subscriptions tracking
    private final Map<String, Set<String>> channelSubscriptions = new ConcurrentHashMap<>();

    // Message queue for offline users
    private final Map<String, List<WebSocketMessage>> offlineMessageQueue = new ConcurrentHashMap<>();

    // Constants
    private static final String USER_DESTINATION_PREFIX = "/queue/user/";
    private static final String TOPIC_DESTINATION_PREFIX = "/topic/";
    private static final String NOTIFICATION_TOPIC = "/topic/notifications";
    private static final String POLL_UPDATES_TOPIC = "/topic/polls/updates";
    private static final String LIVE_RESULTS_TOPIC = "/topic/polls/{pollId}/results";
    private static final String SYSTEM_ANNOUNCEMENTS_TOPIC = "/topic/system/announcements";

    private static final int MAX_OFFLINE_MESSAGES = 50;
    private static final int MESSAGE_RETENTION_HOURS = 24;

    @Override
    public void sendMessageToUser(String userId, Object message) {
        if (!StringUtils.hasText(userId) || message == null) {
            return;
        }

        try {
            WebSocketMessage wsMessage = createWebSocketMessage("DIRECT_MESSAGE", message);
            String destination = USER_DESTINATION_PREFIX + userId;

            // Check if user is online
            if (isUserOnline(userId)) {
                messagingTemplate.convertAndSendToUser(userId, "/queue/messages", wsMessage);
                updateUserActivity(userId);
            } else {
                // Queue message for offline user
                queueOfflineMessage(userId, wsMessage);
            }

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendNotificationToUser(Long userId, Notification notification) {
        if (userId == null || notification == null) {
            return;
        }

        try {
            Map<String, Object> notificationData = new HashMap<>();
            notificationData.put("id", notification.getId());
            notificationData.put("title", notification.getTitle());
            notificationData.put("message", notification.getMessage());
            notificationData.put("type", notification.getType());
            notificationData.put("priority", notification.getPriority());
            notificationData.put("actionUrl", notification.getActionUrl());
            notificationData.put("actionText", notification.getActionText());
            notificationData.put("icon", notification.getIcon());
            notificationData.put("color", notification.getColor());
            notificationData.put("timestamp", notification.getCreatedAt());
            notificationData.put("isRead", notification.getIsRead());

            WebSocketMessage wsMessage = createWebSocketMessage("NOTIFICATION", notificationData);
            String userIdStr = userId.toString();

            if (isUserOnline(userIdStr)) {
                messagingTemplate.convertAndSendToUser(userIdStr, "/queue/notifications", wsMessage);
                updateUserActivity(userIdStr);

                // Also send to general notification topic if user is subscribed
                if (isUserSubscribedToChannel(userIdStr, NOTIFICATION_TOPIC)) {
                    messagingTemplate.convertAndSend(NOTIFICATION_TOPIC + "/" + userId, wsMessage);
                }
            } else {
                queueOfflineMessage(userIdStr, wsMessage);
            }

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void broadcastToAllUsers(Object message) {
        try {
            WebSocketMessage wsMessage = createWebSocketMessage("BROADCAST", message);
            messagingTemplate.convertAndSend("/topic/broadcast", wsMessage);

            // Track broadcast metrics
            updateBroadcastMetrics();

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void broadcastToChannel(String channel, Object message) {
        if (!StringUtils.hasText(channel) || message == null) {
            return;
        }

        try {
            WebSocketMessage wsMessage = createWebSocketMessage("CHANNEL_MESSAGE", message);
            String destination = TOPIC_DESTINATION_PREFIX + channel;
            messagingTemplate.convertAndSend(destination, wsMessage);

            // Update channel activity
            updateChannelActivity(channel);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendPollUpdate(Long pollId, Poll poll) {
        if (pollId == null || poll == null) {
            return;
        }

        try {
            Map<String, Object> pollData = new HashMap<>();
            pollData.put("pollId", pollId);
            pollData.put("title", poll.getTitle());
            pollData.put("status", poll.getStatus());
            pollData.put("totalVotes", poll.getTotalVotes());
            pollData.put("startDate", poll.getStartDate());
            pollData.put("endDate", poll.getEndDate());
            pollData.put("isPublic", poll.getIsPublic());
            pollData.put("region", poll.getRegion());
            pollData.put("category", poll.getCategory());
            pollData.put("updatedAt", poll.getUpdatedAt());

            WebSocketMessage wsMessage = createWebSocketMessage("POLL_UPDATE", pollData);

            // Send to general poll updates channel
            messagingTemplate.convertAndSend(POLL_UPDATES_TOPIC, wsMessage);

            // Send to specific poll channel
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/updates", wsMessage);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendLivePollResults(Long pollId, Object results) {
        if (pollId == null || results == null) {
            return;
        }

        try {
            WebSocketMessage wsMessage = createWebSocketMessage("LIVE_RESULTS", results);
            String destination = "/topic/polls/" + pollId + "/results";
            messagingTemplate.convertAndSend(destination, wsMessage);

            // Update poll activity metrics
            updatePollActivityMetrics(pollId);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendVoteUpdate(Long pollId, Vote vote) {
        if (pollId == null || vote == null) {
            return;
        }

        try {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("pollId", pollId);
            voteData.put("voteId", vote.getId());
            voteData.put("optionId", vote.getPollOption().getId());
            voteData.put("optionText", vote.getPollOption().getOptionText());
            voteData.put("weight", vote.getWeight());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("isAnonymous", vote.getIsAnonymous());

            // Don't include farmer info if anonymous
            if (!vote.getIsAnonymous()) {
                voteData.put("farmerName", vote.getFarmer().getUser().getFullName());
                voteData.put("farmerLocation", vote.getFarmer().getLocation());
            }

            WebSocketMessage wsMessage = createWebSocketMessage("VOTE_UPDATE", voteData);

            // Send to poll-specific vote updates channel
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/votes", wsMessage);

            // Send confirmation to the voter
            String voterId = vote.getFarmer().getUser().getId().toString();
            Map<String, Object> confirmationData = new HashMap<>();
            confirmationData.put("message", "Your vote has been recorded successfully");
            confirmationData.put("pollTitle", vote.getPoll().getTitle());
            confirmationData.put("selectedOption", vote.getPollOption().getOptionText());

            WebSocketMessage confirmationMessage = createWebSocketMessage("VOTE_CONFIRMATION", confirmationData);
            messagingTemplate.convertAndSendToUser(voterId, "/queue/vote-confirmations", confirmationMessage);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendSystemAnnouncement(String announcement, String priority) {
        if (!StringUtils.hasText(announcement)) {
            return;
        }

        try {
            Map<String, Object> announcementData = new HashMap<>();
            announcementData.put("message", announcement);
            announcementData.put("priority", priority != null ? priority : "NORMAL");
            announcementData.put("timestamp", LocalDateTime.now());
            announcementData.put("type", "SYSTEM_ANNOUNCEMENT");

            WebSocketMessage wsMessage = createWebSocketMessage("SYSTEM_ANNOUNCEMENT", announcementData);
            messagingTemplate.convertAndSend(SYSTEM_ANNOUNCEMENTS_TOPIC, wsMessage);

            // Also send to all online users directly for high priority announcements
            if ("HIGH".equalsIgnoreCase(priority) || "CRITICAL".equalsIgnoreCase(priority)) {
                broadcastToAllUsers(announcementData);
            }

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendTypingIndicator(String userId, String channel, boolean isTyping) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(channel)) {
            return;
        }

        try {
            Map<String, Object> typingData = new HashMap<>();
            typingData.put("userId", userId);
            typingData.put("isTyping", isTyping);
            typingData.put("timestamp", LocalDateTime.now());

            WebSocketMessage wsMessage = createWebSocketMessage("TYPING_INDICATOR", typingData);
            messagingTemplate.convertAndSend("/topic/channels/" + channel + "/typing", wsMessage);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void sendPresenceUpdate(String userId, String status) {
        if (!StringUtils.hasText(userId)) {
            return;
        }

        try {
            Map<String, Object> presenceData = new HashMap<>();
            presenceData.put("userId", userId);
            presenceData.put("status", status != null ? status : "ONLINE");
            presenceData.put("timestamp", LocalDateTime.now());

            WebSocketMessage wsMessage = createWebSocketMessage("PRESENCE_UPDATE", presenceData);
            messagingTemplate.convertAndSend("/topic/presence", wsMessage);

            // Update user session
            updateUserPresence(userId, status);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void handleUserConnection(String userId, String sessionId) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(sessionId)) {
            return;
        }

        try {
            // Create or update user session
            UserSession session = new UserSession();
            session.setUserId(userId);
            session.setSessionId(sessionId);
            session.setConnectedAt(LocalDateTime.now());
            session.setLastActivity(LocalDateTime.now());
            session.setStatus("ONLINE");

            activeSessions.put(sessionId, session);

            // Send presence update
            sendPresenceUpdate(userId, "ONLINE");

            // Send queued offline messages
            sendQueuedMessages(userId);

            // Update connection metrics
            updateConnectionMetrics(userId, "CONNECTED");

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void handleUserDisconnection(String userId, String sessionId) {
        if (!StringUtils.hasText(sessionId)) {
            return;
        }

        try {
            // Remove session
            UserSession session = activeSessions.remove(sessionId);

            if (session != null && StringUtils.hasText(userId)) {
                // Send presence update
                sendPresenceUpdate(userId, "OFFLINE");

                // Clean up subscriptions
                cleanupUserSubscriptions(sessionId);

                // Update connection metrics
                updateConnectionMetrics(userId, "DISCONNECTED");
            }

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void subscribeUserToChannel(String userId, String channel) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(channel)) {
            return;
        }

        try {
            channelSubscriptions.computeIfAbsent(channel, k -> ConcurrentHashMap.newKeySet()).add(userId);

            // Send subscription confirmation
            Map<String, Object> confirmationData = new HashMap<>();
            confirmationData.put("channel", channel);
            confirmationData.put("subscribed", true);
            confirmationData.put("timestamp", LocalDateTime.now());

            WebSocketMessage confirmationMessage = createWebSocketMessage("SUBSCRIPTION_CONFIRMED", confirmationData);
            messagingTemplate.convertAndSendToUser(userId, "/queue/subscriptions", confirmationMessage);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public void unsubscribeUserFromChannel(String userId, String channel) {
        if (!StringUtils.hasText(userId) || !StringUtils.hasText(channel)) {
            return;
        }

        try {
            Set<String> subscribers = channelSubscriptions.get(channel);
            if (subscribers != null) {
                subscribers.remove(userId);
                if (subscribers.isEmpty()) {
                    channelSubscriptions.remove(channel);
                }
            }

            // Send unsubscription confirmation
            Map<String, Object> confirmationData = new HashMap<>();
            confirmationData.put("channel", channel);
            confirmationData.put("subscribed", false);
            confirmationData.put("timestamp", LocalDateTime.now());

            WebSocketMessage confirmationMessage = createWebSocketMessage("SUBSCRIPTION_CANCELLED", confirmationData);
            messagingTemplate.convertAndSendToUser(userId, "/queue/subscriptions", confirmationMessage);

        } catch (Exception e) {
            // Log error but don't fail
        }
    }

    @Override
    public Set<String> getOnlineUsers() {
        return activeSessions.values().stream()
                .map(UserSession::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isUserOnline(String userId) {
        if (!StringUtils.hasText(userId)) {
            return false;
        }

        return activeSessions.values().stream()
                .anyMatch(session -> userId.equals(session.getUserId()));
    }

    @Override
    public int getOnlineUserCount() {
        return getOnlineUsers().size();
    }

    @Override
    public Set<String> getChannelSubscribers(String channel) {
        return channelSubscriptions.getOrDefault(channel, Collections.emptySet());
    }

    @Override
    public Object getConnectionMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        // Current connections
        metrics.put("totalActiveSessions", activeSessions.size());
        metrics.put("uniqueOnlineUsers", getOnlineUserCount());

        // Session info
        Map<String, Object> sessionInfo = new HashMap<>();
        LocalDateTime now = LocalDateTime.now();

        long recentConnections = activeSessions.values().stream()
                .filter(session -> session.getConnectedAt().isAfter(now.minusHours(1)))
                .count();
        sessionInfo.put("connectionsLastHour", recentConnections);

        long activeInLastMinute = activeSessions.values().stream()
                .filter(session -> session.getLastActivity().isAfter(now.minusMinutes(1)))
                .count();
        sessionInfo.put("activeInLastMinute", activeInLastMinute);

        metrics.put("sessionInfo", sessionInfo);

        // Channel subscriptions
        Map<String, Object> channelInfo = new HashMap<>();
        channelInfo.put("totalChannels", channelSubscriptions.size());
        channelInfo.put("totalSubscriptions", channelSubscriptions.values().stream()
                .mapToInt(Set::size).sum());

        // Top channels by subscriber count
        List<Map<String, Object>> topChannels = channelSubscriptions.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue().size(), e1.getValue().size()))
                .limit(5)
                .map(entry -> {
                    Map<String, Object> channelData = new HashMap<>();
                    channelData.put("channel", entry.getKey());
                    channelData.put("subscribers", entry.getValue().size());
                    return channelData;
                })
                .collect(Collectors.toList());
        channelInfo.put("topChannels", topChannels);

        metrics.put("channelInfo", channelInfo);

        // Message queue info
        Map<String, Object> queueInfo = new HashMap<>();
        queueInfo.put("usersWithQueuedMessages", offlineMessageQueue.size());
        queueInfo.put("totalQueuedMessages", offlineMessageQueue.values().stream()
                .mapToInt(List::size).sum());
        metrics.put("queueInfo", queueInfo);

        metrics.put("lastUpdated", LocalDateTime.now());

        return metrics;
    }

    @Override
    @Async("websocketExecutor")
    public CompletableFuture<Void> sendBulkNotifications(List<String> userIds, Object message) {
        return CompletableFuture.runAsync(() -> {
            try {
                WebSocketMessage wsMessage = createWebSocketMessage("BULK_NOTIFICATION", message);

                for (String userId : userIds) {
                    if (isUserOnline(userId)) {
                        messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", wsMessage);
                        updateUserActivity(userId);
                    } else {
                        queueOfflineMessage(userId, wsMessage);
                    }

                    // Small delay to avoid overwhelming the server
                    Thread.sleep(10);
                }

            } catch (Exception e) {
                // Log error but don't fail
            }
        });
    }

    @Override
    public void cleanupExpiredSessions() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(MESSAGE_RETENTION_HOURS);

        // Clean up expired sessions
        activeSessions.entrySet().removeIf(entry -> {
            UserSession session = entry.getValue();
            return session.getLastActivity().isBefore(cutoffTime);
        });

        // Clean up expired offline messages
        offlineMessageQueue.entrySet().removeIf(entry -> {
            List<WebSocketMessage> messages = entry.getValue();
            messages.removeIf(msg -> msg.getTimestamp().isBefore(cutoffTime));
            return messages.isEmpty();
        });

        // Clean up empty channel subscriptions
        channelSubscriptions.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    @Override
    public Object getMessageQueue(String userId) {
        List<WebSocketMessage> messages = offlineMessageQueue.getOrDefault(userId, Collections.emptyList());

        Map<String, Object> queueInfo = new HashMap<>();
        queueInfo.put("userId", userId);
        queueInfo.put("queuedMessages", messages.size());
        queueInfo.put("messages", messages);

        return queueInfo;
    }

    @Override
    public void clearUserMessageQueue(String userId) {
        offlineMessageQueue.remove(userId);
    }

    // Private helper methods
    private WebSocketMessage createWebSocketMessage(String type, Object data) {
        WebSocketMessage message = new WebSocketMessage();
        message.setId(UUID.randomUUID().toString());
        message.setType(type);
        message.setData(data);
        message.setTimestamp(LocalDateTime.now());
        return message;
    }

    private void updateUserActivity(String userId) {
        activeSessions.values().stream()
                .filter(session -> userId.equals(session.getUserId()))
                .findFirst()
                .ifPresent(session -> session.setLastActivity(LocalDateTime.now()));
    }

    private void updateUserPresence(String userId, String status) {
        activeSessions.values().stream()
                .filter(session -> userId.equals(session.getUserId()))
                .findFirst()
                .ifPresent(session -> session.setStatus(status));
    }

    private boolean isUserSubscribedToChannel(String userId, String channel) {
        Set<String> subscribers = channelSubscriptions.get(channel);
        return subscribers != null && subscribers.contains(userId);
    }

    private void queueOfflineMessage(String userId, WebSocketMessage message) {
        List<WebSocketMessage> userQueue = offlineMessageQueue.computeIfAbsent(userId, k -> new ArrayList<>());

        // Add message to queue
        userQueue.add(message);

        // Limit queue size
        if (userQueue.size() > MAX_OFFLINE_MESSAGES) {
            userQueue.remove(0); // Remove oldest message
        }
    }

    private void sendQueuedMessages(String userId) {
        List<WebSocketMessage> queuedMessages = offlineMessageQueue.remove(userId);
        if (queuedMessages != null && !queuedMessages.isEmpty()) {
            for (WebSocketMessage message : queuedMessages) {
                try {
                    messagingTemplate.convertAndSendToUser(userId, "/queue/offline-messages", message);
                    Thread.sleep(50); // Small delay between messages
                } catch (Exception e) {
                    // Log error but continue with next message
                }
            }
        }
    }

    private void cleanupUserSubscriptions(String sessionId) {
        UserSession session = activeSessions.get(sessionId);
        if (session != null && session.getUserId() != null) {
            String userId = session.getUserId();

            // Remove user from all channel subscriptions
            channelSubscriptions.values().forEach(subscribers -> subscribers.remove(userId));

            // Remove empty channels
            channelSubscriptions.entrySet().removeIf(entry -> entry.getValue().isEmpty());
        }
    }

    private void updateBroadcastMetrics() {
        // Update cached metrics
        String cacheKey = "websocket_broadcast_count";
        Integer currentCount = cacheService.get(cacheKey, Integer.class);
        if (currentCount == null) {
            currentCount = 0;
        }
        cacheService.put(cacheKey, currentCount + 1, 3600); // Cache for 1 hour
    }

    private void updateChannelActivity(String channel) {
        String cacheKey = "websocket_channel_activity_" + channel;
        LocalDateTime now = LocalDateTime.now();
        cacheService.put(cacheKey, now, 3600); // Cache for 1 hour
    }

    private void updatePollActivityMetrics(Long pollId) {
        String cacheKey = "websocket_poll_activity_" + pollId;
        Integer currentCount = cacheService.get(cacheKey, Integer.class);
        if (currentCount == null) {
            currentCount = 0;
        }
        cacheService.put(cacheKey, currentCount + 1, 3600); // Cache for 1 hour
    }

    private void updateConnectionMetrics(String userId, String event) {
        String cacheKey = "websocket_connections_" + event.toLowerCase();
        Integer currentCount = cacheService.get(cacheKey, Integer.class);
        if (currentCount == null) {
            currentCount = 0;
        }
        cacheService.put(cacheKey, currentCount + 1, 3600); // Cache for 1 hour
    }

    // Inner classes
    private static class WebSocketMessage {
        private String id;
        private String type;
        private Object data;
        private LocalDateTime timestamp;

        // Constructors
        public WebSocketMessage() {}

        // Getters and Setters
        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }
    }

    private static class UserSession {
        private String userId;
        private String sessionId;
        private LocalDateTime connectedAt;
        private LocalDateTime lastActivity;
        private String status;

        // Constructors
        public UserSession() {}

        // Getters and Setters
        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getSessionId() {
            return sessionId;
        }

        public void setSessionId(String sessionId) {
            this.sessionId = sessionId;
        }

        public LocalDateTime getConnectedAt() {
            return connectedAt;
        }

        public void setConnectedAt(LocalDateTime connectedAt) {
            this.connectedAt = connectedAt;
        }

        public LocalDateTime getLastActivity() {
            return lastActivity;
        }

        public void setLastActivity(LocalDateTime lastActivity) {
            this.lastActivity = lastActivity;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
