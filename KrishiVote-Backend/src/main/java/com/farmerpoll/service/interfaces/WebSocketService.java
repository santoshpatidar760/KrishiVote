package com.farmerpoll.service.interfaces;

import java.util.Map;

public interface WebSocketService {

    /**
     * Send message to specific user
     */
    void sendMessageToUser(Long userId, String destination, Object message);

    /**
     * Send message to multiple users
     */
    void sendMessageToUsers(java.util.List<Long> userIds, String destination, Object message);

    /**
     * Broadcast message to all connected users
     */
    void broadcastMessage(String destination, Object message);

    /**
     * Send notification to user via WebSocket
     */
    void sendNotificationToUser(Long userId, Object notification);

    /**
     * Send real-time poll results
     */
    void sendPollResults(Long pollId, Object results);

    /**
     * Send live poll updates
     */
    void sendLivePollUpdate(Long pollId, String updateType, Object data);

    /**
     * Send vote confirmation
     */
    void sendVoteConfirmation(Long farmerId, Long pollId, Object voteData);

    /**
     * Send poll status update
     */
    void sendPollStatusUpdate(Long pollId, String newStatus);

    /**
     * Send farmer verification update
     */
    void sendFarmerVerificationUpdate(Long farmerId, String status, String reason);

    /**
     * Send system announcement
     */
    void sendSystemAnnouncement(Object announcement);

    /**
     * Send typing indicator
     */
    void sendTypingIndicator(Long userId, String destination, boolean isTyping);

    /**
     * Send user presence update
     */
    void sendPresenceUpdate(Long userId, String status);

    /**
     * Send real-time analytics update
     */
    void sendAnalyticsUpdate(String analyticsType, Object data);

    /**
     * Send dashboard update
     */
    void sendDashboardUpdate(Long userId, Object dashboardData);

    /**
     * Join user to room/topic
     */
    void joinUserToRoom(Long userId, String roomName);

    /**
     * Remove user from room/topic
     */
    void removeUserFromRoom(Long userId, String roomName);

    /**
     * Send message to room
     */
    void sendMessageToRoom(String roomName, Object message);

    /**
     * Get connected users count
     */
    Integer getConnectedUsersCount();

    /**
     * Get connected users in room
     */
    java.util.List<Long> getConnectedUsersInRoom(String roomName);

    /**
     * Check if user is connected
     */
    boolean isUserConnected(Long userId);

    /**
     * Get user connection info
     */
    Object getUserConnectionInfo(Long userId);

    /**
     * Handle user connection
     */
    void handleUserConnection(Long userId, String sessionId, Map<String, Object> connectionData);

    /**
     * Handle user disconnection
     */
    void handleUserDisconnection(Long userId, String sessionId);

    /**
     * Send connection acknowledgment
     */
    void sendConnectionAcknowledgment(Long userId, String sessionId);

    /**
     * Send heartbeat/ping
     */
    void sendHeartbeat(Long userId);

    /**
     * Handle heartbeat response
     */
    void handleHeartbeatResponse(Long userId, String sessionId);

    /**
     * Get WebSocket statistics
     */
    Object getWebSocketStatistics();

    /**
     * Get user session information
     */
    Object getUserSessionInfo(Long userId);

    /**
     * Force disconnect user
     */
    void forceDisconnectUser(Long userId, String reason);

    /**
     * Send error message
     */
    void sendErrorMessage(Long userId, String errorCode, String errorMessage);

    /**
     * Log WebSocket event
     */
    void logWebSocketEvent(Long userId, String eventType, Map<String, Object> eventData);

    /**
     * Get connection logs
     */
    Object getConnectionLogs(Long userId);

    /**
     * Clean up inactive connections
     */
    void cleanupInactiveConnections();

    /**
     * Send bulk notifications via WebSocket
     */
    void sendBulkNotifications(java.util.List<Long> userIds, Object notification);
}
