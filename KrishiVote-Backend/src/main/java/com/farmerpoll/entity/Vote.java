package com.farmerpoll.entity;

import com.farmerpoll.enums.VoteWeight;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "votes",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"poll_id", "farmer_id"},
                        name = "uk_poll_farmer")
        })
public class Vote extends BaseEntity {

    @NotNull(message = "Poll is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    private Poll poll;

    @NotNull(message = "Farmer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @NotNull(message = "Poll option is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_option_id", nullable = false)
    private PollOption pollOption;

    @Column(name = "reason", length = 500)
    private String reason;

    @NotNull(message = "Vote weight is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "weight", nullable = false, length = 20)
    private VoteWeight weight = VoteWeight.NORMAL;

    @Column(name = "weight_value", nullable = false)
    private Double weightValue = 1.0;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "device_type", length = 50)
    private String deviceType;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "confidence_level")
    private Integer confidenceLevel;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_anonymous", nullable = false)
    private Boolean isAnonymous = false;

    @Column(name = "previous_vote_id")
    private Long previousVoteId;

    @Column(name = "changed_at")
    private LocalDateTime changedAt;

    @Column(name = "verification_status", length = 20)
    private String verificationStatus = "VERIFIED";

    // Constructors
    public Vote() {
        this.timestamp = LocalDateTime.now();
    }

    public Vote(Poll poll, Farmer farmer, PollOption pollOption) {
        this();
        this.poll = poll;
        this.farmer = farmer;
        this.pollOption = pollOption;
    }

    public Vote(Poll poll, Farmer farmer, PollOption pollOption, String reason) {
        this(poll, farmer, pollOption);
        this.reason = reason;
    }

    // Helper Methods
    public boolean isExpertVote() {
        return VoteWeight.EXPERT.equals(this.weight);
    }

    public boolean isHighConfidence() {
        return this.confidenceLevel != null && this.confidenceLevel >= 80;
    }

    public boolean isChanged() {
        return this.previousVoteId != null;
    }

    public void changeVote(PollOption newOption, String newReason) {
        this.previousVoteId = this.getId();
        this.pollOption = newOption;
        this.reason = newReason;
        this.changedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public PollOption getPollOption() {
        return pollOption;
    }

    public void setPollOption(PollOption pollOption) {
        this.pollOption = pollOption;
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

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsAnonymous() {
        return isAnonymous;
    }

    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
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
}
