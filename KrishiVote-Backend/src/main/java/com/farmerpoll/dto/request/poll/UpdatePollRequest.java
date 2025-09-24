package com.farmerpoll.dto.request.poll;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;

public class UpdatePollRequest {

    @Size(min = 5, max = 200, message = "Poll title must be between 5 and 200 characters")
    private String title;

    @Size(min = 10, max = 1000, message = "Poll description must be between 10 and 1000 characters")
    private String description;

    @Size(min = 5, max = 500, message = "Poll question must be between 5 and 500 characters")
    private String question;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private String region;

    private String category;

    private Boolean isPublic;

    private Boolean isFeatured;

    private Boolean allowMultipleVotes;

    private Boolean allowVoteChange;

    private String targetAudience;

    private Integer minimumVotesRequired;

    private String imageUrl;

    private String tags;

    private String visibilityLevel;

    private Boolean autoCloseEnabled;

    private Boolean resultsVisibleBeforeClose;

    private Integer priorityScore;

    // Constructors
    public UpdatePollRequest() {}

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

    public Integer getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(Integer priorityScore) {
        this.priorityScore = priorityScore;
    }
}
