package com.farmerpoll.repository;

import com.farmerpoll.entity.Notification;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.NotificationPriority;
import com.farmerpoll.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {

    // Basic finder methods
    List<Notification> findByUser(User user);

    List<Notification> findByUserId(Long userId);

    Page<Notification> findByUser(User user, Pageable pageable);

    Page<Notification> findByUserId(Long userId, Pageable pageable);

    // Read/Unread queries
    List<Notification> findByIsReadFalse();

    List<Notification> findByUserAndIsReadFalse(User user);

    List<Notification> findByUserIdAndIsReadFalse(Long userId);

    List<Notification> findByIsReadTrue();

    Page<Notification> findByUserAndIsRead(User user, Boolean isRead, Pageable pageable);

    long countByUserAndIsReadFalse(User user);

    long countByUserIdAndIsReadFalse(Long userId);

    // Type-based queries
    List<Notification> findByType(NotificationType type);

    List<Notification> findByUserAndType(User user, NotificationType type);

    List<Notification> findByTypeIn(List<NotificationType> types);

    long countByType(NotificationType type);

    long countByUserAndType(User user, NotificationType type);

    // Priority-based queries
    List<Notification> findByPriority(NotificationPriority priority);

    List<Notification> findByUserAndPriority(User user, NotificationPriority priority);

    List<Notification> findByPriorityIn(List<NotificationPriority> priorities);

    @Query("SELECT n FROM Notification n WHERE n.priority IN ('HIGH', 'CRITICAL') AND n.isRead = false")
    List<Notification> findHighPriorityUnreadNotifications();

    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.priority IN ('HIGH', 'CRITICAL') AND n.isRead = false")
    List<Notification> findUserHighPriorityUnreadNotifications(@Param("user") User user);

    // Category-based queries
    List<Notification> findByCategory(String category);

    List<Notification> findByUserAndCategory(User user, String category);

    // Time-based queries
    List<Notification> findByCreatedAtAfter(LocalDateTime afterTime);

    List<Notification> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<Notification> findByUserAndCreatedAtAfter(User user, LocalDateTime afterTime);

    @Query("SELECT n FROM Notification n WHERE n.createdAt >= :fromDate ORDER BY n.createdAt DESC")
    List<Notification> findRecentNotifications(@Param("fromDate") LocalDateTime fromDate);

    // Expiry queries
    List<Notification> findByExpiryDateBefore(LocalDateTime expiryTime);

    @Query("SELECT n FROM Notification n WHERE n.expiryDate IS NOT NULL AND n.expiryDate < :now")
    List<Notification> findExpiredNotifications(@Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notification n WHERE n.autoDismiss = true AND n.createdAt < :cutoffTime")
    List<Notification> findNotificationsToAutoDismiss(@Param("cutoffTime") LocalDateTime cutoffTime);

    // Delivery status queries
    List<Notification> findBySentViaEmailTrue();

    List<Notification> findBySentViaPushTrue();

    List<Notification> findBySentViaSmsTrue();

    List<Notification> findBySentViaEmailFalse();

    @Query("SELECT n FROM Notification n WHERE n.sentViaEmail = false AND n.user.userSettings.emailNotifications = true")
    List<Notification> findPendingEmailNotifications();

    @Query("SELECT n FROM Notification n WHERE n.sentViaPush = false AND n.user.userSettings.pushNotifications = true")
    List<Notification> findPendingPushNotifications();

    // Related entity queries
    List<Notification> findByRelatedEntityType(String entityType);

    List<Notification> findByRelatedEntityTypeAndRelatedEntityId(String entityType, Long entityId);

    List<Notification> findByUserAndRelatedEntityTypeAndRelatedEntityId(User user, String entityType, Long entityId);

    // Statistics queries
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user")
    long countByUser(@Param("user") User user);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.createdAt >= :fromDate")
    long countNotificationsFromDate(@Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT n.type, COUNT(n) FROM Notification n GROUP BY n.type")
    List<Object[]> countNotificationsByType();

    @Query("SELECT n.priority, COUNT(n) FROM Notification n GROUP BY n.priority")
    List<Object[]> countNotificationsByPriority();

    @Query("SELECT n.category, COUNT(n) FROM Notification n WHERE n.category IS NOT NULL GROUP BY n.category")
    List<Object[]> countNotificationsByCategory();

    // Update queries
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.id = :notificationId")
    int markAsRead(@Param("notificationId") Long notificationId, @Param("readAt") LocalDateTime readAt);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.user = :user AND n.isRead = false")
    int markAllAsReadForUser(@Param("user") User user, @Param("readAt") LocalDateTime readAt);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = false, n.readAt = null WHERE n.id = :notificationId")
    int markAsUnread(@Param("notificationId") Long notificationId);

    @Modifying
    @Query("UPDATE Notification n SET n.sentViaEmail = true, n.emailSentAt = :sentAt WHERE n.id = :notificationId")
    int markEmailSent(@Param("notificationId") Long notificationId, @Param("sentAt") LocalDateTime sentAt);

    @Modifying
    @Query("UPDATE Notification n SET n.sentViaPush = true, n.pushSentAt = :sentAt WHERE n.id = :notificationId")
    int markPushSent(@Param("notificationId") Long notificationId, @Param("sentAt") LocalDateTime sentAt);

    @Modifying
    @Query("UPDATE Notification n SET n.sentViaSms = true, n.smsSentAt = :sentAt WHERE n.id = :notificationId")
    int markSmsSent(@Param("notificationId") Long notificationId, @Param("sentAt") LocalDateTime sentAt);

    // Bulk operations
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.expiryDate < :expiryTime")
    int deleteExpiredNotifications(@Param("expiryTime") LocalDateTime expiryTime);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.isRead = true AND n.createdAt < :cutoffDate")
    int deleteOldReadNotifications(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Complex queries
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false ORDER BY n.priority DESC, n.createdAt DESC")
    List<Notification> findUserUnreadNotificationsByPriority(@Param("user") User user);

    @Query("SELECT n FROM Notification n WHERE n.user.id IN :userIds AND n.type = :type AND n.createdAt >= :fromDate")
    List<Notification> findNotificationsForUsersAndType(@Param("userIds") List<Long> userIds,
                                                        @Param("type") NotificationType type,
                                                        @Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT n FROM Notification n WHERE n.actionUrl IS NOT NULL AND n.isRead = false AND n.expiryDate > :now")
    List<Notification> findActiveActionableNotifications(@Param("now") LocalDateTime now);

    @Query("SELECT DATE(n.createdAt), COUNT(n) FROM Notification n WHERE n.user = :user GROUP BY DATE(n.createdAt) ORDER BY DATE(n.createdAt) DESC")
    List<Object[]> getUserNotificationTimeline(@Param("user") User user);

    // Pagination with ordering
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<Notification> findByUserAndIsReadFalseOrderByPriorityDescCreatedAtDesc(User user, Pageable pageable);

    Page<Notification> findByTypeOrderByCreatedAtDesc(NotificationType type, Pageable pageable);
}
