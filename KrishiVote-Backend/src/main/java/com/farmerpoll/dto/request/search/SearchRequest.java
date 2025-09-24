package com.farmerpoll.dto.request.search;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class SearchRequest {

    @NotBlank(message = "Search query is required")
    @Size(min = 2, max = 255, message = "Search query must be between 2 and 255 characters")
    private String query;

    private String type; // polls, crops, users, farmers, all
    private Integer limit = 10;
    private Boolean exactMatch = false;

    // Getters and Setters
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
    public Boolean getExactMatch() { return exactMatch; }
    public void setExactMatch(Boolean exactMatch) { this.exactMatch = exactMatch; }
}
