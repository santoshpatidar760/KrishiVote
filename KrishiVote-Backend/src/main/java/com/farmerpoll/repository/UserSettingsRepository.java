package com.farmerpoll.repository;

import com.farmerpoll.entity.User;
import com.farmerpoll.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {

    // Basic finder methods
    Optional<UserSettings> findByUser(User user);

    Optional<UserSettings> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    // Theme-based queries
    List<UserSettings> findByTheme(String theme);

    long countByTheme(String theme);

    // Language-based queries
    List<UserSettings> findByLanguage(String language);

    long countByLanguage(String language);

    // Notification preferences queries
    List<UserSettings> findByEmailNotificationsTrue();

    List<UserSettings> findByPushNotificationsTrue();

    List<UserSettings> findBySmsNotificationsTrue();

    @Query("SELECT us FROM UserSettings us WHERE us.emailNotifications = true AND us.allowPollNotifications = true")
    List<UserSettings> findUsersWantingPollEmailNotifications();

    @Query("SELECT us FROM UserSettings us WHERE us.pushNotifications = true AND us.allowVoteNotifications = true")
    List<UserSettings> findUsersWantingVotePushNotifications();

    // Timezone-based queries
    List<UserSettings> findByTimezone(String timezone);

    @Query("SELECT us.timezone, COUNT(us) FROM UserSettings us GROUP BY us.timezone")
    List<Object[]> countUsersByTimezone();

    // Privacy settings queries
    List<UserSettings> findByShowProfileToPublicTrue();

    List<UserSettings> findByShowProfileToPublicFalse();

    // Update queries
    @Modifying
    @Query("UPDATE UserSettings us SET us.theme = :theme WHERE us.user.id = :userId")
    int updateTheme(@Param("userId") Long userId, @Param("theme") String theme);

    @Modifying
    @Query("UPDATE UserSettings us SET us.language = :language WHERE us.user.id = :userId")
    int updateLanguage(@Param("userId") Long userId, @Param("language") String language);

    @Modifying
    @Query("UPDATE UserSettings us SET us.emailNotifications = :enabled WHERE us.user.id = :userId")
    int updateEmailNotifications(@Param("userId") Long userId, @Param("enabled") Boolean enabled);

    @Modifying
    @Query("UPDATE UserSettings us SET us.pushNotifications = :enabled WHERE us.user.id = :userId")
    int updatePushNotifications(@Param("userId") Long userId, @Param("enabled") Boolean enabled);

    // Statistics queries
    @Query("SELECT AVG(us.itemsPerPage) FROM UserSettings us")
    Double getAverageItemsPerPage();

    @Query("SELECT us.theme, COUNT(us) * 100.0 / (SELECT COUNT(us2) FROM UserSettings us2) FROM UserSettings us GROUP BY us.theme")
    List<Object[]> getThemeUsagePercentage();
}
