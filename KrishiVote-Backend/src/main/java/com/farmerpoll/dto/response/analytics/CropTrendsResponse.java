package com.farmerpoll.dto.response.analytics;

import java.util.Map;
import java.util.List;

public class CropTrendsResponse {

    private String cropName;
    private Map<String, Long> monthlyVotes;
    private Map<String, Double> popularityTrend;
    private List<String> regions;
    private Double growthRate;
    private String trendDirection; // UP, DOWN, STABLE

    // Getters and Setters
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public Map<String, Long> getMonthlyVotes() { return monthlyVotes; }
    public void setMonthlyVotes(Map<String, Long> monthlyVotes) { this.monthlyVotes = monthlyVotes; }
    public Map<String, Double> getPopularityTrend() { return popularityTrend; }
    public void setPopularityTrend(Map<String, Double> popularityTrend) { this.popularityTrend = popularityTrend; }
    public List<String> getRegions() { return regions; }
    public void setRegions(List<String> regions) { this.regions = regions; }
    public Double getGrowthRate() { return growthRate; }
    public void setGrowthRate(Double growthRate) { this.growthRate = growthRate; }
    public String getTrendDirection() { return trendDirection; }
    public void setTrendDirection(String trendDirection) { this.trendDirection = trendDirection; }
}
