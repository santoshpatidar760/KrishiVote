package com.farmerpoll.dto.response.poll;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PollResultResponse {

    private Long pollId;
    private String pollTitle;
    private String pollQuestion;
    private String pollStatus;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Long totalVotes;
    private Long uniqueVoters;
    private List<OptionResult> results;
    private ResultSummary summary;
    private VotingTrends trends;
    private List<VoteTimeline> timeline;
    private Map<String, Object> demographicBreakdown;
    private List<String> insights;
    private boolean isFinal;

    // Inner class for option results
    public static class OptionResult {
        private Long optionId;
        private String optionText;
        private Long voteCount;
        private Double percentage;
        private Double weightedPercentage;
        private String cropName;
        private String cropImageUrl;
        private boolean isWinner;
        private String colorCode;

        // Constructors
        public OptionResult() {}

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

        public String getCropName() {
            return cropName;
        }

        public void setCropName(String cropName) {
            this.cropName = cropName;
        }

        public String getCropImageUrl() {
            return cropImageUrl;
        }

        public void setCropImageUrl(String cropImageUrl) {
            this.cropImageUrl = cropImageUrl;
        }

        public boolean isWinner() {
            return isWinner;
        }

        public void setWinner(boolean winner) {
            isWinner = winner;
        }

        public String getColorCode() {
            return colorCode;
        }

        public void setColorCode(String colorCode) {
            this.colorCode = colorCode;
        }
    }

    // Inner class for result summary
    public static class ResultSummary {
        private String winnerOption;
        private Double winnerPercentage;
        private String margin;
        private Double participationRate;
        private Double averageConfidence;
        private String resultConfidence;

        // Constructors
        public ResultSummary() {}

        // Getters and Setters
        public String getWinnerOption() {
            return winnerOption;
        }

        public void setWinnerOption(String winnerOption) {
            this.winnerOption = winnerOption;
        }

        public Double getWinnerPercentage() {
            return winnerPercentage;
        }

        public void setWinnerPercentage(Double winnerPercentage) {
            this.winnerPercentage = winnerPercentage;
        }

        public String getMargin() {
            return margin;
        }

        public void setMargin(String margin) {
            this.margin = margin;
        }

        public Double getParticipationRate() {
            return participationRate;
        }

        public void setParticipationRate(Double participationRate) {
            this.participationRate = participationRate;
        }

        public Double getAverageConfidence() {
            return averageConfidence;
        }

        public void setAverageConfidence(Double averageConfidence) {
            this.averageConfidence = averageConfidence;
        }

        public String getResultConfidence() {
            return resultConfidence;
        }

        public void setResultConfidence(String resultConfidence) {
            this.resultConfidence = resultConfidence;
        }
    }

    // Inner class for voting trends
    public static class VotingTrends {
        private String trendDirection;
        private Double growthRate;
        private Integer peakVotingHour;
        private Map<String, Long> hourlyVotes;
        private Map<String, Long> dailyVotes;

        // Constructors
        public VotingTrends() {}

        // Getters and Setters
        public String getTrendDirection() {
            return trendDirection;
        }

        public void setTrendDirection(String trendDirection) {
            this.trendDirection = trendDirection;
        }

        public Double getGrowthRate() {
            return growthRate;
        }

        public void setGrowthRate(Double growthRate) {
            this.growthRate = growthRate;
        }

        public Integer getPeakVotingHour() {
            return peakVotingHour;
        }

        public void setPeakVotingHour(Integer peakVotingHour) {
            this.peakVotingHour = peakVotingHour;
        }

        public Map<String, Long> getHourlyVotes() {
            return hourlyVotes;
        }

        public void setHourlyVotes(Map<String, Long> hourlyVotes) {
            this.hourlyVotes = hourlyVotes;
        }

        public Map<String, Long> getDailyVotes() {
            return dailyVotes;
        }

        public void setDailyVotes(Map<String, Long> dailyVotes) {
            this.dailyVotes = dailyVotes;
        }
    }

    // Inner class for vote timeline
    public static class VoteTimeline {
        private LocalDateTime timestamp;
        private Long cumulativeVotes;
        private String leadingOption;

        // Constructors
        public VoteTimeline() {}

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
    }

    // Constructors
    public PollResultResponse() {}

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

    public String getPollQuestion() {
        return pollQuestion;
    }

    public void setPollQuestion(String pollQuestion) {
        this.pollQuestion = pollQuestion;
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

    public List<OptionResult> getResults() {
        return results;
    }

    public void setResults(List<OptionResult> results) {
        this.results = results;
    }

    public ResultSummary getSummary() {
        return summary;
    }

    public void setSummary(ResultSummary summary) {
        this.summary = summary;
    }

    public VotingTrends getTrends() {
        return trends;
    }

    public void setTrends(VotingTrends trends) {
        this.trends = trends;
    }

    public List<VoteTimeline> getTimeline() {
        return timeline;
    }

    public void setTimeline(List<VoteTimeline> timeline) {
        this.timeline = timeline;
    }

    public Map<String, Object> getDemographicBreakdown() {
        return demographicBreakdown;
    }

    public void setDemographicBreakdown(Map<String, Object> demographicBreakdown) {
        this.demographicBreakdown = demographicBreakdown;
    }

    public List<String> getInsights() {
        return insights;
    }

    public void setInsights(List<String> insights) {
        this.insights = insights;
    }

    public boolean isFinal() {
        return isFinal;
    }

    public void setFinal(boolean aFinal) {
        isFinal = aFinal;
    }
}
