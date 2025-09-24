package com.farmerpoll.controller;

import com.farmerpoll.dto.request.crop.CreateCropRequest;
import com.farmerpoll.dto.request.crop.UpdateCropRequest;
import com.farmerpoll.dto.request.crop.CropFilterRequest;
import com.farmerpoll.dto.response.crop.CropResponse;
import com.farmerpoll.dto.response.crop.CropListResponse;
import com.farmerpoll.dto.response.crop.CropStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;
import com.farmerpoll.service.interfaces.CropService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/crops")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class CropController {

    @Autowired
    private CropService cropService;

    /**
     * Create a new crop (Admin only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> createCrop(@Valid @RequestBody CreateCropRequest request) {

        CropResponse response = cropService.createCrop(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Crop created successfully", response));
    }

    /**
     * Get crop by ID
     */
    @GetMapping("/{cropId}")
    public ResponseEntity<ApiResponse> getCropById(@PathVariable Long cropId) {

        CropResponse response = cropService.getCropById(cropId);

        return ResponseEntity.ok(ApiResponse.success("Crop retrieved successfully", response));
    }

    /**
     * Get crop by name
     */
    @GetMapping("/name/{cropName}")
    public ResponseEntity<ApiResponse> getCropByName(@PathVariable String cropName) {

        CropResponse response = cropService.getCropByName(cropName);

        return ResponseEntity.ok(ApiResponse.success("Crop retrieved successfully", response));
    }

    /**
     * Update crop (Admin only)
     */
    @PutMapping("/{cropId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> updateCrop(
            @PathVariable Long cropId,
            @Valid @RequestBody UpdateCropRequest request) {

        CropResponse response = cropService.updateCrop(cropId, request);

        return ResponseEntity.ok(ApiResponse.success("Crop updated successfully", response));
    }

    /**
     * Upload crop image (Admin only)
     */
    @PostMapping("/{cropId}/image")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> uploadCropImage(
            @PathVariable Long cropId,
            @RequestParam("image") MultipartFile imageFile,
            @CurrentUser CustomUserPrincipal currentUser) {

        CropResponse response = cropService.uploadCropImage(cropId, imageFile, currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Crop image uploaded successfully", response));
    }

    /**
     * Delete crop (Admin only)
     */
    @DeleteMapping("/{cropId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteCrop(@PathVariable Long cropId) {

        ApiResponse response = cropService.deleteCrop(cropId);

        return ResponseEntity.ok(response);
    }

    /**
     * Activate crop (Admin only)
     */
    @PostMapping("/{cropId}/activate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> activateCrop(@PathVariable Long cropId) {

        ApiResponse response = cropService.activateCrop(cropId);

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate crop (Admin only)
     */
    @PostMapping("/{cropId}/deactivate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> deactivateCrop(@PathVariable Long cropId) {

        ApiResponse response = cropService.deactivateCrop(cropId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active crops
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getActivecrops(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<CropResponse> response = cropService.getAllActiveCrops(pageable);

        return ResponseEntity.ok(ApiResponse.success("Active crops retrieved successfully", response));
    }

    /**
     * Get all crops (Admin only)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getAllCrops(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<CropResponse> response = cropService.getAllCrops(pageable);

        return ResponseEntity.ok(ApiResponse.success("All crops retrieved successfully", response));
    }

    /**
     * Get crops by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse> getCropsByCategory(
            @PathVariable CropCategory category,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        PagedResponse<CropResponse> response = cropService.getCropsByCategory(category, pageable);

        return ResponseEntity.ok(ApiResponse.success("Crops by category retrieved successfully", response));
    }

    /**
     * Get crops by season
     */
    @GetMapping("/season/{season}")
    public ResponseEntity<ApiResponse> getCropsBySeason(
            @PathVariable CropSeason season,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        PagedResponse<CropResponse> response = cropService.getCropsBySeason(season, pageable);

        return ResponseEntity.ok(ApiResponse.success("Crops by season retrieved successfully", response));
    }

    /**
     * Get crops by water requirement
     */
    @GetMapping("/water-requirement/{waterRequirement}")
    public ResponseEntity<ApiResponse> getCropsByWaterRequirement(
            @PathVariable WaterRequirement waterRequirement,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());

        PagedResponse<CropResponse> response = cropService.getCropsByWaterRequirement(waterRequirement, pageable);

        return ResponseEntity.ok(ApiResponse.success("Crops by water requirement retrieved successfully", response));
    }

    /**
     * Search crops
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchCrops(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("relevanceScore").descending());

        PagedResponse<CropResponse> response = cropService.searchCrops(query, pageable);

        return ResponseEntity.ok(ApiResponse.success("Crop search results retrieved successfully", response));
    }

    /**
     * Filter crops with advanced criteria
     */
    @PostMapping("/filter")
    public ResponseEntity<ApiResponse> filterCrops(
            @Valid @RequestBody CropFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<CropResponse> response = cropService.filterCrops(filterRequest, pageable);

        return ResponseEntity.ok(ApiResponse.success("Filtered crops retrieved successfully", response));
    }

    /**
     * Get featured crops
     */
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse> getFeaturedCrops() {

        List<CropResponse> response = cropService.getFeaturedCrops();

        return ResponseEntity.ok(ApiResponse.success("Featured crops retrieved successfully", response));
    }

    /**
     * Get popular crops
     */
    @GetMapping("/popular")
    public ResponseEntity<ApiResponse> getPopularCrops(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<CropResponse> response = cropService.getPopularCrops(limit);

        return ResponseEntity.ok(ApiResponse.success("Popular crops retrieved successfully", response));
    }

    /**
     * Get current season crops
     */
    @GetMapping("/current-season")
    public ResponseEntity<ApiResponse> getCurrentSeasonCrops() {

        List<CropResponse> response = cropService.getCurrentSeasonCrops();

        return ResponseEntity.ok(ApiResponse.success("Current season crops retrieved successfully", response));
    }

    /**
     * Get crops for specific region and season
     */
    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse> getCropsForRegion(
            @RequestParam @NotBlank String region,
            @RequestParam CropSeason season) {

        List<CropResponse> response = cropService.getCropsForRegion(region, season);

        return ResponseEntity.ok(ApiResponse.success("Regional crop recommendations retrieved successfully", response));
    }

    /**
     * Get crops by growth period
     */
    @GetMapping("/growth-period")
    public ResponseEntity<ApiResponse> getCropsByGrowthPeriod(
            @RequestParam Integer minDays,
            @RequestParam Integer maxDays) {

        List<CropResponse> response = cropService.getCropsByGrowthPeriod(minDays, maxDays);

        return ResponseEntity.ok(ApiResponse.success("Crops by growth period retrieved successfully", response));
    }

    /**
     * Mark crop as featured (Admin only)
     */
    @PostMapping("/{cropId}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAsFeatured(@PathVariable Long cropId) {

        ApiResponse response = cropService.markAsFeatured(cropId);

        return ResponseEntity.ok(response);
    }

    /**
     * Remove crop from featured (Admin only)
     */
    @DeleteMapping("/{cropId}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> removeFromFeatured(@PathVariable Long cropId) {

        ApiResponse response = cropService.removeFromFeatured(cropId);

        return ResponseEntity.ok(response);
    }

    /**
     * Update crop popularity score (Admin only)
     */
    @PostMapping("/{cropId}/popularity")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> updatePopularityScore(
            @PathVariable Long cropId,
            @RequestParam Integer increment) {

        ApiResponse response = cropService.updatePopularityScore(cropId, increment);

        return ResponseEntity.ok(response);
    }

    /**
     * Get crop statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getCropStatistics() {

        CropStatsResponse response = cropService.getCropStatistics();

        return ResponseEntity.ok(ApiResponse.success("Crop statistics retrieved successfully", response));
    }

    /**
     * Get crop count by category
     */
    @GetMapping("/statistics/category")
    public ResponseEntity<ApiResponse> getCropsCountByCategory() {

        Object response = cropService.getCropsCountByCategory();

        return ResponseEntity.ok(ApiResponse.success("Crops count by category retrieved successfully", response));
    }

    /**
     * Get crop count by season
     */
    @GetMapping("/statistics/season")
    public ResponseEntity<ApiResponse> getCropsCountBySeason() {

        Object response = cropService.getCropsCountBySeason();

        return ResponseEntity.ok(ApiResponse.success("Crops count by season retrieved successfully", response));
    }

    /**
     * Get crop recommendations based on user preferences
     */
    @GetMapping("/personalized-recommendations")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getPersonalizedRecommendations(
            @RequestParam @NotBlank String region,
            @RequestParam CropSeason season,
            @RequestParam WaterRequirement waterAvailability,
            @CurrentUser CustomUserPrincipal currentUser) {

        List<CropResponse> response = cropService.getCropRecommendations(region, season, waterAvailability);

        return ResponseEntity.ok(ApiResponse.success("Personalized crop recommendations retrieved successfully", response));
    }

    /**
     * Get related crops
     */
    @GetMapping("/{cropId}/related")
    public ResponseEntity<ApiResponse> getRelatedCrops(@PathVariable Long cropId) {

        List<CropResponse> response = cropService.getRelatedCrops(cropId);

        return ResponseEntity.ok(ApiResponse.success("Related crops retrieved successfully", response));
    }

    /**
     * Get crop analytics (Admin only)
     */
    @GetMapping("/{cropId}/analytics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getCropAnalytics(@PathVariable Long cropId) {

        Object response = cropService.getCropAnalytics(cropId);

        return ResponseEntity.ok(ApiResponse.success("Crop analytics retrieved successfully", response));
    }

    /**
     * Bulk update crop status (Admin only)
     */
    @PostMapping("/bulk-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkUpdateCropStatus(
            @RequestParam List<Long> cropIds,
            @RequestParam boolean isActive) {

        ApiResponse response = cropService.bulkUpdateCropStatus(cropIds, isActive);

        return ResponseEntity.ok(response);
    }

    /**
     * Get crops used in polls
     */
    @GetMapping("/used-in-polls")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getCropsUsedInPolls() {

        List<CropResponse> response = cropService.getCropsUsedInPolls();

        return ResponseEntity.ok(ApiResponse.success("Crops used in polls retrieved successfully", response));
    }

    /**
     * Get most voted crops
     */
    @GetMapping("/most-voted")
    public ResponseEntity<ApiResponse> getMostVotedCrops(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<CropResponse> response = cropService.getMostVotedCrops(limit);

        return ResponseEntity.ok(ApiResponse.success("Most voted crops retrieved successfully", response));
    }

    /**
     * Get crop categories
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse> getCropCategories() {

        CropCategory[] categories = CropCategory.values();

        Map<String, Object> response = new HashMap<>();
        response.put("categories", categories);
        response.put("count", categories.length);

        return ResponseEntity.ok(ApiResponse.success("Crop categories retrieved successfully", response));
    }

    /**
     * Get crop seasons
     */
    @GetMapping("/seasons")
    public ResponseEntity<ApiResponse> getCropSeasons() {

        CropSeason[] seasons = CropSeason.values();

        Map<String, Object> response = new HashMap<>();
        response.put("seasons", seasons);
        response.put("count", seasons.length);
        response.put("currentSeason", CropSeason.getCurrentSeason());

        return ResponseEntity.ok(ApiResponse.success("Crop seasons retrieved successfully", response));
    }

    /**
     * Get water requirements
     */
    @GetMapping("/water-requirements")
    public ResponseEntity<ApiResponse> getWaterRequirements() {

        WaterRequirement[] requirements = WaterRequirement.values();

        Map<String, Object> response = new HashMap<>();
        response.put("waterRequirements", requirements);
        response.put("count", requirements.length);

        return ResponseEntity.ok(ApiResponse.success("Water requirements retrieved successfully", response));
    }

    /**
     * Export crop data (Admin only)
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> exportCropData(
            @RequestParam(defaultValue = "json") String format) {

        Object response = cropService.exportCropData(format);

        return ResponseEntity.ok(ApiResponse.success("Crop data exported successfully", response));
    }

    /**
     * Import crop data (Admin only)
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> importCropData(
            @RequestParam("file") MultipartFile file) {

        // This would handle crop data import from CSV/JSON file
        Map<String, Object> result = new HashMap<>();
        result.put("fileName", file.getOriginalFilename());
        result.put("fileSize", file.getSize());
        result.put("status", "PROCESSED");
        result.put("importedCrops", 0);
        result.put("skippedCrops", 0);
        result.put("errors", new java.util.ArrayList<>());

        return ResponseEntity.ok(ApiResponse.success("Crop data import completed", result));
    }

    /**
     * Get crop suggestions for autocomplete
     */
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResponse> getCropSuggestions(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        // This would return crop name suggestions for autocomplete
        List<Map<String, Object>> suggestions = new java.util.ArrayList<>();

        return ResponseEntity.ok(ApiResponse.success("Crop suggestions retrieved successfully", suggestions));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "CropService");
        health.put("timestamp", java.time.LocalDateTime.now());
        health.put("totalCrops", cropService.getCropStatistics().getTotalCrops());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
