package com.farmerpoll.service.impl;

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
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.repository.CropRepository;
import com.farmerpoll.repository.PollOptionRepository;
import com.farmerpoll.service.interfaces.CropService;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.mapper.CropMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Service
@Transactional
public class CropServiceImpl implements CropService {

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private CropMapper cropMapper;

    @Override
    public CropResponse createCrop(CreateCropRequest request) {
        // Validate crop name uniqueness
        if (cropRepository.existsByName(request.getName())) {
            throw new BadRequestException("Crop with name '" + request.getName() + "' already exists");
        }

        // Validate scientific name uniqueness
        if (cropRepository.existsByScientificName(request.getScientificName())) {
            throw new BadRequestException("Crop with scientific name '" + request.getScientificName() + "' already exists");
        }

        // Create new crop
        Crop crop = new Crop();
        crop.setName(request.getName());
        crop.setScientificName(request.getScientificName());
        crop.setCategory(request.getCategory());
        crop.setSeason(request.getSeason());
        crop.setDescription(request.getDescription());
        crop.setWaterRequirement(request.getWaterRequirement());
        crop.setGrowthPeriodDays(request.getGrowthPeriodDays());
        crop.setSoilType(request.getSoilType());
        crop.setClimateConditions(request.getClimateConditions());
        crop.setPlantingDepthCm(request.getPlantingDepthCm());
        crop.setSpacingCm(request.getSpacingCm());
        crop.setFertilizerRequirements(request.getFertilizerRequirements());
        crop.setPestDiseases(request.getPestDiseases());
        crop.setHarvestingTips(request.getHarvestingTips());
        crop.setStorageInstructions(request.getStorageInstructions());
        crop.setMarketDemand(request.getMarketDemand());
        crop.setAverageYieldPerHectare(request.getAverageYieldPerHectare());
        crop.setImageUrl(request.getImageUrl());
        crop.setIsActive(request.getIsActive());
        crop.setIsFeatured(request.getIsFeatured());
        crop.setPopularityScore(0);
        crop.setCreatedAt(LocalDateTime.now());
        crop.setUpdatedAt(LocalDateTime.now());

        // Save crop
        crop = cropRepository.save(crop);

        return cropMapper.toCropResponse(crop);
    }

    @Override
    public CropResponse getCropById(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        // Increment popularity score for views
        incrementPopularityScore(crop, 1);

        return cropMapper.toCropResponse(crop);
    }

    @Override
    public CropResponse getCropByName(String cropName) {
        Crop crop = cropRepository.findByName(cropName)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with name: " + cropName));

        return cropMapper.toCropResponse(crop);
    }

    @Override
    public CropResponse updateCrop(Long cropId, UpdateCropRequest request) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        // Validate name uniqueness if changed
        if (request.getName() != null && !request.getName().equals(crop.getName())) {
            if (cropRepository.existsByName(request.getName())) {
                throw new BadRequestException("Crop with name '" + request.getName() + "' already exists");
            }
            crop.setName(request.getName());
        }

        // Validate scientific name uniqueness if changed
        if (request.getScientificName() != null && !request.getScientificName().equals(crop.getScientificName())) {
            if (cropRepository.existsByScientificName(request.getScientificName())) {
                throw new BadRequestException("Crop with scientific name '" + request.getScientificName() + "' already exists");
            }
            crop.setScientificName(request.getScientificName());
        }

        // Update fields
        if (request.getCategory() != null) {
            crop.setCategory(request.getCategory());
        }
        if (request.getSeason() != null) {
            crop.setSeason(request.getSeason());
        }
        if (request.getDescription() != null) {
            crop.setDescription(request.getDescription());
        }
        if (request.getWaterRequirement() != null) {
            crop.setWaterRequirement(request.getWaterRequirement());
        }
        if (request.getGrowthPeriodDays() != null) {
            crop.setGrowthPeriodDays(request.getGrowthPeriodDays());
        }
        if (request.getSoilType() != null) {
            crop.setSoilType(request.getSoilType());
        }
        if (request.getClimateConditions() != null) {
            crop.setClimateConditions(request.getClimateConditions());
        }
        if (request.getPlantingDepthCm() != null) {
            crop.setPlantingDepthCm(request.getPlantingDepthCm());
        }
        if (request.getSpacingCm() != null) {
            crop.setSpacingCm(request.getSpacingCm());
        }
        if (request.getFertilizerRequirements() != null) {
            crop.setFertilizerRequirements(request.getFertilizerRequirements());
        }
        if (request.getPestDiseases() != null) {
            crop.setPestDiseases(request.getPestDiseases());
        }
        if (request.getHarvestingTips() != null) {
            crop.setHarvestingTips(request.getHarvestingTips());
        }
        if (request.getStorageInstructions() != null) {
            crop.setStorageInstructions(request.getStorageInstructions());
        }
        if (request.getMarketDemand() != null) {
            crop.setMarketDemand(request.getMarketDemand());
        }
        if (request.getAverageYieldPerHectare() != null) {
            crop.setAverageYieldPerHectare(request.getAverageYieldPerHectare());
        }
        if (request.getImageUrl() != null) {
            crop.setImageUrl(request.getImageUrl());
        }
        if (request.getIsActive() != null) {
            crop.setIsActive(request.getIsActive());
        }
        if (request.getIsFeatured() != null) {
            crop.setIsFeatured(request.getIsFeatured());
        }

