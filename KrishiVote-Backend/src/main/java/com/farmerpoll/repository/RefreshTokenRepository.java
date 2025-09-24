package com.farmerpoll.repository;

import com.farmerpoll.entity.RefreshToken;
import com.farmerpoll.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Basic finder methods
    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUser(User user);

    Optional<RefreshToken> findByUserId(Long userId);

    boolean existsByToken(String token);

    boolean existsByUser(User user);

    // Active/Inactive tokens
    List<RefreshToken> findByIsActiveTrue();

    List<RefreshToken> findByIsActiveFalse();

    Optional<RefreshToken> findByUserAndIsActiveTrue(User user);

    Optional<RefreshToken> findByTokenAndIsActiveTrue(String token);

    // Expiry queries
    List<RefreshToken> findByExpiryDateBefore(LocalDateTime expiryTime);

    List<RefreshToken> findByExpiryDateAfter(LocalDateTime expiryTime);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiryDate < :now")
    List<RefreshToken> findExpiredTokens(@Param("now") LocalDateTime now);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiryDate > :now AND rt.isActive = true")
    List<RefreshToken> findValidTokens(@Param("now") LocalDateTime now);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiryDate BETWEEN :now AND :futureTime AND rt.isActive = true")
    List<RefreshToken> findTokensExpiringSoon(@Param("now") LocalDateTime now, @Param("futureTime") LocalDateTime futureTime);

    // Blacklist queries
    List<RefreshToken> findByIsBlacklistedTrue();

    List<RefreshToken> findByIsBlacklistedFalse();

    List<RefreshToken> findByBlacklistedAtIsNotNull();

    List<RefreshToken> findByBlacklistedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    // Revocation queries
    List<RefreshToken> findByRevokedAtIsNotNull();

    List<RefreshToken> findByRevokedAtIsNull();

    List<RefreshToken> findByRevokedBy(Long revokedBy);

    List<RefreshToken> findByRevokeReason(String revokeReason);

    List<RefreshToken> findByRevokedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    // Usage queries
    List<RefreshToken> findByUsageCountGreaterThan(Long minUsageCount);

    List<RefreshToken> findByUsageCountBetween(Long minCount, Long maxCount);

    List<RefreshToken> findByLastUsedAtAfter(LocalDateTime afterTime);

    List<RefreshToken> findByLastUsedAtIsNull();

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.usageCount >= rt.maxUsageCount")
    List<RefreshToken> findTokensExceedingUsageLimit();

    @Query("SELECT rt FROM RefreshToken rt ORDER BY rt.usageCount DESC")
    List<RefreshToken> findMostUsedTokens();

    // Device/IP queries
    List<RefreshToken> findByIpAddress(String ipAddress);

    List<RefreshToken> findByPlatform(String platform);

    List<RefreshToken> findByBrowser(String browser);

    List<RefreshToken> findByLocation(String location);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.deviceInfo LIKE %:devicePattern%")
    List<RefreshToken> findByDevicePattern(@Param("devicePattern") String devicePattern);

    // Session queries
    List<RefreshToken> findBySessionId(String sessionId);

    List<RefreshToken> findBySessionIdIsNotNull();

    List<RefreshToken> findBySessionIdIsNull();

    // Auto-renewal queries
    List<RefreshToken> findByAutoRenewedTrue();

    List<RefreshToken> findByAutoRenewedFalse();

    List<RefreshToken> findByParentTokenId(Long parentTokenId);

    List<RefreshToken> findByParentTokenIdIsNotNull();

    // Time-based queries
    List<RefreshToken> findByCreatedAtAfter(LocalDateTime afterTime);

    List<RefreshToken> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.createdAt >= :fromDate ORDER BY rt.createdAt DESC")
    List<RefreshToken> findRecentTokens(@Param("fromDate") LocalDateTime fromDate);

    // Statistics queries
    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.user = :user")
    long countByUser(@Param("user") User user);

    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.isActive = true")
    long countActiveTokens();

    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.expiryDate < :now")
    long countExpiredTokens(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.isBlacklisted = true")
    long countBlacklistedTokens();

    @Query("SELECT rt.platform, COUNT(rt) FROM RefreshToken rt WHERE rt.platform IS NOT NULL GROUP BY rt.platform")
    List<Object[]> countTokensByPlatform();

    @Query("SELECT rt.browser, COUNT(rt) FROM RefreshToken rt WHERE rt.browser IS NOT NULL GROUP BY rt.browser")
    List<Object[]> countTokensByBrowser();

    @Query("SELECT AVG(rt.usageCount) FROM RefreshToken rt WHERE rt.isActive = true")
    Double getAverageUsageCount();

    @Query("SELECT SUM(rt.usageCount) FROM RefreshToken rt")
    Long getTotalUsageCount();

    // Update queries
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.usageCount = rt.usageCount + 1, rt.lastUsedAt = :lastUsedAt WHERE rt.id = :tokenId")
    int incrementUsageCount(@Param("tokenId") Long tokenId, @Param("lastUsedAt") LocalDateTime lastUsedAt);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isActive = false, rt.revokedAt = :revokedAt, rt.revokedBy = :revokedBy, rt.revokeReason = :reason WHERE rt.id = :tokenId")
    int revokeToken(@Param("tokenId") Long tokenId, @Param("revokedAt") LocalDateTime revokedAt,
                    @Param("revokedBy") Long revokedBy, @Param("reason") String reason);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isBlacklisted = true, rt.blacklistedAt = :blacklistedAt, rt.blacklistReason = :reason, rt.isActive = false WHERE rt.id = :tokenId")
    int blacklistToken(@Param("tokenId") Long tokenId, @Param("blacklistedAt") LocalDateTime blacklistedAt, @Param("reason") String reason);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.expiryDate = :newExpiryDate WHERE rt.id = :tokenId")
    int extendToken(@Param("tokenId") Long tokenId, @Param("newExpiryDate") LocalDateTime newExpiryDate);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.token = :newToken, rt.expiryDate = :newExpiryDate, rt.autoRenewed = true, rt.usageCount = 0, rt.lastUsedAt = null WHERE rt.id = :tokenId")
    int renewToken(@Param("tokenId") Long tokenId, @Param("newToken") String newToken, @Param("newExpiryDate") LocalDateTime newExpiryDate);

    // Bulk operations
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isActive = false WHERE rt.expiryDate < :expiryTime")
    int deactivateExpiredTokens(@Param("expiryTime") LocalDateTime expiryTime);

    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.isActive = false WHERE rt.user = :user AND rt.isActive = true")
    int revokeAllUserTokens(@Param("user") User user);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiryDate < :expiryTime AND rt.isActive = false")
    int deleteExpiredTokens(@Param("expiryTime") LocalDateTime expiryTime);

    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.revokedAt < :cutoffDate")
    int deleteOldRevokedTokens(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Validation queries
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.token = :token AND rt.isActive = true AND rt.expiryDate > :now AND rt.isBlacklisted = false")
    Optional<RefreshToken> findValidToken(@Param("token") String token, @Param("now") LocalDateTime now);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.user = :user AND rt.isActive = true AND rt.expiryDate > :now AND rt.isBlacklisted = false")
    Optional<RefreshToken> findValidTokenByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    // Complex queries
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.user = :user ORDER BY rt.createdAt DESC")
    List<RefreshToken> findUserTokensOrderByCreatedAtDesc(@Param("user") User user);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.ipAddress = :ipAddress AND rt.isActive = true")
    List<RefreshToken> findActiveTokensByIpAddress(@Param("ipAddress") String ipAddress);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.user.id = :userId AND rt.sessionId = :sessionId")
    Optional<RefreshToken> findByUserIdAndSessionId(@Param("userId") Long userId, @Param("sessionId") String sessionId);

    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiryDate BETWEEN :startTime AND :endTime ORDER BY rt.expiryDate ASC")
    List<RefreshToken> findTokensExpiringInTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    // Security queries
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.ipAddress = :ipAddress AND rt.createdAt >= :recentTime")
    List<RefreshToken> findRecentTokensByIpAddress(@Param("ipAddress") String ipAddress, @Param("recentTime") LocalDateTime recentTime);

    @Query("SELECT rt.ipAddress, COUNT(rt) FROM RefreshToken rt WHERE rt.createdAt >= :recentTime GROUP BY rt.ipAddress HAVING COUNT(rt) > :threshold")
    List<Object[]> findSuspiciousIpAddresses(@Param("recentTime") LocalDateTime recentTime, @Param("threshold") Long threshold);
}
