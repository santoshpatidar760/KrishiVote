package com.farmerpoll.dto.request.farmer;

import com.farmerpoll.enums.FarmerStatus;

import java.math.BigDecimal;
import java.util.List;

public class FarmerFilterRequest {

    private List<FarmerStatus> statuses;

    private String state;

    private String district;

    private String pinCode;

    private BigDecimal minFarmSize;

    private BigDecimal maxFarmSize;

    private Integer minExperience;

    private Integer maxExperience;

    private String farmingType;

    private String irrigationType;

    private String primaryCrops;

    private String searchTerm;

    private String sortBy = "createdAt";

    private String sortDirection = "desc";

    // Constructors
    public FarmerFilterRequest() {}

    // Getters and Setters
    public List<FarmerStatus> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<FarmerStatus> statuses) {
        this.statuses = statuses;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getPinCode() {
        return pinCode;
    }

    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public BigDecimal getMinFarmSize() {
        return minFarmSize;
    }

    public void setMinFarmSize(BigDecimal minFarmSize) {
        this.minFarmSize = minFarmSize;
    }

    public BigDecimal getMaxFarmSize() {
        return maxFarmSize;
    }

    public void setMaxFarmSize(BigDecimal maxFarmSize) {
        this.maxFarmSize = maxFarmSize;
    }

    public Integer getMinExperience() {
        return minExperience;
    }

    public void setMinExperience(Integer minExperience) {
        this.minExperience = minExperience;
    }

    public Integer getMaxExperience() {
        return maxExperience;
    }

    public void setMaxExperience(Integer maxExperience) {
        this.maxExperience = maxExperience;
    }

    public String getFarmingType() {
        return farmingType;
    }

    public void setFarmingType(String farmingType) {
        this.farmingType = farmingType;
    }

    public String getIrrigationType() {
        return irrigationType;
    }

    public void setIrrigationType(String irrigationType) {
        this.irrigationType = irrigationType;
    }

    public String getPrimaryCrops() {
        return primaryCrops;
    }

    public void setPrimaryCrops(String primaryCrops) {
        this.primaryCrops = primaryCrops;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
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
