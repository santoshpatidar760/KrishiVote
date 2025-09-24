package com.farmerpoll.dto.response.poll;

import java.util.Map;

public class PollStatsResponse {

    private Long totalPolls;
    private Long activePolls;
    private Long draftPolls;
    private Long closedPolls;
    private Long featuredPolls;
    private Map<String, Long> pollsByStatus;
    private Map<String, Long> pollsByRegion;
    private Map<String, Long> pollsByCategory;
    private Long totalVotes;
    private Long uniqueVoters;
    private Double averageVotesPerPoll;
    private Double averageParticipationRate;
    private Long pollsCreatedThisMonth;
    private Long pollsClosedThisMonth;
    private Double pollCompletionRate;
    private String mostPopularRegion;
    private String mostPopularCategory;
    private Long mostVotedPollId;
    private String mostVotedPollTitle;
    private Double platformEngagementScore;

    // Constructors
    public PollStatsResponse() {}

    // Getters and Setters
    public Long getTotalPolls() {
        return totalPolls;
    }

    public void setTotalPolls(Long totalPolls) {
        this.totalPolls = totalPolls;
    }

    public Long getActivePolls() {
        return activePolls;
    }

    public void setActivePolls(Long activePolls) {
        this.activePolls = activePolls;
    }

    public Long getDraftPolls() {
        return draftPolls;
    }

    public void setDraftPolls(Long draftPolls) {
        this.draftPolls = draftPolls;
    }

    public Long getClosedPolls() {
        return closedPolls;
    }

    public void setClosedPolls(Long closedPolls) {
        this.closedPolls = closedPolls;
    }

    public Long getFeaturedPolls() {
        return featuredPolls;
    }

    public void setFeaturedPolls(Long featuredPolls) {
        this.featuredPolls = featuredPolls;
    }

    public Map<String, Long> getPollsByStatus() {
        return pollsByStatus;
    }

    public void setPollsByStatus(Map<String, Long> pollsByStatus) {
        this.pollsByStatus = pollsByStatus;
    }

    public Map<String, Long> getPollsByRegion() {
        return pollsByRegion;
    }

    public void setPollsByRegion(Map<String, Long> pollsByRegion) {
        this.pollsByRegion = pollsByRegion;
    }

    public Map<String, Long> getPollsByCategory() {
        return pollsByCategory;
    }

    public void setPollsByCategory(Map<String, Long> pollsByCategory) {
        this.pollsByCategory = pollsByCategory;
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

    public Double getAverageVotesPerPoll() {
        return averageVotesPerPoll;
    }

    public void setAverageVotesPerPoll(Double averageVotesPerPoll) {
        this.averageVotesPerPoll = averageVotesPerPoll;
    }

    public Double getAverageParticipationRate() {
        return averageParticipationRate;
    }

    public void setAverageParticipationRate(Double averageParticipationRate) {
        this.averageParticipationRate = averageParticipationRate;
    }

    public Long getPollsCreatedThisMonth() {
        return pollsCreatedThisMonth;
    }

    public void setPollsCreatedThisMonth(Long pollsCreatedThisMonth) {
        this.pollsCreatedThisMonth = pollsCreatedThisMonth;
    }

    public Long getPollsClosedThisMonth() {
        return pollsClosedThisMonth;
    }

    public void setPollsClosedThisMonth(Long pollsClosedThisMonth) {
        this.pollsClosedThisMonth = pollsClosedThisMonth;
    }

    public Double getPollCompletionRate() {
        return pollCompletionRate;
    }

    public void setPollCompletionRate(Double pollCompletionRate) {
        this.pollCompletionRate = pollCompletionRate;
    }

    public String getMostPopularRegion() {
        return mostPopularRegion;
    }

    public void setMostPopularRegion(String mostPopularRegion) {
        this.mostPopularRegion = mostPopularRegion;
    }

    public String getMostPopularCategory() {
        return mostPopularCategory;
    }

    public void setMostPopularCategory(String mostPopularCategory) {
        this.mostPopularCategory = mostPopularCategory;
    }

    public Long getMostVotedPollId() {
        return mostVotedPollId;
    }

    public void setMostVotedPollId(Long mostVotedPollId) {
        this.mostVotedPollId = mostVotedPollId;
    }

    public String getMostVotedPollTitle() {
        return mostVotedPollTitle;
    }

    public void setMostVotedPollTitle(String mostVotedPollTitle) {
        this.mostVotedPollTitle = mostVotedPollTitle;
    }

    public Double getPlatformEngagementScore() {
        return platformEngagementScore;
    }

    public void setPlatformEngagementScore(Double platformEngagementScore) {
        this.platformEngagementScore = platformEngagementScore;
    }
}
