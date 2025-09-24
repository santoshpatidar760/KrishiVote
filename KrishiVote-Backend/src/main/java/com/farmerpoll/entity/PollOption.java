package com.farmerpoll.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "poll_options")
public class PollOption extends BaseEntity {

    @NotNull(message = "Poll is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    private Poll poll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_id")
    private Crop crop;

    @NotBlank(message = "Option text is required")
    @Size(min = 1, max = 200, message = "Option text must be between 1 and 200 characters")
    @Column(name = "option_text", nullable = false, length = 200)
    private String optionText;

    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "Display order is required")
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @Column(name = "vote_count", nullable = false)
    private Long voteCount = 0L;

    @Column(name = "percentage", nullable = false)
    private Double percentage = 0.0;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "additional_info", length = 1000)
    private String additionalInfo;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "color_code", length = 7)
    private String colorCode;

    @Column(name = "icon", length = 50)
    private String icon;

    // Relationships
    @OneToMany(mappedBy = "pollOption", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Vote> votes = new ArrayList<>();

    // Constructors
    public PollOption() {}

    public PollOption(Poll poll, String optionText, Integer displayOrder) {
        this.poll = poll;
        this.optionText = optionText;
        this.displayOrder = displayOrder;
    }

    public PollOption(Poll poll, Crop crop, String optionText, Integer displayOrder) {
        this.poll = poll;
        this.crop = crop;
        this.optionText = optionText;
        this.displayOrder = displayOrder;
    }

    // Helper Methods
    public void incrementVoteCount() {
        this.voteCount++;
    }

    public void decrementVoteCount() {
        if (this.voteCount > 0) {
            this.voteCount--;
        }
    }

    public void calculatePercentage(Long totalVotes) {
        if (totalVotes > 0) {
            this.percentage = (this.voteCount.doubleValue() / totalVotes.doubleValue()) * 100.0;
        } else {
            this.percentage = 0.0;
        }
    }

    // Getters and Setters
    public Poll getPoll() {
        return poll;
    }

    public void setPoll(Poll poll) {
        this.poll = poll;
    }

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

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

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public Long getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(Long voteCount) {
        this.voteCount = voteCount;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public List<Vote> getVotes() {
        return votes;
    }

    public void setVotes(List<Vote> votes) {
        this.votes = votes;
    }
}
