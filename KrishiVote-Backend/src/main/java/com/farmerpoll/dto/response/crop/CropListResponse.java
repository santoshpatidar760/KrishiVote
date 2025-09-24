package com.farmerpoll.dto.response.crop;

import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;

public class CropListResponse {

    private Long id;
    private String name;
    private String scientificName;
    private CropCategory category;
    private CropSeason season;
    private WaterRequirement waterRequirement;
    private Integer growthPeriodDays;
    private String imageUrl;
    private boolean isActive;
    private boolean isFeatured;
    private Integer popularityScore;

    // Constructors
    public CropListResponse() {}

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
}
