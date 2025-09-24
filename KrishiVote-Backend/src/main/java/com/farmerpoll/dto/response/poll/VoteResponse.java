package com.farmerpoll.dto.response.poll;

import com.farmerpoll.enums.VoteWeight;
import java.time.LocalDateTime;

public class VoteResponse {

    private Long id;
    private Long pollId;
    private String pollTitle;
    private Long farmerId;
    private String farmerName;
    private Long pollOptionId;
    private String pollOptionText;
    private String reason;
    private VoteWeight weight;
    private Double weightValue;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String deviceType;
    private String location;
    private Integer confidenceLevel;
    private boolean isActive;
    private boolean isAnonymous;
    private Long previousVoteId;
    private LocalDateTime changedAt;
    private String verificationStatus;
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
    public VoteResponse() {}

    // Helper methods
    public boolean isChanged() {
        return previousVoteId != null;
    }

    public boolean isExpertVote() {
        return VoteWeight.EXPERT.equals(this.weight);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPollId() {
        return pollId;
    }

    public void setPollId(Long pollId) {
        this.pollId = pollId;
    }

    public String getPollTitle() {
        return pollTitle;
    }

    public void setPollTitle(String pollTitle) {
        this.pollTitle = pollTitle;
    }

    public Long getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(Long farmerId) {
        this.farmerId = farmerId;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public VoteWeight getWeight() {
        return weight;
    }

    public void setWeight(VoteWeight weight) {
        this.weight = weight;
    }

    public Double getWeightValue() {
        return weightValue;
    }

    public void setWeightValue(Double weightValue) {
        this.weightValue = weightValue;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getConfidenceLevel() {
        return confidenceLevel;
    }

    public void setConfidenceLevel(Integer confidenceLevel) {
        this.confidenceLevel = confidenceLevel;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isAnonymous() {
        return isAnonymous;
    }

    public void setAnonymous(boolean anonymous) {
        isAnonymous = anonymous;
    }

    public Long getPreviousVoteId() {
        return previousVoteId;
    }

    public void setPreviousVoteId(Long previousVoteId) {
        this.previousVoteId = previousVoteId;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public CropInfo getCrop() {
        return crop;
    }

    public void setCrop(CropInfo crop) {
        this.crop = crop;
    }
}
