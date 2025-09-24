package com.farmerpoll.dto.request.search;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AdvancedSearchRequest {

    @NotBlank(message = "Search query is required")
    @Size(min = 1, max = 500, message = "Search query must be between 1 and 500 characters")
    private String query;

    private String entityType;

    private List<String> includeFields;

    private List<String> excludeFields;

    private Map<String, Object> fieldFilters;

    private String location;

    private Double latitude;

    private Double longitude;

    private Double radiusKm;

    private LocalDateTime dateFrom;

    private LocalDateTime dateTo;

    private String dateField = "createdAt";

    private List<String> tags;

    private String category;

    private String status;

    private Boolean isActive;

    private Boolean isFeatured;

    private String createdBy;

    private Double minRating;

    private Double maxRating;

    private Integer minVotes;

    private Integer maxVotes;

    private String language = "en";

    private Boolean fuzzySearch = false;

    private Double similarityThreshold = 0.7;

    private Boolean highlightResults = true;

    private Integer maxHighlightLength = 150;

    private String sortBy = "relevance";

    private String sortDirection = "desc";

    private List<String> secondarySorts;

    private Map<String, Object> aggregations;

    private Map<String, Object> facets;

    // Constructors
    public AdvancedSearchRequest() {}

    public AdvancedSearchRequest(String query, String entityType) {
        this.query = query;
        this.entityType = entityType;
    }

    // Getters and Setters
    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public List<String> getIncludeFields() {
        return includeFields;
    }

    public void setIncludeFields(List<String> includeFields) {
        this.includeFields = includeFields;
    }

    public List<String> getExcludeFields() {
        return excludeFields;
    }

    public void setExcludeFields(List<String> excludeFields) {
        this.excludeFields = excludeFields;
    }

    public Map<String, Object> getFieldFilters() {
        return fieldFilters;
    }

    public void setFieldFilters(Map<String, Object> fieldFilters) {
        this.fieldFilters = fieldFilters;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getRadiusKm() {
        return radiusKm;
    }

    public void setRadiusKm(Double radiusKm) {
        this.radiusKm = radiusKm;
    }

    public LocalDateTime getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDateTime dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDateTime getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDateTime dateTo) {
        this.dateTo = dateTo;
    }

    public String getDateField() {
        return dateField;
    }

    public void setDateField(String dateField) {
        this.dateField = dateField;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Double getMinRating() {
        return minRating;
    }

    public void setMinRating(Double minRating) {
        this.minRating = minRating;
    }

    public Double getMaxRating() {
        return maxRating;
    }

    public void setMaxRating(Double maxRating) {
        this.maxRating = maxRating;
    }

    public Integer getMinVotes() {
        return minVotes;
    }

    public void setMinVotes(Integer minVotes) {
        this.minVotes = minVotes;
    }

    public Integer getMaxVotes() {
        return maxVotes;
    }

    public void setMaxVotes(Integer maxVotes) {
        this.maxVotes = maxVotes;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public Boolean getFuzzySearch() {
        return fuzzySearch;
    }

    public void setFuzzySearch(Boolean fuzzySearch) {
        this.fuzzySearch = fuzzySearch;
    }

    public Double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public void setSimilarityThreshold(Double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }

    public Boolean getHighlightResults() {
        return highlightResults;
    }

    public void setHighlightResults(Boolean highlightResults) {
        this.highlightResults = highlightResults;
    }

    public Integer getMaxHighlightLength() {
        return maxHighlightLength;
    }

    public void setMaxHighlightLength(Integer maxHighlightLength) {
        this.maxHighlightLength = maxHighlightLength;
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

    public List<String> getSecondarySorts() {
        return secondarySorts;
    }

    public void setSecondarySorts(List<String> secondarySorts) {
        this.secondarySorts = secondarySorts;
    }

    public Map<String, Object> getAggregations() {
        return aggregations;
    }

    public void setAggregations(Map<String, Object> aggregations) {
        this.aggregations = aggregations;
    }

    public Map<String, Object> getFacets() {
        return facets;
    }

    public void setFacets(Map<String, Object> facets) {
        this.facets = facets;
    }
}
