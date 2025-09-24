package com.farmerpoll.dto.response.analytics;

import java.util.Map;

public class AnalyticsResponse {

    private Object data;
    private String type;
    private Map<String, Object> metadata;
    private java.time.LocalDateTime generatedAt;

    // Constructors
    public AnalyticsResponse() {
        this.generatedAt = java.time.LocalDateTime.now();
    }

    // Getters and Setters
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    public java.time.LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(java.time.LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
