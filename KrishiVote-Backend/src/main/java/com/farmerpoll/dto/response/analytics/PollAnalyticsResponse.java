package com.farmerpoll.dto.response.analytics;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PollAnalyticsResponse {

    private Long pollId;
    private String pollTitle;
    private String pollStatus;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private VotingMetrics votingMetrics;
    private EngagementMetrics engagementMetrics;
    private DemographicBreakdown demographics;
    private List<VotingTrend> trends;
    private List<OptionPerformance> optionPerformance;
    private RegionalInsights regionalInsights;
    private List<String> insights;
    private List<String> recommendations;
    private LocalDateTime lastCalculated;

    // Inner class for voting metrics
    public static class VotingMetrics {
        private Long totalVotes;
        private Long uniqueVoters;
        private Long expertVotes;
        private Long normalVotes;
        private Double averageVoteWeight;
        private Double participationRate;
        private Double completionRate;
        private Integer peakVotingHour;
        private String mostActiveDay;

        // Constructors
        public VotingMetrics() {}

        // Getters and Setters
        public Long getTotalVotes() {
            return totalVotes;
        }

        public void setTotalVotes(Long totalVotes) {
            this.totalVotes = totalVotes;
        }

        public Long getUniqueVoters() {
            return uniqueVoters;
        }

        public void setUniqueVoters(Long uniqueVoters) {
            this.uniqueVoters = uniqueVoters;
        }

        public Long getExpertVotes() {
            return expertVotes;
        }

        public void setExpertVotes(Long expertVotes) {
            this.expertVotes = expertVotes;
        }

        public Long getNormalVotes() {
            return normalVotes;
        }

        public void setNormalVotes(Long normalVotes) {
            this.normalVotes = normalVotes;
        }

        public Double getAverageVoteWeight() {
            return averageVoteWeight;
        }

        public void setAverageVoteWeight(Double averageVoteWeight) {
            this.averageVoteWeight = averageVoteWeight;
        }

        public Double getParticipationRate() {
            return participationRate;
        }

        public void setParticipationRate(Double participationRate) {
            this.participationRate = participationRate;
        }

        public Double getCompletionRate() {
            return completionRate;
        }

        public void setCompletionRate(Double completionRate) {
            this.completionRate = completionRate;
        }

        public Integer getPeakVotingHour() {
            return peakVotingHour;
        }

        public void setPeakVotingHour(Integer peakVotingHour) {
            this.peakVotingHour = peakVotingHour;
        }

        public String getMostActiveDay() {
            return mostActiveDay;
        }

        public void setMostActiveDay(String mostActiveDay) {
            this.mostActiveDay = mostActiveDay;
        }
    }

    // Inner class for engagement metrics
    public static class EngagementMetrics {
        private Double engagementScore;
        private Long votesWithReasons;
        private Double averageConfidenceLevel;
        private Long changedVotes;
        private Double timeToFirstVote;
        private Double averageTimeSpent;

        // Constructors
        public EngagementMetrics() {}

        // Getters and Setters
        public Double getEngagementScore() {
            return engagementScore;
        }

        public void setEngagementScore(Double engagementScore) {
            this.engagementScore = engagementScore;
        }

        public Long getVotesWithReasons() {
            return votesWithReasons;
        }

        public void setVotesWithReasons(Long votesWithReasons) {
            this.votesWithReasons = votesWithReasons;
        }

        public Double getAverageConfidenceLevel() {
            return averageConfidenceLevel;
        }

        public void setAverageConfidenceLevel(Double averageConfidenceLevel) {
            this.averageConfidenceLevel = averageConfidenceLevel;
        }

        public Long getChangedVotes() {
            return changedVotes;
        }

        public void setChangedVotes(Long changedVotes) {
            this.changedVotes = changedVotes;
        }

        public Double getTimeToFirstVote() {
            return timeToFirstVote;
        }

        public void setTimeToFirstVote(Double timeToFirstVote) {
            this.timeToFirstVote = timeToFirstVote;
        }

        public Double getAverageTimeSpent() {
            return averageTimeSpent;
        }

        public void setAverageTimeSpent(Double averageTimeSpent) {
            this.averageTimeSpent = averageTimeSpent;
        }
    }

    // Inner class for demographic breakdown
    public static class DemographicBreakdown {
        private Map<String, Long> byExperience;
        private Map<String, Long> byFarmSize;
        private Map<String, Long> byRegion;
        private Map<String, Long> byFarmingType;
        private Map<String, Long> byDevice;
        private Map<String, Double> ageGroups;

        // Constructors
        public DemographicBreakdown() {}

        // Getters and Setters
        public Map<String, Long> getByExperience() {
            return byExperience;
        }

        public void setByExperience(Map<String, Long> byExperience) {
            this.byExperience = byExperience;
        }

        public Map<String, Long> getByFarmSize() {
            return byFarmSize;
        }

        public void setByFarmSize(Map<String, Long> byFarmSize) {
            this.byFarmSize = byFarmSize;
        }

        public Map<String, Long> getByRegion() {
            return byRegion;
        }

        public void setByRegion(Map<String, Long> byRegion) {
            this.byRegion = byRegion;
        }

        public Map<String, Long> getByFarmingType() {
            return byFarmingType;
        }

        public void setByFarmingType(Map<String, Long> byFarmingType) {
            this.byFarmingType = byFarmingType;
        }

        public Map<String, Long> getByDevice() {
            return byDevice;
        }

        public void setByDevice(Map<String, Long> byDevice) {
            this.byDevice = byDevice;
        }

        public Map<String, Double> getAgeGroups() {
            return ageGroups;
        }

        public void setAgeGroups(Map<String, Double> ageGroups) {
            this.ageGroups = ageGroups;
        }
    }

    // Inner class for voting trends
    public static class VotingTrend {
        private LocalDateTime timestamp;
        private Long cumulativeVotes;
        private String leadingOption;
        private Double momentum;

        // Constructors
        public VotingTrend() {}

        // Getters and Setters
        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public Long getCumulativeVotes() {
            return cumulativeVotes;
        }

        public void setCumulativeVotes(Long cumulativeVotes) {
            this.cumulativeVotes = cumulativeVotes;
        }

        public String getLeadingOption() {
            return leadingOption;
        }

        public void setLeadingOption(String leadingOption) {
            this.leadingOption = leadingOption;
        }

        public Double getMomentum() {
            return momentum;
        }

        public void setMomentum(Double momentum) {
            this.momentum = momentum;
        }
    }

    // Inner class for option performance
    public static class OptionPerformance {
        private Long optionId;
        private String optionText;
        private Long voteCount;
        private Double percentage;
        private Double weightedPercentage;
        private String performanceTrend;
        private Double confidenceScore;

        // Constructors
        public OptionPerformance() {}

        // Getters and Setters
        public Long getOptionId() {
            return optionId;
        }

        public void setOptionId(Long optionId) {
            this.optionId = optionId;
        }

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }

        public Long getVoteCount() {
            return voteCount;
        }

        public void setVoteCount(Long voteCount) {
            this.voteCount = voteCount;
        }

        public Double getPercentage() {
            return percentage;
        }

        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }

        public Double getWeightedPercentage() {
            return weightedPercentage;
        }

        public void setWeightedPercentage(Double weightedPercentage) {
            this.weightedPercentage = weightedPercentage;
        }

        public String getPerformanceTrend() {
            return performanceTrend;
        }

        public void setPerformanceTrend(String performanceTrend) {
            this.performanceTrend = performanceTrend;
        }

        public Double getConfidenceScore() {
            return confidenceScore;
        }

        public void setConfidenceScore(Double confidenceScore) {
            this.confidenceScore = confidenceScore;
        }
    }

    // Inner class for regional insights
    public static class RegionalInsights {
        private String dominantRegion;
        private Map<String, String> regionalPreferences;
        private Map<String, Double> regionalParticipation;
        private List<String> insights;

        // Constructors
        public RegionalInsights() {}

        // Getters and Setters
        public String getDominantRegion() {
            return dominantRegion;
        }

        public void setDominantRegion(String dominantRegion) {
            this.dominantRegion = dominantRegion;
        }

        public Map<String, String> getRegionalPreferences() {
            return regionalPreferences;
        }

        public void setRegionalPreferences(Map<String, String> regionalPreferences) {
            this.regionalPreferences = regionalPreferences;
        }

        public Map<String, Double> getRegionalParticipation() {
            return regionalParticipation;
        }

        public void setRegionalParticipation(Map<String, Double> regionalParticipation) {
            this.regionalParticipation = regionalParticipation;
        }

        public List<String> getInsights() {
            return insights;
        }

        public void setInsights(List<String> insights) {
            this.insights = insights;
        }
    }

    // Constructors
    public PollAnalyticsResponse() {}

    // Getters and Setters
    public Long getPollId() {
        return pollId;
    }

    public void setPollId(Long pollId) {
        this.pollId = pollId;
    }

    public String getPollTitle() {
        return pollTitle;
    }

    public void setPollTitle(String pollTitle) {
        this.pollTitle = pollTitle;
    }

    public String getPollStatus() {
        return pollStatus;
    }

    public void setPollStatus(String pollStatus) {
        this.pollStatus = pollStatus;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public VotingMetrics getVotingMetrics() {
        return votingMetrics;
    }

    public void setVotingMetrics(VotingMetrics votingMetrics) {
        this.votingMetrics = votingMetrics;
    }

    public EngagementMetrics getEngagementMetrics() {
        return engagementMetrics;
    }

    public void setEngagementMetrics(EngagementMetrics engagementMetrics) {
        this.engagementMetrics = engagementMetrics;
    }

    public DemographicBreakdown getDemographics() {
        return demographics;
    }

    public void setDemographics(DemographicBreakdown demographics) {
        this.demographics = demographics;
    }

    public List<VotingTrend> getTrends() {
        return trends;
    }

    public void setTrends(List<VotingTrend> trends) {
        this.trends = trends;
    }

    public List<OptionPerformance> getOptionPerformance() {
        return optionPerformance;
    }

    public void setOptionPerformance(List<OptionPerformance> optionPerformance) {
        this.optionPerformance = optionPerformance;
    }

    public RegionalInsights getRegionalInsights() {
        return regionalInsights;
    }

    public void setRegionalInsights(RegionalInsights regionalInsights) {
        this.regionalInsights = regionalInsights;
    }

    public List<String> getInsights() {
        return insights;
    }

    public void setInsights(List<String> insights) {
        this.insights = insights;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public LocalDateTime getLastCalculated() {
        return lastCalculated;
    }

    public void setLastCalculated(LocalDateTime lastCalculated) {
        this.lastCalculated = lastCalculated;
    }
}
