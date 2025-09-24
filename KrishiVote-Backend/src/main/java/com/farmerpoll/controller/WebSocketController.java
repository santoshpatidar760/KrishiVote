package com.farmerpoll.controller;

import com.farmerpoll.service.interfaces.WebSocketService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.HashMap;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/websocket")
@CrossOrigin(origins = "*", maxAge = 3600)
public class WebSocketController {

    @Autowired
    private WebSocketService webSocketService;

    /**
     * Handle user connection
     */
    @MessageMapping("/connect")
    @SendToUser("/queue/connection")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public Map<String, Object> handleConnection(@CurrentUser CustomUserPrincipal currentUser) {

        Map<String, Object> response = new HashMap<>();
        response.put("status", "connected");
        response.put("userId", currentUser.getId());
        response.put("username", currentUser.getUsername());
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Handle user disconnection
     */
    @MessageMapping("/disconnect")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public void handleDisconnection(@CurrentUser CustomUserPrincipal currentUser) {

        webSocketService.handleUserDisconnection(currentUser.getId().toString(), null);
    }

    /**
     * Subscribe to poll updates
     */
    @SubscribeMapping("/polls/{pollId}/updates")
    public Map<String, Object> subscribeToPollUpdates(@DestinationVariable Long pollId) {

        Map<String, Object> response = new HashMap<>();
        response.put("pollId", pollId);
        response.put("subscribed", true);
        response.put("message", "Subscribed to poll updates");
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Subscribe to live results
     */
    @SubscribeMapping("/polls/{pollId}/results")
    public Map<String, Object> subscribeToLiveResults(@DestinationVariable Long pollId) {

        Map<String, Object> response = new HashMap<>();
        response.put("pollId", pollId);
        response.put("subscribed", true);
        response.put("message", "Subscribed to live results");
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Subscribe to notifications
     */
    @SubscribeMapping("/notifications")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public Map<String, Object> subscribeToNotifications(@CurrentUser CustomUserPrincipal currentUser) {

        webSocketService.subscribeUserToChannel(currentUser.getId().toString(), "notifications");

        Map<String, Object> response = new HashMap<>();
        response.put("userId", currentUser.getId());
        response.put("subscribed", true);
        response.put("message", "Subscribed to notifications");
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Send typing indicator
     */
    @MessageMapping("/typing/{channel}")
    @SendTo("/topic/channels/{channel}/typing")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public Map<String, Object> sendTypingIndicator(
            @DestinationVariable String channel,
            @RequestBody Map<String, Object> message,
            @CurrentUser CustomUserPrincipal currentUser) {

        boolean isTyping = (Boolean) message.getOrDefault("isTyping", false);

        webSocketService.sendTypingIndicator(currentUser.getId().toString(), channel, isTyping);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", currentUser.getId());
        response.put("username", currentUser.getUsername());
        response.put("channel", channel);
        response.put("isTyping", isTyping);
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Send user presence update
     */
    @MessageMapping("/presence")
    @SendTo("/topic/presence")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public Map<String, Object> updatePresence(
            @RequestBody Map<String, Object> message,
            @CurrentUser CustomUserPrincipal currentUser) {

        String status = (String) message.getOrDefault("status", "ONLINE");

        webSocketService.sendPresenceUpdate(currentUser.getId().toString(), status);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", currentUser.getId());
        response.put("username", currentUser.getUsername());
        response.put("status", status);
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    /**
     * Broadcast message to channel (Admin only)
     */
    @MessageMapping("/broadcast/{channel}")
    @SendTo("/topic/{channel}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> broadcastToChannel(
            @DestinationVariable String channel,
            @RequestBody Map<String, Object> message,
            @CurrentUser CustomUserPrincipal currentUser) {

        webSocketService.broadcastToChannel(channel, message);

        Map<String, Object> response = new HashMap<>();
        response.put("channel", channel);
        response.put("message", message);
        response.put("sender", currentUser.getUsername());
        response.put("timestamp", LocalDateTime.now());

        return response;
    }

    // REST endpoints for WebSocket management

    /**
     * Get online users count
     */
    @GetMapping("/online-users/count")
    public ResponseEntity<Map<String, Object>> getOnlineUsersCount() {

        int count = webSocketService.getOnlineUserCount();

        Map<String, Object> response = new HashMap<>();
        response.put("onlineUsers", count);
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    /**
     * Get online users (Admin only)
     */
    @GetMapping("/online-users")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<Map<String, Object>> getOnlineUsers() {

        var onlineUsers = webSocketService.getOnlineUsers();

        Map<String, Object> response = new HashMap<>();
        response.put("onlineUsers", onlineUsers);
        response.put("count", onlineUsers.size());
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    /**
     * Get connection metrics (Admin only)
     */
    @GetMapping("/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Object> getConnectionMetrics() {

        Object metrics = webSocketService.getConnectionMetrics();

        return ResponseEntity.ok(metrics);
    }

    /**
     * Get channel subscribers (Admin only)
     */
    @GetMapping("/channels/{channel}/subscribers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<Map<String, Object>> getChannelSubscribers(@PathVariable String channel) {

        var subscribers = webSocketService.getChannelSubscribers(channel);

        Map<String, Object> response = new HashMap<>();
        response.put("channel", channel);
        response.put("subscribers", subscribers);
        response.put("count", subscribers.size());
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }

    /**
     * Send test message (Admin only)
     */
    @PostMapping("/test-message")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> sendTestMessage(
            @RequestParam String message,
            @RequestParam(required = false) String channel) {

        if (channel != null) {
            webSocketService.broadcastToChannel(channel, Map.of("message", message, "type", "TEST"));
        } else {
            webSocketService.broadcastToAllUsers(Map.of("message", message, "type", "TEST"));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Test message sent");
        response.put("channel", channel);
        response.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(response);
    }
}