        crop.setUpdatedAt(LocalDateTime.now());
        crop = cropRepository.save(crop);

        return cropMapper.toCropResponse(crop);
    }

    @Override
    public CropResponse uploadCropImage(Long cropId, MultipartFile imageFile) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        // Upload image
        var fileResponse = fileStorageService.uploadCropImage(imageFile, cropId, 1L); // System user

        // Update crop image URL
        crop.setImageUrl(fileResponse.getFileUrl());
        crop.setUpdatedAt(LocalDateTime.now());
        crop = cropRepository.save(crop);

        return cropMapper.toCropResponse(crop);
    }

    @Override
    public ApiResponse deleteCrop(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        // Check if crop is used in any poll options
        long usageCount = pollOptionRepository.countByCrop(crop);
        if (usageCount > 0) {
            throw new BadRequestException("Cannot delete crop. It is used in " + usageCount + " poll option(s). Deactivate instead.");
        }

        // Hard delete since no references
        cropRepository.delete(crop);

        return ApiResponse.success("Crop deleted successfully");
    }

    @Override
    public ApiResponse activateCrop(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        crop.setIsActive(true);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);

        return ApiResponse.success("Crop activated successfully");
    }

    @Override
    public ApiResponse deactivateCrop(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        crop.setIsActive(false);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);

        return ApiResponse.success("Crop deactivated successfully");
    }

    @Override
    public PagedResponse<CropResponse> getAllActiveCrops(Pageable pageable) {
        Page<Crop> crops = cropRepository.findByIsActive(true, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> getAllCrops(Pageable pageable) {
        Page<Crop> crops = cropRepository.findAll(pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> getCropsByCategory(CropCategory category, Pageable pageable) {
        Page<Crop> crops = cropRepository.findByCategoryAndIsActiveTrue(category, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> getCropsBySeason(CropSeason season, Pageable pageable) {
        Page<Crop> crops = cropRepository.findBySeasonAndIsActiveTrue(season, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> getCropsByWaterRequirement(WaterRequirement waterRequirement, Pageable pageable) {
        Page<Crop> crops = cropRepository.findByWaterRequirementAndIsActiveTrue(waterRequirement, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> searchCrops(String searchTerm, Pageable pageable) {
        Page<Crop> crops = cropRepository.findBySearchTerm(searchTerm, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public PagedResponse<CropResponse> filterCrops(CropFilterRequest filterRequest, Pageable pageable) {
        Specification<Crop> spec = createCropFilterSpecification(filterRequest);
        Page<Crop> crops = cropRepository.findAll(spec, pageable);
        return mapToCropPagedResponse(crops);
    }

    @Override
    public List<CropResponse> getFeaturedCrops() {
        List<Crop> crops = cropRepository.findByIsFeaturedTrueAndIsActiveTrue();
        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getPopularCrops(Integer limit) {
        List<Crop> crops = cropRepository.findTop10ByIsActiveTrueOrderByPopularityScoreDesc();
        if (limit != null && limit < crops.size()) {
            crops = crops.subList(0, limit);
        }
        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getCurrentSeasonCrops() {
        CropSeason currentSeason = CropSeason.getCurrentSeason();
        List<Crop> crops = cropRepository.findBySeasonAndIsActiveTrue(currentSeason);
        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getCropsForRegion(String region, CropSeason season) {
        // For now, use season-based filtering.
        // In future, can add region-specific crop recommendations
        List<Crop> crops = cropRepository.findBySeasonAndIsActiveTrue(season);

        // Filter based on region-specific criteria (simplified)
        crops = crops.stream()
                .filter(crop -> isSuitableForRegion(crop, region))
                .collect(Collectors.toList());

        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getCropsByGrowthPeriod(Integer minDays, Integer maxDays) {
        List<Crop> crops = cropRepository.findByGrowthPeriodDaysBetweenAndIsActiveTrue(minDays, maxDays);
        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApiResponse markAsFeatured(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        crop.setIsFeatured(true);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);

        return ApiResponse.success("Crop marked as featured successfully");
    }

    @Override
    public ApiResponse removeFromFeatured(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        crop.setIsFeatured(false);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);

        return ApiResponse.success("Crop removed from featured successfully");
    }

    @Override
    public ApiResponse updatePopularityScore(Long cropId, Integer increment) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        int newScore = Math.max(0, crop.getPopularityScore() + increment);
        crop.setPopularityScore(newScore);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);

        return ApiResponse.success("Popularity score updated to " + newScore);
    }

    @Override
    public CropStatsResponse getCropStatistics() {
        CropStatsResponse stats = new CropStatsResponse();

        // Basic counts
        stats.setTotalCrops(cropRepository.count());
        stats.setActiveCrops(cropRepository.countByIsActive(true));
        stats.setFeaturedCrops((long) cropRepository.findByIsFeaturedTrueAndIsActiveTrue().size());

        // Crops by category
        List<Object[]> categoryCounts = cropRepository.countActiveCropsByCategory();
        Map<String, Long> cropsByCategory = categoryCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setCropsByCategory(cropsByCategory);

        // Crops by season
        List<Object[]> seasonCounts = cropRepository.countActiveCropsBySeason();
        Map<String, Long> cropsBySeason = seasonCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setCropsBySeason(cropsBySeason);

        // Crops by water requirement
        List<Object[]> waterCounts = cropRepository.countActiveCropsByWaterRequirement();
        Map<String, Long> cropsByWaterReq = waterCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setCropsByWaterRequirement(cropsByWaterReq);

        // Average metrics
        stats.setAverageGrowthPeriod(cropRepository.getAverageGrowthPeriod());
        stats.setAveragePopularityScore(cropRepository.getAveragePopularityScore());

        // Popular crops
        List<Crop> popularCrops = cropRepository.findTop10ByIsActiveTrueOrderByPopularityScoreDesc();
        if (!popularCrops.isEmpty()) {
            stats.setMostPopularCrop(popularCrops.get(0).getName());
        }

        // Most voted crop
        List<Crop> votedCrops = cropRepository.findCropsWithMinimumPolls(1L);
        if (!votedCrops.isEmpty()) {
            stats.setMostVotedCrop(votedCrops.get(0).getName());
        }

        // Time-based statistics
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        stats.setCropsAddedThisMonth(cropRepository.countByCreatedAtAfter(thisMonth));

        // Trends and recommendations
        Map<String, Long> trends = calculateCropTrends();
        stats.setCropTrends(trends);

        String seasonalRec = getSeasonalRecommendation();
        stats.setSeasonalRecommendation(seasonalRec);

        return stats;
    }

    @Override
    public Object getCropsCountByCategory() {
        return cropRepository.countActiveCropsByCategory();
    }

    @Override
    public Object getCropsCountBySeason() {
        return cropRepository.countActiveCropsBySeason();
    }

    @Override
    public List<CropResponse> getCropRecommendations(String region, CropSeason season, WaterRequirement waterAvailability) {
        // Build criteria-based recommendations
        List<Crop> recommendedCrops = new ArrayList<>();

        // Primary recommendation based on season and water requirement
        List<Crop> seasonalCrops = cropRepository.findBySuitableCriteriaAndIsActiveTrue(season, waterAvailability);

        // Filter by region suitability
        for (Crop crop : seasonalCrops) {
            if (isSuitableForRegion(crop, region)) {
                recommendedCrops.add(crop);
            }
        }

        // Sort by popularity score
        recommendedCrops.sort((c1, c2) -> c2.getPopularityScore().compareTo(c1.getPopularityScore()));

        // Limit to top 10 recommendations
        if (recommendedCrops.size() > 10) {
            recommendedCrops = recommendedCrops.subList(0, 10);
        }

        return recommendedCrops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getRelatedCrops(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        // Find crops with same category, season, or water requirement
        List<Crop> relatedCrops = new ArrayList<>();

        // Same category crops
        List<Crop> categoryCrops = cropRepository.findByCategoryAndIsActiveTrueAndIdNot(crop.getCategory(), cropId);
        relatedCrops.addAll(categoryCrops.subList(0, Math.min(3, categoryCrops.size())));

        // Same season crops (if not already included)
        List<Crop> seasonCrops = cropRepository.findBySeasonAndIsActiveTrueAndIdNot(crop.getSeason(), cropId);
        for (Crop seasonCrop : seasonCrops) {
            if (relatedCrops.size() < 6 && !relatedCrops.contains(seasonCrop)) {
                relatedCrops.add(seasonCrop);
            }
        }

        // Same water requirement crops (if not already included)
        List<Crop> waterCrops = cropRepository.findByWaterRequirementAndIsActiveTrueAndIdNot(crop.getWaterRequirement(), cropId);
        for (Crop waterCrop : waterCrops) {
            if (relatedCrops.size() < 8 && !relatedCrops.contains(waterCrop)) {
                relatedCrops.add(waterCrop);
            }
        }

        return relatedCrops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Object getCropAnalytics(Long cropId) {
        Crop crop = cropRepository.findById(cropId)
                .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + cropId));

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("cropId", cropId);
        analytics.put("cropName", crop.getName());
        analytics.put("popularityScore", crop.getPopularityScore());
        analytics.put("category", crop.getCategory());
        analytics.put("season", crop.getSeason());
        analytics.put("waterRequirement", crop.getWaterRequirement());
        analytics.put("growthPeriod", crop.getGrowthPeriodDays());
        analytics.put("isFeatured", crop.getIsFeatured());
        analytics.put("isActive", crop.getIsActive());

        // Usage in polls
        Long pollUsage = pollOptionRepository.countByCrop(crop);
        analytics.put("usedInPolls", pollUsage);

        // Vote statistics (if used in polls)
        if (pollUsage > 0) {
            Long totalVotes = pollOptionRepository.getTotalVotesForCrop(crop);
            analytics.put("totalVotesReceived", totalVotes);

            Double winRate = pollOptionRepository.getWinRateForCrop(crop);
            analytics.put("winRate", winRate);
        }

        // Trends
        analytics.put("popularityTrend", calculatePopularityTrend(crop));
        analytics.put("seasonalRelevance", calculateSeasonalRelevance(crop));

        return analytics;
    }

    @Override
    public ApiResponse bulkUpdateCropStatus(List<Long> cropIds, boolean isActive) {
        int updatedCount = 0;
        for (Long cropId : cropIds) {
            try {
                Optional<Crop> cropOpt = cropRepository.findById(cropId);
                if (cropOpt.isPresent()) {
                    Crop crop = cropOpt.get();
                    crop.setIsActive(isActive);
                    crop.setUpdatedAt(LocalDateTime.now());
                    cropRepository.save(crop);
                    updatedCount++;
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        return ApiResponse.success("Updated " + updatedCount + " crops successfully");
    }

    @Override
    public List<CropResponse> getCropsUsedInPolls() {
        List<Crop> crops = cropRepository.findCropsWithMinimumPolls(1L);
        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CropResponse> getMostVotedCrops(Integer limit) {
        List<Crop> crops = cropRepository.findCropsWithMinimumPolls(1L);

        // Sort by total votes received (this would need additional query logic)
        crops = crops.stream()
                .sorted((c1, c2) -> getTotalVotesForCrop(c2).compareTo(getTotalVotesForCrop(c1)))
                .collect(Collectors.toList());

        if (limit != null && limit < crops.size()) {
            crops = crops.subList(0, limit);
        }

        return crops.stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<Crop> getAllCropEntities() {
        return cropRepository.findByIsActiveTrue();
    }

    // Private helper methods
    private void incrementPopularityScore(Crop crop, Integer increment) {
        crop.setPopularityScore(crop.getPopularityScore() + increment);
        crop.setUpdatedAt(LocalDateTime.now());
        cropRepository.save(crop);
    }

    private boolean isSuitableForRegion(Crop crop, String region) {
        // Simplified region suitability logic
        // In real implementation, this would consider climate, soil type, etc.

        if (region == null || region.trim().isEmpty()) {
            return true;
        }

        // Basic climate-based filtering
        String regionLower = region.toLowerCase();

        // Hot regions
        if (regionLower.contains("rajasthan") || regionLower.contains("gujarat") || regionLower.contains("maharashtra")) {
            return crop.getWaterRequirement() == WaterRequirement.LOW ||
                    crop.getWaterRequirement() == WaterRequirement.MODERATE;
        }

        // Cold regions
        if (regionLower.contains("kashmir") || regionLower.contains("himachal") || regionLower.contains("uttarakhand")) {
            return crop.getSeason() == CropSeason.RABI || crop.getSeason() == CropSeason.ALL_SEASON;
        }

        // Coastal regions
        if (regionLower.contains("kerala") || regionLower.contains("goa") || regionLower.contains("karnataka")) {
            return crop.getWaterRequirement() == WaterRequirement.HIGH ||
                    crop.getWaterRequirement() == WaterRequirement.VERY_HIGH;
        }

        return true; // Default to suitable
    }

    private PagedResponse<CropResponse> mapToCropPagedResponse(Page<Crop> crops) {
        List<CropResponse> cropResponses = crops.getContent()
                .stream()
                .map(cropMapper::toCropResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(cropResponses, crops.getNumber(), crops.getSize(), crops.getTotalElements());
    }

    private Specification<Crop> createCropFilterSpecification(CropFilterRequest filterRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Active filter (default to active only)
            if (filterRequest.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), filterRequest.getIsActive()));
            } else {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), true));
            }

            // Categories filter
            if (filterRequest.getCategories() != null && !filterRequest.getCategories().isEmpty()) {
                predicates.add(root.get("category").in(filterRequest.getCategories()));
            }

            // Seasons filter
            if (filterRequest.getSeasons() != null && !filterRequest.getSeasons().isEmpty()) {
                predicates.add(root.get("season").in(filterRequest.getSeasons()));
            }

            // Water requirements filter
            if (filterRequest.getWaterRequirements() != null && !filterRequest.getWaterRequirements().isEmpty()) {
                predicates.add(root.get("waterRequirement").in(filterRequest.getWaterRequirements()));
            }

            // Featured filter
            if (filterRequest.getIsFeatured() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isFeatured"), filterRequest.getIsFeatured()));
            }

            // Growth period filter
            if (filterRequest.getMinGrowthPeriod() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("growthPeriodDays"), filterRequest.getMinGrowthPeriod()));
            }
            if (filterRequest.getMaxGrowthPeriod() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("growthPeriodDays"), filterRequest.getMaxGrowthPeriod()));
            }

            // Soil type filter
            if (filterRequest.getSoilType() != null && !filterRequest.getSoilType().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("soilType")),
                        "%" + filterRequest.getSoilType().toLowerCase() + "%"));
            }

            // Search term filter
            if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
                String searchPattern = "%" + filterRequest.getSearchTerm().toLowerCase() + "%";
                Predicate nameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate scientificNameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("scientificName")), searchPattern);
                Predicate descriptionMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);

                predicates.add(criteriaBuilder.or(nameMatch, scientificNameMatch, descriptionMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Map<String, Long> calculateCropTrends() {
        Map<String, Long> trends = new HashMap<>();

        // Calculate trends based on recent poll usage, votes, etc.
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);

        // Trending categories
        for (CropCategory category : CropCategory.values()) {
            Long recentUsage = cropRepository.countRecentUsageByCategory(category, lastMonth);
            trends.put(category.name(), recentUsage);
        }

        return trends;
    }

    private String getSeasonalRecommendation() {
        CropSeason currentSeason = CropSeason.getCurrentSeason();
        List<Crop> seasonalCrops = cropRepository.findBySeasonAndIsActiveTrue(currentSeason);

        if (!seasonalCrops.isEmpty()) {
            // Find most popular crop in current season
            Crop topCrop = seasonalCrops.stream()
                    .max((c1, c2) -> c1.getPopularityScore().compareTo(c2.getPopularityScore()))
                    .orElse(seasonalCrops.get(0));

            return "For " + currentSeason.getDisplayName() + " season, consider growing " +
                    topCrop.getName() + " which is highly popular among farmers.";
        }

        return "Explore various crop options suitable for the current season.";
    }

    private String calculatePopularityTrend(Crop crop) {
        // Simplified trend calculation
        Integer score = crop.getPopularityScore();
        if (score > 100) return "Rising";
        if (score > 50) return "Stable";
        if (score > 0) return "Growing";
        return "New";
    }

    private Double calculateSeasonalRelevance(Crop crop) {
        CropSeason currentSeason = CropSeason.getCurrentSeason();
        if (crop.getSeason() == currentSeason || crop.getSeason() == CropSeason.ALL_SEASON) {
            return 1.0;
        } else if (crop.getSeason() == CropSeason.PERENNIAL) {
            return 0.8;
        } else {
            return 0.3;
        }
    }

    private Long getTotalVotesForCrop(Crop crop) {
        // This would need additional repository method
        return pollOptionRepository.getTotalVotesForCrop(crop);
    }
}
