package com.farmerpoll.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics")
public class Analytics extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id")
    private Poll poll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id")
    private Farmer farmer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    private Crop crop;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "state", length = 50)
    private String state;

    @Column(name = "district", length = 50)
    private String district;

    @NotNull(message = "Analytics date is required")
    @Column(name = "analytics_date", nullable = false)
    private LocalDate analyticsDate;

    @Column(name = "total_votes", nullable = false)
    private Long totalVotes = 0L;

    @Column(name = "unique_voters", nullable = false)
    private Long uniqueVoters = 0L;

    @Column(name = "top_choice_id")
    private Long topChoiceId;

    @Column(name = "top_choice_name", length = 200)
    private String topChoiceName;

    @Column(name = "top_choice_votes", nullable = false)
    private Long topChoiceVotes = 0L;

    @Column(name = "top_choice_percentage", nullable = false)
    private Double topChoicePercentage = 0.0;

    @Column(name = "average_vote_weight", nullable = false)
    private Double averageVoteWeight = 1.0;

    @Column(name = "participation_rate", nullable = false)
    private Double participationRate = 0.0;

    @Column(name = "completion_rate", nullable = false)
    private Double completionRate = 0.0;

    @Column(name = "expert_votes_count", nullable = false)
    private Long expertVotesCount = 0L;

    @Column(name = "normal_votes_count", nullable = false)
    private Long normalVotesCount = 0L;

    @Column(name = "anonymous_votes_count", nullable = false)
    private Long anonymousVotesCount = 0L;

    @Column(name = "mobile_votes_count", nullable = false)
    private Long mobileVotesCount = 0L;

    @Column(name = "desktop_votes_count", nullable = false)
    private Long desktopVotesCount = 0L;

    @Column(name = "votes_with_reason_count", nullable = false)
    private Long votesWithReasonCount = 0L;

    @Column(name = "average_confidence_level")
    private Double averageConfidenceLevel;

    @Column(name = "engagement_score", nullable = false)
    private Double engagementScore = 0.0;

    @Column(name = "trend_direction", length = 20)
    private String trendDirection;

    @Column(name = "growth_rate")
    private Double growthRate;

    @Column(name = "peak_voting_hour")
    private Integer peakVotingHour;

    @Column(name = "seasonal_factor")
    private Double seasonalFactor;

    @NotNull(message = "Data snapshot is required")
    @Column(name = "data_snapshot", nullable = false, length = 5000)
    private String dataSnapshot;

    @Column(name = "insights", length = 2000)
    private String insights;

    @Column(name = "recommendations", length = 2000)
    private String recommendations;

    @Column(name = "last_calculated_at", nullable = false)
    private LocalDateTime lastCalculatedAt;

    @Column(name = "next_calculation_at")
    private LocalDateTime nextCalculationAt;

    @Column(name = "is_final", nullable = false)
    private Boolean isFinal = false;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    // Constructors
    public Analytics() {
        this.analyticsDate = LocalDate.now();
        this.lastCalculatedAt = LocalDateTime.now();
    }

    public Analytics(Poll poll) {
        this();
        this.poll = poll;
    }

    public Analytics(Poll poll, String region) {
        this(poll);
        this.region = region;
    }

    // Helper Methods
    public boolean isCurrentData() {
        return this.analyticsDate.equals(LocalDate.now());
    }

    public boolean needsRecalculation() {
        if (this.nextCalculationAt == null) {
            return true;
        }
        return LocalDateTime.now().isAfter(this.nextCalculationAt);
    }

    public void markAsFinal() {
        this.isFinal = true;
        this.lastCalculatedAt = LocalDateTime.now();
        this.nextCalculationAt = null;
    }

    public void scheduleNextCalculation(int hoursFromNow) {
        this.nextCalculationAt = LocalDateTime.now().plusHours(hoursFromNow);
    }

    public double getExpertVotePercentage() {
        if (this.totalVotes == 0) return 0.0;
        return (this.expertVotesCount.doubleValue() / this.totalVotes.doubleValue()) * 100.0;
    }

    public double getMobileVotePercentage() {
        if (this.totalVotes == 0) return 0.0;
        return (this.mobileVotesCount.doubleValue() / this.totalVotes.doubleValue()) * 100.0;
    }

    // Getters and Setters
    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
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

    public LocalDate getAnalyticsDate() {
        return analyticsDate;
    }

    public void setAnalyticsDate(LocalDate analyticsDate) {
        this.analyticsDate = analyticsDate;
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

    public Long getTopChoiceId() {
        return topChoiceId;
    }

    public void setTopChoiceId(Long topChoiceId) {
        this.topChoiceId = topChoiceId;
    }

    public String getTopChoiceName() {
        return topChoiceName;
    }

    public void setTopChoiceName(String topChoiceName) {
        this.topChoiceName = topChoiceName;
    }

    public Long getTopChoiceVotes() {
        return topChoiceVotes;
    }

    public void setTopChoiceVotes(Long topChoiceVotes) {
        this.topChoiceVotes = topChoiceVotes;
    }

    public Double getTopChoicePercentage() {
        return topChoicePercentage;
    }

    public void setTopChoicePercentage(Double topChoicePercentage) {
        this.topChoicePercentage = topChoicePercentage;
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

    public Long getExpertVotesCount() {
        return expertVotesCount;
    }

    public void setExpertVotesCount(Long expertVotesCount) {
        this.expertVotesCount = expertVotesCount;
    }

    public Long getNormalVotesCount() {
        return normalVotesCount;
    }

    public void setNormalVotesCount(Long normalVotesCount) {
        this.normalVotesCount = normalVotesCount;
    }

    public Long getAnonymousVotesCount() {
        return anonymousVotesCount;
    }

    public void setAnonymousVotesCount(Long anonymousVotesCount) {
        this.anonymousVotesCount = anonymousVotesCount;
    }

    public Long getMobileVotesCount() {
        return mobileVotesCount;
    }

    public void setMobileVotesCount(Long mobileVotesCount) {
        this.mobileVotesCount = mobileVotesCount;
    }

    public Long getDesktopVotesCount() {
        return desktopVotesCount;
    }

    public void setDesktopVotesCount(Long desktopVotesCount) {
        this.desktopVotesCount = desktopVotesCount;
    }

    public Long getVotesWithReasonCount() {
        return votesWithReasonCount;
    }

    public void setVotesWithReasonCount(Long votesWithReasonCount) {
        this.votesWithReasonCount = votesWithReasonCount;
    }

    public Double getAverageConfidenceLevel() {
        return averageConfidenceLevel;
    }

    public void setAverageConfidenceLevel(Double averageConfidenceLevel) {
        this.averageConfidenceLevel = averageConfidenceLevel;
    }

    public Double getEngagementScore() {
        return engagementScore;
    }

    public void setEngagementScore(Double engagementScore) {
        this.engagementScore = engagementScore;
    }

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

    public Double getSeasonalFactor() {
        return seasonalFactor;
    }

    public void setSeasonalFactor(Double seasonalFactor) {
        this.seasonalFactor = seasonalFactor;
    }

    public String getDataSnapshot() {
        return dataSnapshot;
    }

    public void setDataSnapshot(String dataSnapshot) {
        this.dataSnapshot = dataSnapshot;
    }

    public String getInsights() {
        return insights;
    }

    public void setInsights(String insights) {
        this.insights = insights;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public LocalDateTime getLastCalculatedAt() {
        return lastCalculatedAt;
    }

    public void setLastCalculatedAt(LocalDateTime lastCalculatedAt) {
        this.lastCalculatedAt = lastCalculatedAt;
    }

    public LocalDateTime getNextCalculationAt() {
        return nextCalculationAt;
    }

    public void setNextCalculationAt(LocalDateTime nextCalculationAt) {
        this.nextCalculationAt = nextCalculationAt;
    }

    public Boolean getIsFinal() {
        return isFinal;
    }

    public void setIsFinal(Boolean isFinal) {
        this.isFinal = isFinal;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
