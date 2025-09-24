package com.farmerpoll.dto.response.poll;

import com.farmerpoll.enums.PollStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PollResponse {

    private Long id;
    private String title;
    private String description;
    private String question;
    private PollStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String region;
    private String category;
    private Long totalVotes;
    private boolean isPublic;
    private boolean isFeatured;
    private boolean allowMultipleVotes;
    private boolean allowVoteChange;
    private String targetAudience;
    private Integer minimumVotesRequired;
    private String imageUrl;
    private String tags;
    private String visibilityLevel;
    private boolean autoCloseEnabled;
    private boolean resultsVisibleBeforeClose;
    private boolean notificationSent;
    private Integer priorityScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private CreatorInfo createdBy;
    private List<PollOptionInfo> options;
    private PollStatsInfo stats;
    private UserVoteInfo userVote;

    // Inner class for creator information
    public static class CreatorInfo {
        private Long id;
        private String username;
        private String fullName;
        private String avatar;

        // Constructors
        public CreatorInfo() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getAvatar() {
            return avatar;
        }

        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }
    }

    // Inner class for poll option information
    public static class PollOptionInfo {
        private Long id;
        private String optionText;
        private String description;
        private Integer displayOrder;
        private Long voteCount;
        private Double percentage;
        private String imageUrl;
        private String additionalInfo;
        private String colorCode;
        private String icon;
        private boolean isActive;
        private CropInfo crop;

        // Inner class for crop information
        public static class CropInfo {
            private Long id;
            private String name;
            private String scientificName;
            private String category;
            private String imageUrl;

            // Constructors
            public CropInfo() {}

            // Getters and Setters
            public Long getId() {
                return id;
            }

            public void setId(Long id) {
                this.id = id;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }

            public String getScientificName() {
                return scientificName;
            }

            public void setScientificName(String scientificName) {
                this.scientificName = scientificName;
            }

            public String getCategory() {
                return category;
            }

            public void setCategory(String category) {
                this.category = category;
            }

            public String getImageUrl() {
                return imageUrl;
            }

            public void setImageUrl(String imageUrl) {
                this.imageUrl = imageUrl;
            }
        }

        // Constructors
        public PollOptionInfo() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getOptionText() {
            return optionText;
        }

        public void setOptionText(String optionText) {
            this.optionText = optionText;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getDisplayOrder() {
            return displayOrder;
        }

        public void setDisplayOrder(Integer displayOrder) {
            this.displayOrder = displayOrder;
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

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getAdditionalInfo() {
            return additionalInfo;
        }

        public void setAdditionalInfo(String additionalInfo) {
            this.additionalInfo = additionalInfo;
        }

        public String getColorCode() {
            return colorCode;
        }

        public void setColorCode(String colorCode) {
            this.colorCode = colorCode;
        }

        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }

        public boolean isActive() {
            return isActive;
        }

        public void setActive(boolean active) {
            isActive = active;
        }

        public CropInfo getCrop() {
            return crop;
        }

        public void setCrop(CropInfo crop) {
            this.crop = crop;
        }
    }

    // Inner class for poll statistics
    public static class PollStatsInfo {
        private Long uniqueVoters;
        private Long totalVotes;
        private Long expertVotes;
        private Long normalVotes;
        private Double participationRate;
        private Double engagementScore;
        private String trendDirection;
        private Long durationHours;
        private Long remainingHours;

        // Constructors
        public PollStatsInfo() {}

        // Getters and Setters
        public Long getUniqueVoters() {
            return uniqueVoters;
        }

        public void setUniqueVoters(Long uniqueVoters) {
            this.uniqueVoters = uniqueVoters;
        }

        public Long getTotalVotes() {
            return totalVotes;
        }

        public void setTotalVotes(Long totalVotes) {
            this.totalVotes = totalVotes;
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

        public Double getParticipationRate() {
            return participationRate;
        }

        public void setParticipationRate(Double participationRate) {
            this.participationRate = participationRate;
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

        public Long getDurationHours() {
            return durationHours;
        }

        public void setDurationHours(Long durationHours) {
            this.durationHours = durationHours;
        }

        public Long getRemainingHours() {
            return remainingHours;
        }

        public void setRemainingHours(Long remainingHours) {
            this.remainingHours = remainingHours;
        }
    }

    // Inner class for user vote information
    public static class UserVoteInfo {
        private Long voteId;
        private Long pollOptionId;
        private String pollOptionText;
        private LocalDateTime votedAt;
        private String reason;
        private Integer confidenceLevel;
        private boolean isChanged;

        // Constructors
        public UserVoteInfo() {}

        // Getters and Setters
        public Long getVoteId() {
            return voteId;
        }

        public void setVoteId(Long voteId) {
            this.voteId = voteId;
        }

        public Long getPollOptionId() {
            return pollOptionId;
        }

        public void setPollOptionId(Long pollOptionId) {
            this.pollOptionId = pollOptionId;
        }

        public String getPollOptionText() {
            return pollOptionText;
        }

        public void setPollOptionText(String pollOptionText) {
            this.pollOptionText = pollOptionText;
        }

        public LocalDateTime getVotedAt() {
            return votedAt;
        }

        public void setVotedAt(LocalDateTime votedAt) {
            this.votedAt = votedAt;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public Integer getConfidenceLevel() {
            return confidenceLevel;
        }

        public void setConfidenceLevel(Integer confidenceLevel) {
            this.confidenceLevel = confidenceLevel;
        }

        public boolean isChanged() {
            return isChanged;
        }

        public void setChanged(boolean changed) {
            isChanged = changed;
        }
    }

    // Constructors
    public PollResponse() {}

    // Helper methods
    public boolean isActive() {
        return PollStatus.ACTIVE.equals(this.status);
    }

    public boolean canVote() {
        LocalDateTime now = LocalDateTime.now();
        return isActive() && now.isAfter(this.startDate) && now.isBefore(this.endDate);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public PollStatus getStatus() {
        return status;
    }

    public void setStatus(PollStatus status) {
        this.status = status;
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

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public boolean isFeatured() {
        return isFeatured;
    }

    public void setFeatured(boolean featured) {
        isFeatured = featured;
    }

    public boolean isAllowMultipleVotes() {
        return allowMultipleVotes;
    }

    public void setAllowMultipleVotes(boolean allowMultipleVotes) {
        this.allowMultipleVotes = allowMultipleVotes;
    }

    public boolean isAllowVoteChange() {
        return allowVoteChange;
    }

    public void setAllowVoteChange(boolean allowVoteChange) {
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

    public boolean isAutoCloseEnabled() {
        return autoCloseEnabled;
    }

    public void setAutoCloseEnabled(boolean autoCloseEnabled) {
        this.autoCloseEnabled = autoCloseEnabled;
    }

    public boolean isResultsVisibleBeforeClose() {
        return resultsVisibleBeforeClose;
    }

    public void setResultsVisibleBeforeClose(boolean resultsVisibleBeforeClose) {
        this.resultsVisibleBeforeClose = resultsVisibleBeforeClose;
    }

    public boolean isNotificationSent() {
        return notificationSent;
    }

    public void setNotificationSent(boolean notificationSent) {
        this.notificationSent = notificationSent;
    }

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public CreatorInfo getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(CreatorInfo createdBy) {
        this.createdBy = createdBy;
    }

    public List<PollOptionInfo> getOptions() {
        return options;
    }

    public void setOptions(List<PollOptionInfo> options) {
        this.options = options;
    }

    public PollStatsInfo getStats() {
        return stats;
    }

    public void setStats(PollStatsInfo stats) {
        this.stats = stats;
    }

    public UserVoteInfo getUserVote() {
        return userVote;
    }

    public void setUserVote(UserVoteInfo userVote) {
        this.userVote = userVote;
    }
}
