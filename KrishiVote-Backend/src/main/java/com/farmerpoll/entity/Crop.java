package com.farmerpoll.entity;

import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "crops")
public class Crop extends BaseEntity {

    @NotBlank(message = "Crop name is required")
    @Size(min = 2, max = 100, message = "Crop name must be between 2 and 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Scientific name is required")
    @Size(min = 2, max = 150, message = "Scientific name must be between 2 and 150 characters")
    @Column(name = "scientific_name", nullable = false, length = 150)
    private String scientificName;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 30)
    private CropCategory category;

    @NotNull(message = "Season is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "season", nullable = false, length = 20)
    private CropSeason season;

    @Column(name = "description", length = 1000)
    private String description;

    @NotNull(message = "Water requirement is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "water_requirement", nullable = false, length = 20)
    private WaterRequirement waterRequirement;

    @Column(name = "growth_period_days", nullable = false)
    private Integer growthPeriodDays;

    @Column(name = "soil_type", length = 200)
    private String soilType;

    @Column(name = "climate_conditions", length = 300)
    private String climateConditions;

    @Column(name = "planting_depth_cm")
    private Double plantingDepthCm;

    @Column(name = "spacing_cm")
    private Double spacingCm;

    @Column(name = "fertilizer_requirements", length = 500)
    private String fertilizerRequirements;

    @Column(name = "pest_diseases", length = 1000)
    private String pestDiseases;

    @Column(name = "harvesting_tips", length = 1000)
    private String harvestingTips;

    @Column(name = "storage_instructions", length = 500)
    private String storageInstructions;

    @Column(name = "market_demand", length = 100)
    private String marketDemand;

    @Column(name = "average_yield_per_hectare")
    private Double averageYieldPerHectare;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "popularity_score", nullable = false)
    private Integer popularityScore = 0;

    // Relationships
    @OneToMany(mappedBy = "crop", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PollOption> pollOptions = new ArrayList<>();

    // Constructors
    public Crop() {}

    public Crop(String name, String scientificName, CropCategory category, CropSeason season, WaterRequirement waterRequirement, Integer growthPeriodDays) {
        this.name = name;
        this.scientificName = scientificName;
        this.category = category;
        this.season = season;
        this.waterRequirement = waterRequirement;
        this.growthPeriodDays = growthPeriodDays;
    }

    // Helper Methods
    public boolean isCereal() {
        return CropCategory.CEREALS.equals(this.category);
    }

    public boolean isVegetable() {
        return CropCategory.VEGETABLES.equals(this.category);
    }

    public boolean isFruit() {
        return CropCategory.FRUITS.equals(this.category);
    }

    public boolean isKharif() {
        return CropSeason.KHARIF.equals(this.season);
    }

    public boolean isRabi() {
        return CropSeason.RABI.equals(this.season);
    }

    public boolean isZaid() {
        return CropSeason.ZAID.equals(this.season);
    }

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

    public Integer getPopularityScore() {
        return popularityScore;
    }

    public void setPopularityScore(Integer popularityScore) {
        this.popularityScore = popularityScore;
    }

    public List<PollOption> getPollOptions() {
        return pollOptions;
    }

    public void setPollOptions(List<PollOption> pollOptions) {
        this.pollOptions = pollOptions;
    }
}
