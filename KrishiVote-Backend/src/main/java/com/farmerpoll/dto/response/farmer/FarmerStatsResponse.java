package com.farmerpoll.dto.response.farmer;

import java.util.Map;

public class FarmerStatsResponse {

    private Long totalFarmers;
    private Long verifiedFarmers;
    private Long pendingFarmers;
    private Long rejectedFarmers;
    private Long activeFarmers;
    private Map<String, Long> farmersByStatus;
    private Map<String, Long> farmersByState;
    private Map<String, Long> farmersByDistrict;
    private Double averageFarmSize;
    private Double averageExperience;
    private Map<String, Long> farmersByFarmingType;
    private Map<String, Long> farmersByIrrigationType;
    private Long farmersRegisteredThisMonth;
    private Long farmersVerifiedThisMonth;
    private Double verificationRate;
    private Double retentionRate;

    // Constructors
    public FarmerStatsResponse() {}

    // Getters and Setters
    public Long getTotalFarmers() {
        return totalFarmers;
    }

    public void setTotalFarmers(Long totalFarmers) {
        this.totalFarmers = totalFarmers;
    }

    public Long getVerifiedFarmers() {
        return verifiedFarmers;
    }

    public void setVerifiedFarmers(Long verifiedFarmers) {
        this.verifiedFarmers = verifiedFarmers;
    }

    public Long getPendingFarmers() {
        return pendingFarmers;
    }

    public void setPendingFarmers(Long pendingFarmers) {
        this.pendingFarmers = pendingFarmers;
    }

    public Long getRejectedFarmers() {
        return rejectedFarmers;
    }

    public void setRejectedFarmers(Long rejectedFarmers) {
        this.rejectedFarmers = rejectedFarmers;
    }

    public Long getActiveFarmers() {
        return activeFarmers;
    }

    public void setActiveFarmers(Long activeFarmers) {
        this.activeFarmers = activeFarmers;
    }

    public Map<String, Long> getFarmersByStatus() {
        return farmersByStatus;
    }

    public void setFarmersByStatus(Map<String, Long> farmersByStatus) {
        this.farmersByStatus = farmersByStatus;
    }

    public Map<String, Long> getFarmersByState() {
        return farmersByState;
    }

    public void setFarmersByState(Map<String, Long> farmersByState) {
        this.farmersByState = farmersByState;
    }

    public Map<String, Long> getFarmersByDistrict() {
        return farmersByDistrict;
    }

    public void setFarmersByDistrict(Map<String, Long> farmersByDistrict) {
        this.farmersByDistrict = farmersByDistrict;
    }

    public Double getAverageFarmSize() {
        return averageFarmSize;
    }

    public void setAverageFarmSize(Double averageFarmSize) {
        this.averageFarmSize = averageFarmSize;
    }

    public Double getAverageExperience() {
        return averageExperience;
    }

    public void setAverageExperience(Double averageExperience) {
        this.averageExperience = averageExperience;
    }

    public Map<String, Long> getFarmersByFarmingType() {
        return farmersByFarmingType;
    }

    public void setFarmersByFarmingType(Map<String, Long> farmersByFarmingType) {
        this.farmersByFarmingType = farmersByFarmingType;
    }

    public Map<String, Long> getFarmersByIrrigationType() {
        return farmersByIrrigationType;
    }

    public void setFarmersByIrrigationType(Map<String, Long> farmersByIrrigationType) {
        this.farmersByIrrigationType = farmersByIrrigationType;
    }

    public Long getFarmersRegisteredThisMonth() {
        return farmersRegisteredThisMonth;
    }

    public void setFarmersRegisteredThisMonth(Long farmersRegisteredThisMonth) {
        this.farmersRegisteredThisMonth = farmersRegisteredThisMonth;
    }

    public Long getFarmersVerifiedThisMonth() {
        return farmersVerifiedThisMonth;
    }

    public void setFarmersVerifiedThisMonth(Long farmersVerifiedThisMonth) {
        this.farmersVerifiedThisMonth = farmersVerifiedThisMonth;
    }

    public Double getVerificationRate() {
        return verificationRate;
    }

    public void setVerificationRate(Double verificationRate) {
        this.verificationRate = verificationRate;
    }

    public Double getRetentionRate() {
        return retentionRate;
    }

    public void setRetentionRate(Double retentionRate) {
        this.retentionRate = retentionRate;
    }
}
