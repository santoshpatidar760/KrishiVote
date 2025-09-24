package com.farmerpoll.dto.response.crop;

import java.util.Map;

public class CropStatsResponse {

    private Long totalCrops;
    private Long activeCrops;
    private Long featuredCrops;
    private Map<String, Long> cropsByCategory;
    private Map<String, Long> cropsBySeason;
    private Map<String, Long> cropsByWaterRequirement;
    private Double averageGrowthPeriod;
    private String mostPopularCrop;
    private String mostVotedCrop;
    private Long cropsAddedThisMonth;
    private Double averagePopularityScore;
    private Map<String, Long> cropTrends;
    private String seasonalRecommendation;

    // Constructors
    public CropStatsResponse() {}

    // Getters and Setters
    public Long getTotalCrops() {
        return totalCrops;
    }

    public void setTotalCrops(Long totalCrops) {
        this.totalCrops = totalCrops;
    }

    public Long getActiveCrops() {
        return activeCrops;
    }

    public void setActiveCrops(Long activeCrops) {
        this.activeCrops = activeCrops;
    }

    public Long getFeaturedCrops() {
        return featuredCrops;
    }

    public void setFeaturedCrops(Long featuredCrops) {
        this.featuredCrops = featuredCrops;
    }

    public Map<String, Long> getCropsByCategory() {
        return cropsByCategory;
    }

    public void setCropsByCategory(Map<String, Long> cropsByCategory) {
        this.cropsByCategory = cropsByCategory;
    }

    public Map<String, Long> getCropsBySeason() {
        return cropsBySeason;
    }

    public void setCropsBySeason(Map<String, Long> cropsBySeason) {
        this.cropsBySeason = cropsBySeason;
    }

    public Map<String, Long> getCropsByWaterRequirement() {
        return cropsByWaterRequirement;
    }

    public void setCropsByWaterRequirement(Map<String, Long> cropsByWaterRequirement) {
        this.cropsByWaterRequirement = cropsByWaterRequirement;
    }

    public Double getAverageGrowthPeriod() {
        return averageGrowthPeriod;
    }

    public void setAverageGrowthPeriod(Double averageGrowthPeriod) {
        this.averageGrowthPeriod = averageGrowthPeriod;
    }

    public String getMostPopularCrop() {
        return mostPopularCrop;
    }

    public void setMostPopularCrop(String mostPopularCrop) {
        this.mostPopularCrop = mostPopularCrop;
    }

    public String getMostVotedCrop() {
        return mostVotedCrop;
    }

    public void setMostVotedCrop(String mostVotedCrop) {
        this.mostVotedCrop = mostVotedCrop;
    }

    public Long getCropsAddedThisMonth() {
        return cropsAddedThisMonth;
    }

    public void setCropsAddedThisMonth(Long cropsAddedThisMonth) {
        this.cropsAddedThisMonth = cropsAddedThisMonth;
    }

    public Double getAveragePopularityScore() {
        return averagePopularityScore;
    }

    public void setAveragePopularityScore(Double averagePopularityScore) {
        this.averagePopularityScore = averagePopularityScore;
    }

    public Map<String, Long> getCropTrends() {
        return cropTrends;
    }

    public void setCropTrends(Map<String, Long> cropTrends) {
        this.cropTrends = cropTrends;
    }

    public String getSeasonalRecommendation() {
        return seasonalRecommendation;
    }

    public void setSeasonalRecommendation(String seasonalRecommendation) {
        this.seasonalRecommendation = seasonalRecommendation;
    }
}
