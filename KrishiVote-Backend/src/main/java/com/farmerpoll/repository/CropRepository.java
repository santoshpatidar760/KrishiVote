package com.farmerpoll.repository;

import com.farmerpoll.entity.Crop;
import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CropRepository extends JpaRepository<Crop, Long>, JpaSpecificationExecutor<Crop> {

    // Basic finder methods
    Optional<Crop> findByName(String name);

    Optional<Crop> findByScientificName(String scientificName);

    boolean existsByName(String name);

    boolean existsByScientificName(String scientificName);

    // Active/Inactive queries
    List<Crop> findByIsActiveTrue();

    List<Crop> findByIsActiveFalse();

    Page<Crop> findByIsActive(Boolean isActive, Pageable pageable);

    // Featured crops
    List<Crop> findByIsFeaturedTrue();

    List<Crop> findByIsFeaturedTrueAndIsActiveTrue();

    // Category-based queries
    List<Crop> findByCategory(CropCategory category);

    Page<Crop> findByCategory(CropCategory category, Pageable pageable);

    List<Crop> findByCategoryIn(List<CropCategory> categories);

    List<Crop> findByCategoryAndIsActiveTrue(CropCategory category);

    long countByCategory(CropCategory category);

    // Season-based queries
    List<Crop> findBySeason(CropSeason season);

    Page<Crop> findBySeason(CropSeason season, Pageable pageable);

    List<Crop> findBySeasonIn(List<CropSeason> seasons);

    List<Crop> findBySeasonAndIsActiveTrue(CropSeason season);

    @Query("SELECT c FROM Crop c WHERE c.season = :season AND c.isActive = true ORDER BY c.popularityScore DESC")
    List<Crop> findPopularCropsBySeason(@Param("season") CropSeason season);

    // Water requirement queries
    List<Crop> findByWaterRequirement(WaterRequirement waterRequirement);

    List<Crop> findByWaterRequirementIn(List<WaterRequirement> waterRequirements);

    List<Crop> findByWaterRequirementAndSeasonAndIsActiveTrue(WaterRequirement waterRequirement, CropSeason season);

    // Growth period queries
    List<Crop> findByGrowthPeriodDaysBetween(Integer minDays, Integer maxDays);

    List<Crop> findByGrowthPeriodDaysLessThan(Integer maxDays);

    List<Crop> findByGrowthPeriodDaysGreaterThan(Integer minDays);

    // Search queries
    @Query("SELECT c FROM Crop c WHERE " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.scientificName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Crop> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT c FROM Crop c WHERE c.isActive = true AND " +
            "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Crop> findActiveCropsByNameContaining(@Param("searchTerm") String searchTerm);

    // Popularity queries
    List<Crop> findTop10ByIsActiveTrueOrderByPopularityScoreDesc();

    @Query("SELECT c FROM Crop c WHERE c.isActive = true ORDER BY c.popularityScore DESC")
    Page<Crop> findCropsByPopularityDesc(Pageable pageable);

    @Query("SELECT c FROM Crop c WHERE c.category = :category AND c.isActive = true ORDER BY c.popularityScore DESC")
    List<Crop> findTopCropsByCategory(@Param("category") CropCategory category, Pageable pageable);

    // Statistics queries
    @Query("SELECT c.category, COUNT(c) FROM Crop c WHERE c.isActive = true GROUP BY c.category")
    List<Object[]> countActiveCropsByCategory();

    @Query("SELECT c.season, COUNT(c) FROM Crop c WHERE c.isActive = true GROUP BY c.season")
    List<Object[]> countActiveCropsBySeason();

    @Query("SELECT c.waterRequirement, COUNT(c) FROM Crop c WHERE c.isActive = true GROUP BY c.waterRequirement")
    List<Object[]> countActiveCropsByWaterRequirement();

    @Query("SELECT AVG(c.growthPeriodDays) FROM Crop c WHERE c.isActive = true")
    Double getAverageGrowthPeriod();

    @Query("SELECT AVG(c.popularityScore) FROM Crop c WHERE c.isActive = true")
    Double getAveragePopularityScore();

    // Update queries
    @Modifying
    @Query("UPDATE Crop c SET c.popularityScore = c.popularityScore + :increment WHERE c.id = :cropId")
    int incrementPopularityScore(@Param("cropId") Long cropId, @Param("increment") Integer increment);

    @Modifying
    @Query("UPDATE Crop c SET c.isActive = :isActive WHERE c.id = :cropId")
    int updateActiveStatus(@Param("cropId") Long cropId, @Param("isActive") Boolean isActive);

    @Modifying
    @Query("UPDATE Crop c SET c.isFeatured = :isFeatured WHERE c.id = :cropId")
    int updateFeaturedStatus(@Param("cropId") Long cropId, @Param("isFeatured") Boolean isFeatured);

    // Complex queries
    @Query("SELECT c FROM Crop c WHERE c.id IN " +
            "(SELECT po.crop.id FROM PollOption po GROUP BY po.crop.id HAVING COUNT(po) >= :minPolls)")
    List<Crop> findCropsWithMinimumPolls(@Param("minPolls") Long minPolls);

    @Query("SELECT c FROM Crop c WHERE c.category = :category AND c.season = :season AND " +
            "c.waterRequirement = :waterReq AND c.isActive = true")
    List<Crop> findCropsByCriteria(@Param("category") CropCategory category,
                                   @Param("season") CropSeason season,
                                   @Param("waterReq") WaterRequirement waterReq);

    @Query("SELECT c FROM Crop c WHERE c.growthPeriodDays <= :maxDays AND c.waterRequirement IN :waterReqs AND c.isActive = true")
    List<Crop> findSuitableCropsForConditions(@Param("maxDays") Integer maxDays,
                                              @Param("waterReqs") List<WaterRequirement> waterReqs);
}
