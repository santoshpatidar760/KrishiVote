package com.farmerpoll.repository;

import com.farmerpoll.entity.User;
import com.farmerpoll.enums.Role;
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
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    // Basic finder methods
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Role-based queries
    List<User> findByRole(Role role);

    Page<User> findByRole(Role role, Pageable pageable);

    List<User> findByRoleIn(List<Role> roles);

    long countByRole(Role role);

    // Status-based queries
    List<User> findByIsVerifiedTrue();

    List<User> findByIsVerifiedFalse();

    List<User> findByIsActiveTrue();

    List<User> findByIsActiveFalse();

    Page<User> findByIsVerifiedAndIsActive(Boolean isVerified, Boolean isActive, Pageable pageable);

    // Search queries
    @Query("SELECT u FROM User u WHERE " +
            "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    // Date-based queries
    List<User> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    List<User> findByLastLoginAtAfter(LocalDateTime lastLoginTime);

    List<User> findByEmailVerifiedAtIsNotNull();

    List<User> findByEmailVerifiedAtIsNull();

    // Statistics queries
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate")
    long countNewUsersFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT COUNT(u) FROM User u WHERE u.lastLoginAt >= :startDate")
    long countActiveUsersFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    // Update queries
    @Modifying
    @Query("UPDATE User u SET u.isVerified = true, u.emailVerifiedAt = :verifiedAt WHERE u.id = :userId")
    int markUserAsVerified(@Param("userId") Long userId, @Param("verifiedAt") LocalDateTime verifiedAt);

    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    int updateLastLoginTime(@Param("userId") Long userId, @Param("loginTime") LocalDateTime loginTime);

    @Modifying
    @Query("UPDATE User u SET u.isActive = :isActive WHERE u.id = :userId")
    int updateUserActiveStatus(@Param("userId") Long userId, @Param("isActive") Boolean isActive);

    // Complex queries
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true AND u.isVerified = true")
    List<User> findActiveVerifiedUsersByRole(@Param("role") Role role);

    @Query("SELECT u FROM User u LEFT JOIN u.notifications n WHERE n.isRead = false GROUP BY u HAVING COUNT(n) > :count")
    List<User> findUsersWithUnreadNotificationsGreaterThan(@Param("count") Long count);

    @Query("SELECT u FROM User u WHERE u.id NOT IN (SELECT DISTINCT v.farmer.user.id FROM Vote v WHERE v.timestamp >= :fromDate)")
    List<User> findUsersWithoutRecentVotes(@Param("fromDate") LocalDateTime fromDate);
}
