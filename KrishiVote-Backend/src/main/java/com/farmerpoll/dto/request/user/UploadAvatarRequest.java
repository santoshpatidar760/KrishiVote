package com.farmerpoll.dto.request.user;

import javax.validation.constraints.Size;

public class UploadAvatarRequest {

    @Size(max = 255, message = "Alt text cannot exceed 255 characters")
    private String altText;

    private Boolean cropToSquare = true;

    private Integer targetSize = 300;

    private Integer quality = 90;

    // Constructors
    public UploadAvatarRequest() {}

    // Getters and Setters
    public String getAltText() {
        return altText;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public Boolean getCropToSquare() {
        return cropToSquare;
    }

    public void setCropToSquare(Boolean cropToSquare) {
        this.cropToSquare = cropToSquare;
    }

    public Integer getTargetSize() {
        return targetSize;
    }

    public void setTargetSize(Integer targetSize) {
        this.targetSize = targetSize;
    }

    public Integer getQuality() {
        return quality;
    }

    public void setQuality(Integer quality) {
        this.quality = quality;
    }
}
