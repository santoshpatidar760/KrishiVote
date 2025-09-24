package com.farmerpoll.entity;

import com.farmerpoll.enums.PollStatus;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "polls", indexes = {
        @Index(name = "idx_poll_status", columnList = "status"),
        @Index(name = "idx_poll_dates", columnList = "start_date, end_date"),
        @Index(name = "idx_poll_created_by", columnList = "created_by"),
        @Index(name = "idx_poll_category", columnList = "category"),
        @Index(name = "idx_poll_region", columnList = "region"),
        @Index(name = "idx_poll_featured", columnList = "is_featured"),
        @Index(name = "idx_poll_public", columnList = "is_public")
})
public class Poll extends BaseEntity {

    @NotBlank(message = "Poll title is required")
    @Size(min = 5, max = 200, message = "Poll title must be between 5 and 200 characters")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Poll description is required")
    @Size(min = 10, max = 1000, message = "Poll description must be between 10 and 1000 characters")
    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @NotBlank(message = "Poll question is required")
    @Size(min = 5, max = 500, message = "Poll question must be between 5 and 500 characters")
    @Column(name = "question", nullable = false, length = 500)
    private String question;

    @NotNull(message = "Created by user is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @NotNull(message = "End date is required")
    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @NotNull(message = "Poll status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PollStatus status = PollStatus.DRAFT;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "category", length = 50)
    private String category;

    @Column(name = "total_votes", nullable = false)
    private Long totalVotes = 0L;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "allow_multiple_votes", nullable = false)
    private Boolean allowMultipleVotes = false;

    @Column(name = "allow_vote_change", nullable = false)
    private Boolean allowVoteChange = true;

    @Column(name = "target_audience", length = 100)
    private String targetAudience;

    @Column(name = "minimum_votes_required")
    private Integer minimumVotesRequired = 1;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "tags", length = 500)
    private String tags;

    @Column(name = "visibility_level", length = 20, nullable = false)
    private String visibilityLevel = "PUBLIC";

    @Column(name = "auto_close_enabled", nullable = false)
    private Boolean autoCloseEnabled = true;

    @Column(name = "results_visible_before_close", nullable = false)
    private Boolean resultsVisibleBeforeClose = true;

    @Column(name = "notification_sent", nullable = false)
    private Boolean notificationSent = false;

    @Column(name = "priority_score", nullable = false)
    private Integer priorityScore = 0;

    // Additional fields for better functionality
    @Column(name = "max_votes_per_user")
    private Integer maxVotesPerUser = 1;

    @Column(name = "requires_authentication", nullable = false)
    private Boolean requiresAuthentication = true;

    @Column(name = "allows_anonymous_voting", nullable = false)
    private Boolean allowsAnonymousVoting = false;

    @Column(name = "view_count", nullable = false)
    private Long viewCount = 0L;

    @Column(name = "share_count", nullable = false)
    private Long shareCount = 0L;

    @Column(name = "like_count", nullable = false)
    private Long likeCount = 0L;

    @Column(name = "comment_count", nullable = false)
    private Long commentCount = 0L;

    @Column(name = "is_archived", nullable = false)
    private Boolean isArchived = false;

    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @Column(name = "last_activity_at")
    private LocalDateTime lastActivityAt;

    @Column(name = "metadata", columnDefinition = "JSON")
    private String metadata;

    // Relationships
    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<PollOption> pollOptions = new ArrayList<>();

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Vote> votes = new ArrayList<>();

    @OneToMany(mappedBy = "poll", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Analytics> analytics = new ArrayList<>();

    // Constructors
    public Poll() {}

    public Poll(String title, String description, String question, User createdBy, LocalDateTime startDate, LocalDateTime endDate) {
        this.title = title;
        this.description = description;
        this.question = question;
        this.createdBy = createdBy;
        this.startDate = startDate;
        this.endDate = endDate;
        this.lastActivityAt = LocalDateTime.now();
    }

    // Helper Methods
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return PollStatus.ACTIVE.equals(this.status) &&
                now.isAfter(this.startDate) &&
                now.isBefore(this.endDate) &&
                !this.isArchived;
    }

    public boolean isClosed() {
        return PollStatus.CLOSED.equals(this.status) ||
                LocalDateTime.now().isAfter(this.endDate) ||
                this.closedAt != null;
    }

