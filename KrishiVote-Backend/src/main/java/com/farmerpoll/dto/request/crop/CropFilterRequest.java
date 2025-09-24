package com.farmerpoll.dto.request.crop;

import com.farmerpoll.enums.CropCategory;
import com.farmerpoll.enums.CropSeason;
import com.farmerpoll.enums.WaterRequirement;

import java.util.List;

public class CropFilterRequest {

    private List<CropCategory> categories;

    private List<CropSeason> seasons;

    private List<WaterRequirement> waterRequirements;

    private Boolean isActive;

    private Boolean isFeatured;

    private Integer minGrowthPeriod;

    private Integer maxGrowthPeriod;

    private String searchTerm;

    private String soilType;

    private String sortBy = "name";

    private String sortDirection = "asc";

    // Constructors
    public CropFilterRequest() {}

    // Getters and Setters
    public List<CropCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<CropCategory> categories) {
        this.categories = categories;
    }

    public List<CropSeason> getSeasons() {
        return seasons;
    }

    public void setSeasons(List<CropSeason> seasons) {
        this.seasons = seasons;
    }

    public List<WaterRequirement> getWaterRequirements() {
        return waterRequirements;
    }

    public void setWaterRequirements(List<WaterRequirement> waterRequirements) {
        this.waterRequirements = waterRequirements;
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

    public Integer getMinGrowthPeriod() {
        return minGrowthPeriod;
    }

    public void setMinGrowthPeriod(Integer minGrowthPeriod) {
        this.minGrowthPeriod = minGrowthPeriod;
    }

    public Integer getMaxGrowthPeriod() {
        return maxGrowthPeriod;
    }

    public void setMaxGrowthPeriod(Integer maxGrowthPeriod) {
        this.maxGrowthPeriod = maxGrowthPeriod;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
