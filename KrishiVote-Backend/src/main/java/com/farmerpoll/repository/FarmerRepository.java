package com.farmerpoll.repository;

import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.FarmerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FarmerRepository extends JpaRepository<Farmer, Long>, JpaSpecificationExecutor<Farmer> {

    // Basic finder methods
    Optional<Farmer> findByUser(User user);

    Optional<Farmer> findByUserId(Long userId);

    Optional<Farmer> findByAadharNumber(String aadharNumber);

    Optional<Farmer> findByRegistrationNumber(String registrationNumber);

    boolean existsByAadharNumber(String aadharNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    // Status-based queries
    List<Farmer> findByStatus(FarmerStatus status);

    Page<Farmer> findByStatus(FarmerStatus status, Pageable pageable);

    List<Farmer> findByStatusIn(List<FarmerStatus> statuses);

    long countByStatus(FarmerStatus status);

    List<Farmer> findByStatusAndIsActiveTrue(FarmerStatus status);

    // Location-based queries
    List<Farmer> findByState(String state);

    List<Farmer> findByDistrict(String district);

    List<Farmer> findByPinCode(String pinCode);

    List<Farmer> findByStateAndDistrict(String state, String district);

    @Query("SELECT f FROM Farmer f WHERE LOWER(f.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<Farmer> findByLocationContaining(@Param("location") String location);

    // Farm size queries
    List<Farmer> findByFarmSizeBetween(BigDecimal minSize, BigDecimal maxSize);

    List<Farmer> findByFarmSizeGreaterThan(BigDecimal minSize);

    List<Farmer> findByFarmSizeLessThan(BigDecimal maxSize);

    @Query("SELECT AVG(f.farmSize) FROM Farmer f WHERE f.status = 'VERIFIED'")
    BigDecimal getAverageFarmSize();

    // Experience-based queries
    List<Farmer> findByYearsOfExperienceGreaterThan(Integer years);

    List<Farmer> findByYearsOfExperienceBetween(Integer minYears, Integer maxYears);

    // Search queries
    @Query("SELECT f FROM Farmer f WHERE " +
            "LOWER(f.farmName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.user.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Farmer> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    // Verification queries
    List<Farmer> findByVerifiedAtIsNotNull();

    List<Farmer> findByVerifiedAtIsNull();

    List<Farmer> findByVerifiedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT f FROM Farmer f WHERE f.status = 'PENDING' AND f.createdAt < :cutoffDate")
    List<Farmer> findPendingFarmersOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Statistics queries
    @Query("SELECT COUNT(f) FROM Farmer f WHERE f.createdAt >= :startDate")
    long countNewFarmersFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT f.status, COUNT(f) FROM Farmer f GROUP BY f.status")
    List<Object[]> countFarmersByStatus();

    @Query("SELECT f.state, COUNT(f) FROM Farmer f WHERE f.status = 'VERIFIED' GROUP BY f.state ORDER BY COUNT(f) DESC")
    List<Object[]> countVerifiedFarmersByState();

    @Query("SELECT f.district, COUNT(f) FROM Farmer f WHERE f.state = :state AND f.status = 'VERIFIED' GROUP BY f.district")
    List<Object[]> countVerifiedFarmersByDistrict(@Param("state") String state);

    // Update queries
    @Modifying
    @Query("UPDATE Farmer f SET f.status = :status, f.verifiedAt = :verifiedAt, f.verifiedBy = :verifiedBy WHERE f.id = :farmerId")
    int updateFarmerStatus(@Param("farmerId") Long farmerId, @Param("status") FarmerStatus status,
                           @Param("verifiedAt") LocalDateTime verifiedAt, @Param("verifiedBy") Long verifiedBy);

    @Modifying
    @Query("UPDATE Farmer f SET f.isActive = :isActive WHERE f.id = :farmerId")
    int updateFarmerActiveStatus(@Param("farmerId") Long farmerId, @Param("isActive") Boolean isActive);

    // Complex queries
    @Query("SELECT f FROM Farmer f WHERE f.status = 'VERIFIED' AND f.isActive = true")
    List<Farmer> findAllActiveVerifiedFarmers();

    @Query("SELECT f FROM Farmer f LEFT JOIN f.votes v GROUP BY f HAVING COUNT(v) >= :minVotes")
    List<Farmer> findFarmersWithMinimumVotes(@Param("minVotes") Long minVotes);

    @Query("SELECT f FROM Farmer f WHERE f.id NOT IN (SELECT DISTINCT v.farmer.id FROM Vote v WHERE v.timestamp >= :fromDate)")
    List<Farmer> findFarmersWithoutRecentVotes(@Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT f FROM Farmer f WHERE f.farmSize > (SELECT AVG(f2.farmSize) FROM Farmer f2 WHERE f2.district = f.district)")
    List<Farmer> findFarmersWithAboveAverageFarmSize();
}