    public boolean isDraft() {
        return PollStatus.DRAFT.equals(this.status);
    }

    public boolean isPaused() {
        return PollStatus.PAUSED.equals(this.status);
    }

    public boolean canVote() {
        return isActive() && !isClosed() && !isPaused();
    }

    public boolean canViewResults() {
        return this.resultsVisibleBeforeClose || isClosed();
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.endDate);
    }

    public boolean isScheduled() {
        return LocalDateTime.now().isBefore(this.startDate);
    }

    public long getDurationInHours() {
        if (startDate != null && endDate != null) {
            return java.time.Duration.between(startDate, endDate).toHours();
        }
        return 0;
    }

    public long getDurationInMinutes() {
        if (startDate != null && endDate != null) {
            return java.time.Duration.between(startDate, endDate).toMinutes();
        }
        return 0;
    }

    public long getRemainingTimeInHours() {
        if (endDate != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(endDate)) {
                return java.time.Duration.between(now, endDate).toHours();
            }
        }
        return 0;
    }

    public long getRemainingTimeInMinutes() {
        if (endDate != null) {
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(endDate)) {
                return java.time.Duration.between(now, endDate).toMinutes();
            }
        }
        return 0;
    }

    public double getCompletionPercentage() {
        if (minimumVotesRequired != null && minimumVotesRequired > 0) {
            return Math.min(100.0, (totalVotes.doubleValue() / minimumVotesRequired) * 100);
        }
        return 0.0;
    }

    public boolean hasReachedMinimumVotes() {
        return minimumVotesRequired == null || totalVotes >= minimumVotesRequired;
    }

    public boolean hasOptions() {
        return pollOptions != null && !pollOptions.isEmpty();
    }

    public int getOptionCount() {
        return pollOptions != null ? pollOptions.size() : 0;
    }

    public boolean hasVotes() {
        return totalVotes != null && totalVotes > 0;
    }

    public void incrementViewCount() {
        this.viewCount = (this.viewCount != null ? this.viewCount : 0L) + 1;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void incrementShareCount() {
        this.shareCount = (this.shareCount != null ? this.shareCount : 0L) + 1;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void incrementLikeCount() {
        this.likeCount = (this.likeCount != null ? this.likeCount : 0L) + 1;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void decrementLikeCount() {
        this.likeCount = Math.max(0L, (this.likeCount != null ? this.likeCount : 0L) - 1);
        this.lastActivityAt = LocalDateTime.now();
    }

    public void updateTotalVotes() {
        this.totalVotes = (long) (votes != null ? votes.size() : 0);
        this.lastActivityAt = LocalDateTime.now();
    }

    public void close() {
        this.status = PollStatus.CLOSED;
        this.closedAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
    }

    public void activate() {
        this.status = PollStatus.ACTIVE;
        this.publishedAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
    }

    public void pause() {
        this.status = PollStatus.PAUSED;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void archive() {
        this.isArchived = true;
        this.archivedAt = LocalDateTime.now();
        this.lastActivityAt = LocalDateTime.now();
    }

    public void unarchive() {
        this.isArchived = false;
        this.archivedAt = null;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void markNotificationSent() {
        this.notificationSent = true;
        this.lastActivityAt = LocalDateTime.now();
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (this.lastActivityAt == null) {
            this.lastActivityAt = LocalDateTime.now();
        }
        if (this.publishedAt == null && PollStatus.ACTIVE.equals(this.status)) {
            this.publishedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastActivityAt = LocalDateTime.now();
        if (this.publishedAt == null && PollStatus.ACTIVE.equals(this.status)) {
            this.publishedAt = LocalDateTime.now();
        }
        if (this.closedAt == null && PollStatus.CLOSED.equals(this.status)) {
            this.closedAt = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public PollStatus getStatus() {
        return status;
    }

    public void setStatus(PollStatus status) {
        this.status = status;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(Long totalVotes) {
        this.totalVotes = totalVotes;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getAllowMultipleVotes() {
        return allowMultipleVotes;
    }

    public void setAllowMultipleVotes(Boolean allowMultipleVotes) {
        this.allowMultipleVotes = allowMultipleVotes;
    }

    public Boolean getAllowVoteChange() {
        return allowVoteChange;
    }

    public void setAllowVoteChange(Boolean allowVoteChange) {
        this.allowVoteChange = allowVoteChange;
    }

    public String getTargetAudience() {
        return targetAudience;
    }

    public void setTargetAudience(String targetAudience) {
        this.targetAudience = targetAudience;
    }

    public Integer getMinimumVotesRequired() {
        return minimumVotesRequired;
    }

    public void setMinimumVotesRequired(Integer minimumVotesRequired) {
        this.minimumVotesRequired = minimumVotesRequired;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getVisibilityLevel() {
        return visibilityLevel;
    }

    public void setVisibilityLevel(String visibilityLevel) {
        this.visibilityLevel = visibilityLevel;
    }

    public Boolean getAutoCloseEnabled() {
        return autoCloseEnabled;
    }

    public void setAutoCloseEnabled(Boolean autoCloseEnabled) {
        this.autoCloseEnabled = autoCloseEnabled;
    }

    public Boolean getResultsVisibleBeforeClose() {
        return resultsVisibleBeforeClose;
    }

    public void setResultsVisibleBeforeClose(Boolean resultsVisibleBeforeClose) {
        this.resultsVisibleBeforeClose = resultsVisibleBeforeClose;
    }

    public Boolean getNotificationSent() {
        return notificationSent;
    }

    public void setNotificationSent(Boolean notificationSent) {
        this.notificationSent = notificationSent;
    }

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }

    public Integer getMaxVotesPerUser() {
        return maxVotesPerUser;
    }

    public void setMaxVotesPerUser(Integer maxVotesPerUser) {
        this.maxVotesPerUser = maxVotesPerUser;
    }

    public Boolean getRequiresAuthentication() {
        return requiresAuthentication;
    }

    public void setRequiresAuthentication(Boolean requiresAuthentication) {
        this.requiresAuthentication = requiresAuthentication;
    }

    public Boolean getAllowsAnonymousVoting() {
        return allowsAnonymousVoting;
    }

    public void setAllowsAnonymousVoting(Boolean allowsAnonymousVoting) {
        this.allowsAnonymousVoting = allowsAnonymousVoting;
    }

    public Long getViewCount() {
        return viewCount;
    }

    public void setViewCount(Long viewCount) {
        this.viewCount = viewCount;
    }

    public Long getShareCount() {
        return shareCount;
    }

    public void setShareCount(Long shareCount) {
        this.shareCount = shareCount;
    }

    public Long getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Long likeCount) {
        this.likeCount = likeCount;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    public Boolean getIsArchived() {
        return isArchived;
    }

    public void setIsArchived(Boolean isArchived) {
        this.isArchived = isArchived;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public void setLastActivityAt(LocalDateTime lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public List<PollOption> getPollOptions() {
        return pollOptions;
    }

    public void setPollOptions(List<PollOption> pollOptions) {
        this.pollOptions = pollOptions;
    }

    public List<Vote> getVotes() {
        return votes;
    }

    public void setVotes(List<Vote> votes) {
        this.votes = votes;
    }

    public List<Analytics> getAnalytics() {
        return analytics;
    }

    public void setAnalytics(List<Analytics> analytics) {
        this.analytics = analytics;
    }

    // Utility methods for collections
    public void addPollOption(PollOption option) {
        if (this.pollOptions == null) {
            this.pollOptions = new ArrayList<>();
        }
        this.pollOptions.add(option);
        option.setPoll(this);
    }

    public void removePollOption(PollOption option) {
        if (this.pollOptions != null) {
            this.pollOptions.remove(option);
            option.setPoll(null);
        }
    }

    public void addVote(Vote vote) {
        if (this.votes == null) {
            this.votes = new ArrayList<>();
        }
        this.votes.add(vote);
        vote.setPoll(this);
        updateTotalVotes();
    }

    public void removeVote(Vote vote) {
        if (this.votes != null) {
            this.votes.remove(vote);
            vote.setPoll(null);
            updateTotalVotes();
        }
    }

    // toString method
    @Override
    public String toString() {
        return "Poll{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", totalVotes=" + totalVotes +
                ", region='" + region + '\'' +
                ", category='" + category + '\'' +
                '}';
    }

    // equals and hashCode based on ID (inherited from BaseEntity)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Poll poll = (Poll) obj;
        return getId() != null && getId().equals(poll.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
