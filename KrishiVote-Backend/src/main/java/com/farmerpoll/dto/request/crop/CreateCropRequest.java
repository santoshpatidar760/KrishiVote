package com.farmerpoll.dto.request.crop;

import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Positive;

public class CreateCropRequest {

    @NotBlank(message = "Crop name is required")
    @Size(min = 2, max = 100, message = "Crop name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Scientific name is required")
    @Size(min = 2, max = 150, message = "Scientific name must be between 2 and 150 characters")
    private String scientificName;

    @NotNull(message = "Category is required")
    private CropCategory category;

    @NotNull(message = "Season is required")
    private CropSeason season;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Water requirement is required")
    private WaterRequirement waterRequirement;

    @NotNull(message = "Growth period is required")
    @Positive(message = "Growth period must be positive")
    private Integer growthPeriodDays;

    @Size(max = 200, message = "Soil type cannot exceed 200 characters")
    private String soilType;

    @Size(max = 300, message = "Climate conditions cannot exceed 300 characters")
    private String climateConditions;

    private Double plantingDepthCm;

    private Double spacingCm;

    @Size(max = 500, message = "Fertilizer requirements cannot exceed 500 characters")
    private String fertilizerRequirements;

    @Size(max = 1000, message = "Pest diseases cannot exceed 1000 characters")
    private String pestDiseases;

    @Size(max = 1000, message = "Harvesting tips cannot exceed 1000 characters")
    private String harvestingTips;

    @Size(max = 500, message = "Storage instructions cannot exceed 500 characters")
    private String storageInstructions;

    @Size(max = 100, message = "Market demand cannot exceed 100 characters")
    private String marketDemand;

    private Double averageYieldPerHectare;

    private String imageUrl;

    private Boolean isActive = true;

    private Boolean isFeatured = false;

    // Constructors
    public CreateCropRequest() {}

    // Getters and Setters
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }
}
