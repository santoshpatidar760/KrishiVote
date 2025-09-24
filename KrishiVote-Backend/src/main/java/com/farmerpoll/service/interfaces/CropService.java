package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.crop.CreateCropRequest;
import com.farmerpoll.dto.request.crop.UpdateCropRequest;
import com.farmerpoll.dto.request.crop.CropFilterRequest;
import com.farmerpoll.dto.response.crop.CropResponse;
import com.farmerpoll.dto.response.crop.CropListResponse;
import com.farmerpoll.dto.response.crop.CropStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Crop;
import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CropService {

    /**
     * Create a new crop
     */
    CropResponse createCrop(CreateCropRequest request);

    /**
     * Get crop by ID
     */
    CropResponse getCropById(Long cropId);

    /**
     * Get crop by name
     */
    CropResponse getCropByName(String cropName);

    /**
     * Update crop information
     */
    CropResponse updateCrop(Long cropId, UpdateCropRequest request);

    /**
     * Upload crop image
     */
    CropResponse uploadCropImage(Long cropId, MultipartFile imageFile);

    /**
     * Delete crop
     */
    ApiResponse deleteCrop(Long cropId);

    /**
     * Activate crop
     */
    ApiResponse activateCrop(Long cropId);

    /**
     * Deactivate crop
     */
    ApiResponse deactivateCrop(Long cropId);

    /**
     * Get all active crops
     */
    PagedResponse<CropResponse> getAllActiveCrops(Pageable pageable);

    /**
     * Get all crops (including inactive)
     */
    PagedResponse<CropResponse> getAllCrops(Pageable pageable);

    /**
     * Get crops by category
     */
    PagedResponse<CropResponse> getCropsByCategory(CropCategory category, Pageable pageable);

    /**
     * Get crops by season
     */
    PagedResponse<CropResponse> getCropsBySeason(CropSeason season, Pageable pageable);

    /**
     * Get crops by water requirement
     */
    PagedResponse<CropResponse> getCropsByWaterRequirement(WaterRequirement waterRequirement, Pageable pageable);

    /**
     * Search crops
     */
    PagedResponse<CropResponse> searchCrops(String searchTerm, Pageable pageable);

    /**
     * Filter crops
     */
    PagedResponse<CropResponse> filterCrops(CropFilterRequest filterRequest, Pageable pageable);

    /**
     * Get featured crops
     */
    List<CropResponse> getFeaturedCrops();

    /**
     * Get popular crops
     */
    List<CropResponse> getPopularCrops(Integer limit);

    /**
     * Get current season crops
     */
    List<CropResponse> getCurrentSeasonCrops();

    /**
     * Get crops for region
     */
    List<CropResponse> getCropsForRegion(String region, CropSeason season);

    /**
     * Get crops by growth period
     */
    List<CropResponse> getCropsByGrowthPeriod(Integer minDays, Integer maxDays);

    /**
     * Mark crop as featured
     */
    ApiResponse markAsFeatured(Long cropId);

    /**
     * Remove from featured
     */
    ApiResponse removeFromFeatured(Long cropId);

    /**
     * Update popularity score
     */
    ApiResponse updatePopularityScore(Long cropId, Integer increment);

    /**
     * Get crop statistics
     */
    CropStatsResponse getCropStatistics();

    /**
     * Get crops count by category
     */
    Object getCropsCountByCategory();

    /**
     * Get crops count by season
     */
    Object getCropsCountBySeason();

    /**
     * Get crop recommendations
     */
    List<CropResponse> getCropRecommendations(String region, CropSeason season, WaterRequirement waterAvailability);

    /**
     * Get related crops
     */
    List<CropResponse> getRelatedCrops(Long cropId);

    /**
     * Get crop analytics
     */
    Object getCropAnalytics(Long cropId);

    /**
     * Bulk update crop status
     */
    ApiResponse bulkUpdateCropStatus(List<Long> cropIds, boolean isActive);

    /**
     * Get crops used in polls
     */
    List<CropResponse> getCropsUsedInPolls();

    /**
     * Get most voted crops
     */
    List<CropResponse> getMostVotedCrops(Integer limit);

    /**
     * Get all crop entities for internal use
     */
    List<Crop> getAllCropEntities();
}
