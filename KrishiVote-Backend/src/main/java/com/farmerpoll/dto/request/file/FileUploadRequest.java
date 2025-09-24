package com.farmerpoll.dto.request.file;

import com.farmerpoll.enums.FileType;

import javax.validation.constraints.Size;
import java.util.List;

public class FileUploadRequest {

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @Size(max = 255, message = "Alt text cannot exceed 255 characters")
    private String altText;

    private FileType fileType;

    private Boolean isPublic = false;

    private List<String> tags;

    private String category;

    private String relatedEntityType;

    private Long relatedEntityId;

    private Boolean generateThumbnail = true;

    private Boolean compressImage = false;

    private Integer maxWidth;

    private Integer maxHeight;

    private Integer quality = 85;

    private java.time.LocalDateTime expiryDate;

    // Constructors
    public FileUploadRequest() {}

    public FileUploadRequest(String description, Boolean isPublic) {
        this.description = description;
        this.isPublic = isPublic;
    }

    // Getters and Setters
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAltText() {
        return altText;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public FileType getFileType() {
        return fileType;
    }

    public void setFileType(FileType fileType) {
        this.fileType = fileType;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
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

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public Long getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(Long relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }

    public Boolean getGenerateThumbnail() {
        return generateThumbnail;
    }

    public void setGenerateThumbnail(Boolean generateThumbnail) {
        this.generateThumbnail = generateThumbnail;
    }

    public Boolean getCompressImage() {
        return compressImage;
    }

    public void setCompressImage(Boolean compressImage) {
        this.compressImage = compressImage;
    }

    public Integer getMaxWidth() {
        return maxWidth;
    }

    public void setMaxWidth(Integer maxWidth) {
        this.maxWidth = maxWidth;
    }

    public Integer getMaxHeight() {
        return maxHeight;
    }

    public void setMaxHeight(Integer maxHeight) {
        this.maxHeight = maxHeight;
    }

    public Integer getQuality() {
        return quality;
    }

    public void setQuality(Integer quality) {
        this.quality = quality;
    }

    public java.time.LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(java.time.LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }
}
