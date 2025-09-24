package com.farmerpoll.entity;

import com.farmerpoll.enums.FileType;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@Table(name = "file_metadata")
public class FileMetadata extends BaseEntity {

    @NotBlank(message = "Original filename is required")
    @Size(min = 1, max = 255, message = "Original filename must be between 1 and 255 characters")
    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @NotBlank(message = "Stored filename is required")
    @Size(min = 1, max = 255, message = "Stored filename must be between 1 and 255 characters")
    @Column(name = "stored_filename", nullable = false, unique = true, length = 255)
    private String storedFilename;

    @NotBlank(message = "Content type is required")
    @Size(min = 1, max = 100, message = "Content type must be between 1 and 100 characters")
    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @NotNull(message = "File size is required")
    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @NotBlank(message = "Upload path is required")
    @Size(min = 1, max = 500, message = "Upload path must be between 1 and 500 characters")
    @Column(name = "upload_path", nullable = false, length = 500)
    private String uploadPath;

    @NotNull(message = "Uploaded by user is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @NotNull(message = "File type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "file_type", nullable = false, length = 20)
    private FileType fileType;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = false;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "alt_text", length = 255)
    private String altText;

    @Column(name = "file_hash", length = 64)
    private String fileHash;

    @Column(name = "download_count", nullable = false)
    private Long downloadCount = 0L;

    @Column(name = "is_processed", nullable = false)
    private Boolean isProcessed = false;

    @Column(name = "processing_status", length = 50)
    private String processingStatus = "PENDING";

    @Column(name = "thumbnail_path", length = 500)
    private String thumbnailPath;

    @Column(name = "compressed_path", length = 500)
    private String compressedPath;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "metadata_json", length = 2000)
    private String metadataJson;

    @Column(name = "tags", length = 500)
    private String tags;

    @Column(name = "is_archived", nullable = false)
    private Boolean isArchived = false;

    @Column(name = "virus_scan_status", length = 20)
    private String virusScanStatus = "PENDING";

    @Column(name = "virus_scan_result", length = 100)
    private String virusScanResult;

    @Column(name = "expiry_date")
    private java.time.LocalDateTime expiryDate;

    @Column(name = "access_count", nullable = false)
    private Long accessCount = 0L;

    @Column(name = "last_accessed_at")
    private java.time.LocalDateTime lastAccessedAt;

    // Constructors
    public FileMetadata() {}

    public FileMetadata(String originalFilename, String storedFilename, String contentType, Long fileSize, String uploadPath, User uploadedBy, FileType fileType) {
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.uploadPath = uploadPath;
        this.uploadedBy = uploadedBy;
        this.fileType = fileType;
    }

    // Helper Methods
    public boolean isImage() {
        return FileType.IMAGE.equals(this.fileType) ||
                this.contentType.startsWith("image/");
    }

    public boolean isVideo() {
        return FileType.VIDEO.equals(this.fileType) ||
                this.contentType.startsWith("video/");
    }

    public boolean isDocument() {
        return FileType.DOCUMENT.equals(this.fileType) ||
                this.contentType.startsWith("application/") ||
                this.contentType.startsWith("text/");
    }

    public boolean isExpired() {
        return this.expiryDate != null &&
                java.time.LocalDateTime.now().isAfter(this.expiryDate);
    }

    public boolean isProcessingComplete() {
        return this.isProcessed && "COMPLETED".equals(this.processingStatus);
    }

    public boolean isVirusFree() {
        return "CLEAN".equals(this.virusScanResult);
    }

    public String getFileExtension() {
        if (this.originalFilename != null && this.originalFilename.contains(".")) {
            return this.originalFilename.substring(this.originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }
        return "";
    }

    public String getFileSizeFormatted() {
        if (this.fileSize == null) return "0 B";

        long bytes = this.fileSize;
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    public void incrementDownloadCount() {
        this.downloadCount++;
    }

    public void incrementAccessCount() {
        this.accessCount++;
        this.lastAccessedAt = java.time.LocalDateTime.now();
    }

    public void markAsProcessed() {
        this.isProcessed = true;
        this.processingStatus = "COMPLETED";
    }

    // Getters and Setters
    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public String getStoredFilename() {
        return storedFilename;
    }

    public void setStoredFilename(String storedFilename) {
        this.storedFilename = storedFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getUploadPath() {
        return uploadPath;
    }

    public void setUploadPath(String uploadPath) {
        this.uploadPath = uploadPath;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(User uploadedBy) {
        this.uploadedBy = uploadedBy;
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

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public Long getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Long downloadCount) {
        this.downloadCount = downloadCount;
    }

    public Boolean getIsProcessed() {
        return isProcessed;
    }

    public void setIsProcessed(Boolean isProcessed) {
        this.isProcessed = isProcessed;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public String getCompressedPath() {
        return compressedPath;
    }

    public void setCompressedPath(String compressedPath) {
        this.compressedPath = compressedPath;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getMetadataJson() {
        return metadataJson;
    }

    public void setMetadataJson(String metadataJson) {
        this.metadataJson = metadataJson;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Boolean getIsArchived() {
        return isArchived;
    }

    public void setIsArchived(Boolean isArchived) {
        this.isArchived = isArchived;
    }

    public String getVirusScanStatus() {
        return virusScanStatus;
    }

    public void setVirusScanStatus(String virusScanStatus) {
        this.virusScanStatus = virusScanStatus;
    }

    public String getVirusScanResult() {
        return virusScanResult;
    }

    public void setVirusScanResult(String virusScanResult) {
        this.virusScanResult = virusScanResult;
    }

    public java.time.LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(java.time.LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Long getAccessCount() {
        return accessCount;
    }

    public void setAccessCount(Long accessCount) {
        this.accessCount = accessCount;
    }

    public java.time.LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(java.time.LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }
}
