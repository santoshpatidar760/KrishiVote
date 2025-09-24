package com.farmerpoll.dto.response.search;

public class SearchSuggestionResponse {

    private String text;
    private String type;
    private Long count;
    private Double score;
    private String category;

    // Constructors
    public SearchSuggestionResponse() {}

    public SearchSuggestionResponse(String text, String type, Long count) {
        this.text = text;
        this.type = type;
        this.count = count;
    }

    // Getters and Setters
    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
