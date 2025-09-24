package com.farmerpoll.dto.request.poll;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Future;
import java.time.LocalDateTime;
import java.util.List;

public class CreatePollRequest {

    @NotBlank(message = "Poll title is required")
    @Size(min = 5, max = 200, message = "Poll title must be between 5 and 200 characters")
    private String title;

    @NotBlank(message = "Poll description is required")
    @Size(min = 10, max = 1000, message = "Poll description must be between 10 and 1000 characters")
    private String description;

    @NotBlank(message = "Poll question is required")
    @Size(min = 5, max = 500, message = "Poll question must be between 5 and 500 characters")
    private String question;

    @NotNull(message = "Start date is required")
    private LocalDateTime startDate;

    @NotNull(message = "End date is required")
    @Future(message = "End date must be in the future")
    private LocalDateTime endDate;

    private String region;

    private String category;

    private Boolean isPublic = true;

    private Boolean isFeatured = false;

    private Boolean allowMultipleVotes = false;

    private Boolean allowVoteChange = true;

    private String targetAudience;

    private Integer minimumVotesRequired = 1;

    private String imageUrl;

    private String tags;

    private String visibilityLevel = "PUBLIC";

    private Boolean autoCloseEnabled = true;

    private Boolean resultsVisibleBeforeClose = true;

    private Integer priorityScore = 0;

    @NotEmpty(message = "Poll must have at least one option")
    @Size(min = 2, max = 10, message = "Poll must have between 2 and 10 options")
    @Valid
    private List<PollOptionRequest> options;

    // Inner class for poll options
    public static class PollOptionRequest {

        @NotBlank(message = "Option text is required")
        @Size(min = 1, max = 200, message = "Option text must be between 1 and 200 characters")
        private String optionText;

        private String description;

        private Long cropId;

        @NotNull(message = "Display order is required")
        private Integer displayOrder;

        private String imageUrl;

        private String additionalInfo;

        private String colorCode;

        private String icon;

        // Constructors
        public PollOptionRequest() {}

        // Getters and Setters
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

        public Long getCropId() {
            return cropId;
        }

        public void setCropId(Long cropId) {
            this.cropId = cropId;
        }

        public Integer getDisplayOrder() {
            return displayOrder;
        }

        public void setDisplayOrder(Integer displayOrder) {
            this.displayOrder = displayOrder;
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
    }

    // Constructors
    public CreatePollRequest() {}

    // Validation methods
    public boolean isValidDateRange() {
        return startDate != null && endDate != null && endDate.isAfter(startDate);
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

    public List<PollOptionRequest> getOptions() {
        return options;
    }

    public void setOptions(List<PollOptionRequest> options) {
        this.options = options;
    }
}
