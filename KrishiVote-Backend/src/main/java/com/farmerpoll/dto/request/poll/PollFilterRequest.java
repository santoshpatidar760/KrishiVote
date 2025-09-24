package com.farmerpoll.dto.request.poll;

import com.farmerpoll.enums.PollStatus;
import java.time.LocalDateTime;
import java.util.List;

public class PollFilterRequest {

    private List<PollStatus> statuses;

    private String region;

    private String category;

    private Boolean isPublic;

    private Boolean isFeatured;

    private LocalDateTime startDateFrom;

    private LocalDateTime startDateTo;

    private LocalDateTime endDateFrom;

    private LocalDateTime endDateTo;

    private Long createdBy;

    private Long minVotes;

    private Long maxVotes;

    private String searchTerm;

    private List<String> tags;

    private String sortBy = "createdAt";

    private String sortDirection = "desc";

    // Constructors
    public PollFilterRequest() {}

    // Getters and Setters
    public List<PollStatus> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<PollStatus> statuses) {
        this.statuses = statuses;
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

    public LocalDateTime getStartDateFrom() {
        return startDateFrom;
    }

    public void setStartDateFrom(LocalDateTime startDateFrom) {
        this.startDateFrom = startDateFrom;
    }

    public LocalDateTime getStartDateTo() {
        return startDateTo;
    }

    public void setStartDateTo(LocalDateTime startDateTo) {
        this.startDateTo = startDateTo;
    }

    public LocalDateTime getEndDateFrom() {
        return endDateFrom;
    }

    public void setEndDateFrom(LocalDateTime endDateFrom) {
        this.endDateFrom = endDateFrom;
    }

    public LocalDateTime getEndDateTo() {
        return endDateTo;
    }

    public void setEndDateTo(LocalDateTime endDateTo) {
        this.endDateTo = endDateTo;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getMinVotes() {
        return minVotes;
    }

    public void setMinVotes(Long minVotes) {
        this.minVotes = minVotes;
    }

    public Long getMaxVotes() {
        return maxVotes;
    }

    public void setMaxVotes(Long maxVotes) {
        this.maxVotes = maxVotes;
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
