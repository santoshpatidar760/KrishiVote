package com.farmerpoll.dto.response.analytics;

import java.util.List;
import java.util.Map;

public class RegionalAnalyticsResponse {

    private String region;
    private Long totalFarmers;
    private Long totalPolls;
    private Long totalVotes;
    private List<Map<String, Object>> topCrops;
    private Map<String, Long> votesByMonth;
    private Double participationRate;

    // Getters and Setters
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public Long getTotalFarmers() { return totalFarmers; }
    public void setTotalFarmers(Long totalFarmers) { this.totalFarmers = totalFarmers; }
    public Long getTotalPolls() { return totalPolls; }
    public void setTotalPolls(Long totalPolls) { this.totalPolls = totalPolls; }
    public Long getTotalVotes() { return totalVotes; }
    public void setTotalVotes(Long totalVotes) { this.totalVotes = totalVotes; }
    public List<Map<String, Object>> getTopCrops() { return topCrops; }
    public void setTopCrops(List<Map<String, Object>> topCrops) { this.topCrops = topCrops; }
    public Map<String, Long> getVotesByMonth() { return votesByMonth; }
    public void setVotesByMonth(Map<String, Long> votesByMonth) { this.votesByMonth = votesByMonth; }
    public Double getParticipationRate() { return participationRate; }
    public void setParticipationRate(Double participationRate) { this.participationRate = participationRate; }
}
