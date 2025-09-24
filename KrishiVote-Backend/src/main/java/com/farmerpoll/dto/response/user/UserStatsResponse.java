package com.farmerpoll.dto.response.user;

public class UserStatsResponse {

    private Long totalPolls;
    private Long totalVotes;
    private Long pollsCreated;
    private Long pollsParticipated;
    private Double participationRate;
    private String mostActiveCategory;
    private Long notificationsCount;
    private Long unreadNotifications;

    // Getters and Setters
    public Long getTotalPolls() { return totalPolls; }
    public void setTotalPolls(Long totalPolls) { this.totalPolls = totalPolls; }
    public Long getTotalVotes() { return totalVotes; }
    public void setTotalVotes(Long totalVotes) { this.totalVotes = totalVotes; }
    public Long getPollsCreated() { return pollsCreated; }
    public void setPollsCreated(Long pollsCreated) { this.pollsCreated = pollsCreated; }
    public Long getPollsParticipated() { return pollsParticipated; }
    public void setPollsParticipated(Long pollsParticipated) { this.pollsParticipated = pollsParticipated; }
    public Double getParticipationRate() { return participationRate; }
    public void setParticipationRate(Double participationRate) { this.participationRate = participationRate; }
    public String getMostActiveCategory() { return mostActiveCategory; }
    public void setMostActiveCategory(String mostActiveCategory) { this.mostActiveCategory = mostActiveCategory; }
    public Long getNotificationsCount() { return notificationsCount; }
    public void setNotificationsCount(Long notificationsCount) { this.notificationsCount = notificationsCount; }
    public Long getUnreadNotifications() { return unreadNotifications; }
    public void setUnreadNotifications(Long unreadNotifications) { this.unreadNotifications = unreadNotifications; }
}
