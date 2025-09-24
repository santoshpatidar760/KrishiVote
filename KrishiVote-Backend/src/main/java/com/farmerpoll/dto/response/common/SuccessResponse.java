package com.farmerpoll.dto.response.common;

import java.time.LocalDateTime;

public class SuccessResponse {

    private boolean success = true;
    private String message;
    private LocalDateTime timestamp;

    // Constructors
    public SuccessResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public SuccessResponse(String message) {
        this();
        this.message = message;
    }

    // Static factory methods
    public static SuccessResponse of(String message) {
        return new SuccessResponse(message);
    }

    public static SuccessResponse created(String entityName) {
        return new SuccessResponse(entityName + " created successfully");
    }

    public static SuccessResponse updated(String entityName) {
        return new SuccessResponse(entityName + " updated successfully");
    }

    public static SuccessResponse deleted(String entityName) {
        return new SuccessResponse(entityName + " deleted successfully");
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
