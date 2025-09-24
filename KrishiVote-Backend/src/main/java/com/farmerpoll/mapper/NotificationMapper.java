package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.notification.CreateNotificationRequest;
import com.farmerpoll.dto.response.notification.NotificationResponse;
import com.farmerpoll.dto.response.notification.NotificationListResponse;
import com.farmerpoll.entity.Notification;
import com.farmerpoll.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NotificationMapper {

    /**
     * Convert Notification entity to NotificationResponse DTO
     */
    public NotificationResponse toNotificationResponse(Notification notification) {
        if (notification == null) {
            return null;
        }

        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUser().getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setPriority(notification.getPriority());
        response.setIsRead(notification.getIsRead());
        response.setReadAt(notification.getReadAt());
        response.setData(notification.getData());
        response.setExpiresAt(notification.getExpiresAt());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }

    /**
     * Convert Notification entity to NotificationListResponse DTO
     */
    public NotificationListResponse toNotificationListResponse(Notification notification) {
        if (notification == null) {
            return null;
        }

        NotificationListResponse response = new NotificationListResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setPriority(notification.getPriority());
        response.setIsRead(notification.getIsRead());
        response.setCreatedAt(notification.getCreatedAt());

        return response;
    }

    /**
     * Convert CreateNotificationRequest to Notification entity
     */
    public Notification toNotification(CreateNotificationRequest request, User user) {
        if (request == null || user == null) {
            return null;
        }

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setPriority(request.getPriority() != null ?
                request.getPriority() : com.farmerpoll.enums.NotificationPriority.NORMAL);
        notification.setIsRead(false);
        notification.setData(request.getData());
        notification.setExpiresAt(request.getExpiresAt());

        return notification;
    }

    /**
     * Create system notification
     */
    public Notification createSystemNotification(String title, String message,
                                                 com.farmerpoll.enums.NotificationPriority priority, User user) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(com.farmerpoll.enums.NotificationType.SYSTEM);
        notification.setPriority(priority != null ? priority : com.farmerpoll.enums.NotificationPriority.NORMAL);
        notification.setIsRead(false);

        return notification;
    }

    /**
     * Create poll notification
     */
    public Notification createPollNotification(String title, String message, Long pollId, User user) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(com.farmerpoll.enums.NotificationType.POLL_CREATED);
        notification.setPriority(com.farmerpoll.enums.NotificationPriority.NORMAL);
        notification.setIsRead(false);

        // Add poll data
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("pollId", pollId);
        notification.setData(data);

        return notification;
    }

    /**
     * Create vote confirmation notification
     */
    public Notification createVoteConfirmationNotification(String pollTitle, Long pollId, User user) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle("Vote Recorded Successfully");
        notification.setMessage("Your vote has been recorded for poll: " + pollTitle);
        notification.setType(com.farmerpoll.enums.NotificationType.VOTE_CONFIRMATION);
        notification.setPriority(com.farmerpoll.enums.NotificationPriority.NORMAL);
        notification.setIsRead(false);

        // Add poll data
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("pollId", pollId);
        data.put("pollTitle", pollTitle);
        notification.setData(data);

        return notification;
    }

    /**
     * Create account status notification
     */
    public Notification createAccountStatusNotification(String title, String message,
                                                        String status, User user) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(com.farmerpoll.enums.NotificationType.ACCOUNT_STATUS);
        notification.setPriority(com.farmerpoll.enums.NotificationPriority.HIGH);
        notification.setIsRead(false);

        // Add status data
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("status", status);
        notification.setData(data);

        return notification;
    }

    /**
     * Convert list of Notification entities to list of NotificationResponse DTOs
     */
    public List<NotificationResponse> toNotificationResponseList(List<Notification> notifications) {
        if (notifications == null) {
            return null;
        }

        return notifications.stream()
                .map(this::toNotificationResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Notification entities to list of NotificationListResponse DTOs
     */
    public List<NotificationListResponse> toNotificationListResponseList(List<Notification> notifications) {
        if (notifications == null) {
            return null;
        }

        return notifications.stream()
                .map(this::toNotificationListResponse)
                .collect(Collectors.toList());
    }
}
