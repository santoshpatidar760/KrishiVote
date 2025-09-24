package com.farmerpoll.dto.response.crop;

import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CropResponse {

    private Long id;
    private String name;
    private String scientificName;
    private CropCategory category;
    private CropSeason season;
    private String description;
    private WaterRequirement waterRequirement;
    private Integer growthPeriodDays;
    private String soilType;
    private String climateConditions;
    private Double plantingDepthCm;
    private Double spacingCm;
    private String fertilizerRequirements;
    private String pestDiseases;
    private String harvestingTips;
    private String storageInstructions;
    private String marketDemand;
    private Double averageYieldPerHectare;
    private String imageUrl;
    private boolean isActive;
    private boolean isFeatured;
    private Integer popularityScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private CropStatsInfo stats;

    // Inner class for crop statistics
    public static class CropStatsInfo {
        private Long pollsCount;
        private Long votesCount;
        private Double averageRating;
        private Long farmersGrowing;
        private String popularityTrend;

        // Constructors
        public CropStatsInfo() {}

        // Getters and Setters
        public Long getPollsCount() {
            return pollsCount;
        }

        public void setPollsCount(Long pollsCount) {
            this.pollsCount = pollsCount;
        }

        public Long getVotesCount() {
            return votesCount;
        }

        public void setVotesCount(Long votesCount) {
            this.votesCount = votesCount;
        }

        public Double getAverageRating() {
            return averageRating;
        }

        public void setAverageRating(Double averageRating) {
            this.averageRating = averageRating;
        }

        public Long getFarmersGrowing() {
            return farmersGrowing;
        }

        public void setFarmersGrowing(Long farmersGrowing) {
            this.farmersGrowing = farmersGrowing;
        }

        public String getPopularityTrend() {
            return popularityTrend;
        }

        public void setPopularityTrend(String popularityTrend) {
            this.popularityTrend = popularityTrend;
        }
    }

    // Constructors
    public CropResponse() {}

    // Helper methods
    public boolean isCereal() {
        return CropCategory.CEREALS.equals(this.category);
    }

    public boolean isKharifCrop() {
        return CropSeason.KHARIF.equals(this.season);
    }

    public boolean requiresHighWater() {
        return WaterRequirement.HIGH.equals(this.waterRequirement) ||
                WaterRequirement.VERY_HIGH.equals(this.waterRequirement);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getScientificName() {
        return scientificName;
    }

    public void setScientificName(String scientificName) {
        this.scientificName = scientificName;
    }

    public CropCategory getCategory() {
        return category;
    }

    public void setCategory(CropCategory category) {
        this.category = category;
    }

    public CropSeason getSeason() {
        return season;
    }

    public void setSeason(CropSeason season) {
        this.season = season;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public WaterRequirement getWaterRequirement() {
        return waterRequirement;
    }

    public void setWaterRequirement(WaterRequirement waterRequirement) {
        this.waterRequirement = waterRequirement;
    }

    public Integer getGrowthPeriodDays() {
        return growthPeriodDays;
    }

    public void setGrowthPeriodDays(Integer growthPeriodDays) {
        this.growthPeriodDays = growthPeriodDays;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getClimateConditions() {
        return climateConditions;
    }

    public void setClimateConditions(String climateConditions) {
        this.climateConditions = climateConditions;
    }

    public Double getPlantingDepthCm() {
        return plantingDepthCm;
    }

    public void setPlantingDepthCm(Double plantingDepthCm) {
        this.plantingDepthCm = plantingDepthCm;
    }

    public Double getSpacingCm() {
        return spacingCm;
    }

    public void setSpacingCm(Double spacingCm) {
        this.spacingCm = spacingCm;
    }

    public String getFertilizerRequirements() {
        return fertilizerRequirements;
    }

    public void setFertilizerRequirements(String fertilizerRequirements) {
        this.fertilizerRequirements = fertilizerRequirements;
    }

    public String getPestDiseases() {
        return pestDiseases;
    }

    public void setPestDiseases(String pestDiseases) {
        this.pestDiseases = pestDiseases;
    }

    public String getHarvestingTips() {
        return harvestingTips;
    }

    public void setHarvestingTips(String harvestingTips) {
        this.harvestingTips = harvestingTips;
    }

    public String getStorageInstructions() {
        return storageInstructions;
    }

    public void setStorageInstructions(String storageInstructions) {
        this.storageInstructions = storageInstructions;
    }

    public String getMarketDemand() {
        return marketDemand;
    }

    public void setMarketDemand(String marketDemand) {
        this.marketDemand = marketDemand;
    }

    public Double getAverageYieldPerHectare() {
        return averageYieldPerHectare;
    }

    public void setAverageYieldPerHectare(Double averageYieldPerHectare) {
        this.averageYieldPerHectare = averageYieldPerHectare;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public Integer getPopularityScore() {
        return popularityScore;
    }

    public void setPopularityScore(Integer popularityScore) {
        this.popularityScore = popularityScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public CropStatsInfo getStats() {
        return stats;
    }

    public void setStats(CropStatsInfo stats) {
        this.stats = stats;
    }
}
