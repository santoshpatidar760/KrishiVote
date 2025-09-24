package com.farmerpoll.dto.request.poll;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

public class VoteRequest {

    @NotNull(message = "Poll ID is required")
    private Long pollId;

    @NotNull(message = "Poll option ID is required")
    private Long pollOptionId;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    @Min(value = 1, message = "Confidence level must be between 1 and 100")
    @Max(value = 100, message = "Confidence level must be between 1 and 100")
    private Integer confidenceLevel;

    private Boolean isAnonymous = false;

    private String location;

    private String deviceType;

    // Constructors
    public VoteRequest() {}

    public VoteRequest(Long pollId, Long pollOptionId) {
        this.pollId = pollId;
        this.pollOptionId = pollOptionId;
    }

    public VoteRequest(Long pollId, Long pollOptionId, String reason) {
        this.pollId = pollId;
        this.pollOptionId = pollOptionId;
        this.reason = reason;
    }

    // Getters and Setters
    public Long getPollId() {
        return pollId;
    }

    public void setPollId(Long pollId) {
        this.pollId = pollId;
    }

    public Long getPollOptionId() {
        return pollOptionId;
    }

    public void setPollOptionId(Long pollOptionId) {
        this.pollOptionId = pollOptionId;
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

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }
}
