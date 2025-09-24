package com.farmerpoll.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    // Store active sessions
    private final Map<String, SessionInfo> activeSessions = new ConcurrentHashMap<>();
    private final AtomicInteger activeConnections = new AtomicInteger(0);

    /**
     * Handle WebSocket connection event
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        logger.info("WebSocket connection attempt - Session ID: {}", sessionId);

        // Extract user information from headers
        String userId = headerAccessor.getFirstNativeHeader("userId");
        String username = headerAccessor.getFirstNativeHeader("username");
        String userAgent = headerAccessor.getFirstNativeHeader("User-Agent");

        // Store session info
        SessionInfo sessionInfo = new SessionInfo();
        sessionInfo.setSessionId(sessionId);
        sessionInfo.setUserId(userId);
        sessionInfo.setUsername(username);
        sessionInfo.setUserAgent(userAgent);
        sessionInfo.setConnectedAt(LocalDateTime.now());
        sessionInfo.setLastActivity(LocalDateTime.now());

        activeSessions.put(sessionId, sessionInfo);

        logger.debug("WebSocket connection established - User: {}, Session: {}", username, sessionId);
    }

    /**
     * Handle WebSocket connected event (after successful connection)
     */
    @EventListener
    public void handleWebSocketConnectedListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        SessionInfo sessionInfo = activeSessions.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.setConnected(true);
            activeConnections.incrementAndGet();

            logger.info("WebSocket connected - User: {}, Session: {}, Total connections: {}",
                    sessionInfo.getUsername(), sessionId, activeConnections.get());

            // Broadcast connection status
            broadcastConnectionUpdate("USER_CONNECTED", sessionInfo);

            // Send welcome message to user
            sendWelcomeMessage(sessionInfo);
        }
    }

    /**
     * Handle WebSocket subscription event
     */
    @EventListener
    public void handleWebSocketSubscribeListener(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String destination = headerAccessor.getDestination();

        SessionInfo sessionInfo = activeSessions.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.addSubscription(destination);
            sessionInfo.setLastActivity(LocalDateTime.now());

            logger.debug("WebSocket subscription - User: {}, Destination: {}",
                    sessionInfo.getUsername(), destination);

            // Handle specific subscription types
            handleSubscription(sessionInfo, destination);
        }
    }

    /**
     * Handle WebSocket unsubscription event
     */
    @EventListener
    public void handleWebSocketUnsubscribeListener(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String subscriptionId = headerAccessor.getSubscriptionId();

        SessionInfo sessionInfo = activeSessions.get(sessionId);
        if (sessionInfo != null) {
            sessionInfo.removeSubscription(subscriptionId);
            sessionInfo.setLastActivity(LocalDateTime.now());

            logger.debug("WebSocket unsubscription - User: {}, Subscription ID: {}",
                    sessionInfo.getUsername(), subscriptionId);
        }
    }

    /**
     * Handle WebSocket disconnection event
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();

        SessionInfo sessionInfo = activeSessions.remove(sessionId);
        if (sessionInfo != null) {
            if (sessionInfo.isConnected()) {
                activeConnections.decrementAndGet();
            }

            sessionInfo.setDisconnectedAt(LocalDateTime.now());

            logger.info("WebSocket disconnected - User: {}, Session: {}, Total connections: {}",
                    sessionInfo.getUsername(), sessionId, activeConnections.get());

            // Broadcast disconnection status
            broadcastConnectionUpdate("USER_DISCONNECTED", sessionInfo);

            // Clean up user-specific subscriptions
            cleanupUserSubscriptions(sessionInfo);
        }
    }

    /**
     * Send welcome message to newly connected user
     */
    private void sendWelcomeMessage(SessionInfo sessionInfo) {
        try {
            Map<String, Object> welcomeMessage = new java.util.HashMap<>();
            welcomeMessage.put("type", "WELCOME");
            welcomeMessage.put("message", "Connected to Farmer Poll WebSocket");
            welcomeMessage.put("userId", sessionInfo.getUserId());
            welcomeMessage.put("sessionId", sessionInfo.getSessionId());
            welcomeMessage.put("timestamp", LocalDateTime.now());
            welcomeMessage.put("activeConnections", activeConnections.get());

            messagingTemplate.convertAndSendToUser(
                    sessionInfo.getSessionId(),
                    "/queue/welcome",
                    welcomeMessage
            );

        } catch (Exception e) {
            logger.error("Error sending welcome message to user: {}", sessionInfo.getUsername(), e);
        }
    }

    /**
     * Handle specific subscription types
     */
    private void handleSubscription(SessionInfo sessionInfo, String destination) {
        try {
            if (destination.startsWith("/topic/polls/")) {
                // Handle poll subscription
                String pollId = extractPollIdFromDestination(destination);
                logger.info("User {} subscribed to poll {}", sessionInfo.getUsername(), pollId);

                // Send current poll status
                sendPollStatus(sessionInfo.getSessionId(), pollId);

            } else if (destination.equals("/user/queue/notifications")) {
                // Handle notification subscription
                logger.info("User {} subscribed to notifications", sessionInfo.getUsername());

                // Send pending notifications
                sendPendingNotifications(sessionInfo);

            } else if (destination.startsWith("/topic/analytics")) {
                // Handle analytics subscription
                logger.info("User {} subscribed to analytics", sessionInfo.getUsername());

                // Send current analytics data
                sendAnalyticsData(sessionInfo.getSessionId());
            }

        } catch (Exception e) {
            logger.error("Error handling subscription for user: {}", sessionInfo.getUsername(), e);
        }
    }

    /**
     * Broadcast connection update to all users
     */
    private void broadcastConnectionUpdate(String eventType, SessionInfo sessionInfo) {
        try {
            Map<String, Object> connectionUpdate = new java.util.HashMap<>();
            connectionUpdate.put("type", eventType);
            connectionUpdate.put("userId", sessionInfo.getUserId());
            connectionUpdate.put("username", sessionInfo.getUsername());
            connectionUpdate.put("timestamp", LocalDateTime.now());
            connectionUpdate.put("activeConnections", activeConnections.get());

            messagingTemplate.convertAndSend("/topic/connections", connectionUpdate);

        } catch (Exception e) {
            logger.error("Error broadcasting connection update", e);
        }
    }

    /**
     * Clean up user-specific subscriptions
     */
    private void cleanupUserSubscriptions(SessionInfo sessionInfo) {
        try {
            // Remove user from poll subscriptions
            for (String subscription : sessionInfo.getSubscriptions()) {
                if (subscription.startsWith("/topic/polls/")) {
                    String pollId = extractPollIdFromDestination(subscription);
                    // Notify other subscribers that user left
                    notifyPollUserLeft(pollId, sessionInfo);
                }
            }

        } catch (Exception e) {
            logger.error("Error cleaning up subscriptions for user: {}", sessionInfo.getUsername(), e);
        }
    }

    /**
     * Send current poll status to user
     */
    private void sendPollStatus(String sessionId, String pollId) {
        try {
            Map<String, Object> pollStatus = new java.util.HashMap<>();
            pollStatus.put("type", "POLL_STATUS");
            pollStatus.put("pollId", pollId);
            pollStatus.put("timestamp", LocalDateTime.now());
            pollStatus.put("message", "Subscribed to poll updates");

            messagingTemplate.convertAndSendToUser(sessionId, "/queue/poll-status", pollStatus);

        } catch (Exception e) {
            logger.error("Error sending poll status for poll: {}", pollId, e);
        }
    }

    /**
     * Send pending notifications to user
     */
    private void sendPendingNotifications(SessionInfo sessionInfo) {
        try {
            Map<String, Object> notificationStatus = new java.util.HashMap<>();
            notificationStatus.put("type", "NOTIFICATION_STATUS");
            notificationStatus.put("message", "Subscribed to notifications");
            notificationStatus.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSendToUser(
                    sessionInfo.getSessionId(),
                    "/queue/notification-status",
                    notificationStatus
            );

        } catch (Exception e) {
            logger.error("Error sending pending notifications to user: {}", sessionInfo.getUsername(), e);
        }
    }

    /**
     * Send analytics data to user
     */
    private void sendAnalyticsData(String sessionId) {
        try {
            Map<String, Object> analyticsStatus = new java.util.HashMap<>();
            analyticsStatus.put("type", "ANALYTICS_STATUS");
            analyticsStatus.put("message", "Subscribed to analytics updates");
            analyticsStatus.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSendToUser(sessionId, "/queue/analytics-status", analyticsStatus);

        } catch (Exception e) {
            logger.error("Error sending analytics data", e);
        }
    }

    /**
     * Notify poll subscribers that a user left
     */
    private void notifyPollUserLeft(String pollId, SessionInfo sessionInfo) {
        try {
            Map<String, Object> userLeftMessage = new java.util.HashMap<>();
            userLeftMessage.put("type", "USER_LEFT_POLL");
            userLeftMessage.put("pollId", pollId);
            userLeftMessage.put("userId", sessionInfo.getUserId());
            userLeftMessage.put("username", sessionInfo.getUsername());
            userLeftMessage.put("timestamp", LocalDateTime.now());

            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/users", userLeftMessage);

        } catch (Exception e) {
            logger.error("Error notifying poll user left for poll: {}", pollId, e);
        }
    }

    /**
     * Extract poll ID from destination
     */
    private String extractPollIdFromDestination(String destination) {
        // Extract poll ID from destinations like "/topic/polls/123/results"
        String[] parts = destination.split("/");
        for (int i = 0; i < parts.length; i++) {
            if ("polls".equals(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }
        return null;
    }

    // Getter methods for monitoring
    public int getActiveConnectionsCount() {
        return activeConnections.get();
    }

    public Map<String, SessionInfo> getActiveSessions() {
        return new ConcurrentHashMap<>(activeSessions);
    }

    public SessionInfo getSessionInfo(String sessionId) {
        return activeSessions.get(sessionId);
    }

    /**
     * Session information class
     */
    public static class SessionInfo {
        private String sessionId;
        private String userId;
        private String username;
        private String userAgent;
        private boolean connected;
        private LocalDateTime connectedAt;
        private LocalDateTime disconnectedAt;
        private LocalDateTime lastActivity;
        private java.util.Set<String> subscriptions = new java.util.concurrent.ConcurrentHashMap<String, Boolean>().keySet(java.util.concurrent.ConcurrentHashMap.newKeySet());

        // Getters and setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getUserAgent() { return userAgent; }
        public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
        public boolean isConnected() { return connected; }
        public void setConnected(boolean connected) { this.connected = connected; }
        public LocalDateTime getConnectedAt() { return connectedAt; }
        public void setConnectedAt(LocalDateTime connectedAt) { this.connectedAt = connectedAt; }
        public LocalDateTime getDisconnectedAt() { return disconnectedAt; }
        public void setDisconnectedAt(LocalDateTime disconnectedAt) { this.disconnectedAt = disconnectedAt; }
        public LocalDateTime getLastActivity() { return lastActivity; }
        public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
        public java.util.Set<String> getSubscriptions() { return subscriptions; }

        public void addSubscription(String subscription) {
            this.subscriptions.add(subscription);
        }

        public void removeSubscription(String subscription) {
            this.subscriptions.remove(subscription);
        }
    }
}
