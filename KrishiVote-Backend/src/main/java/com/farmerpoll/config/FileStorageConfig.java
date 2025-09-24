package com.farmerpoll.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;
import java.util.List;
import java.util.Arrays;

@Configuration
@ConfigurationProperties(prefix = "file")
public class FileStorageConfig {

    private Upload upload = new Upload();
    private Image image = new Image();
    private Storage storage = new Storage();

    @PostConstruct
    public void init() {
        // Create upload directories if they don't exist
        createDirectoryIfNotExists(upload.getDir());
        createDirectoryIfNotExists(upload.getDir() + "/avatars");
        createDirectoryIfNotExists(upload.getDir() + "/polls");
        createDirectoryIfNotExists(upload.getDir() + "/crops");
        createDirectoryIfNotExists(upload.getDir() + "/documents");
        createDirectoryIfNotExists(upload.getDir() + "/thumbnails");
    }

    private void createDirectoryIfNotExists(String path) {
        File directory = new File(path);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    // Nested classes for configuration groups
    public static class Upload {
        private String dir = "uploads";
        private long maxSize = 10485760; // 10MB
        private List<String> allowedTypes = Arrays.asList(
                "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt", "csv", "xlsx"
        );

        // Getters and Setters
        public String getDir() { return dir; }
        public void setDir(String dir) { this.dir = dir; }
        public long getMaxSize() { return maxSize; }
        public void setMaxSize(long maxSize) { this.maxSize = maxSize; }
        public List<String> getAllowedTypes() { return allowedTypes; }
        public void setAllowedTypes(List<String> allowedTypes) { this.allowedTypes = allowedTypes; }
    }

    public static class Image {
        private int maxWidth = 1920;
        private int maxHeight = 1080;
        private int thumbnailSize = 300;
        private int quality = 85;
        private boolean compressImages = true;

        // Getters and Setters
        public int getMaxWidth() { return maxWidth; }
        public void setMaxWidth(int maxWidth) { this.maxWidth = maxWidth; }
        public int getMaxHeight() { return maxHeight; }
        public void setMaxHeight(int maxHeight) { this.maxHeight = maxHeight; }
        public int getThumbnailSize() { return thumbnailSize; }
        public void setThumbnailSize(int thumbnailSize) { this.thumbnailSize = thumbnailSize; }
        public int getQuality() { return quality; }
        public void setQuality(int quality) { this.quality = quality; }
        public boolean isCompressImages() { return compressImages; }
        public void setCompressImages(boolean compressImages) { this.compressImages = compressImages; }
    }

    public static class Storage {
        private String provider = "local"; // local, s3, cloudinary
        private boolean enableCleanup = true;
        private int cleanupIntervalHours = 24;
        private int retentionDays = 30;

        // Getters and Setters
        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public boolean isEnableCleanup() { return enableCleanup; }
        public void setEnableCleanup(boolean enableCleanup) { this.enableCleanup = enableCleanup; }
        public int getCleanupIntervalHours() { return cleanupIntervalHours; }
        public void setCleanupIntervalHours(int cleanupIntervalHours) { this.cleanupIntervalHours = cleanupIntervalHours; }
        public int getRetentionDays() { return retentionDays; }
        public void setRetentionDays(int retentionDays) { this.retentionDays = retentionDays; }
    }

    // Main class getters and setters
    public Upload getUpload() { return upload; }
    public void setUpload(Upload upload) { this.upload = upload; }
    public Image getImage() { return image; }
    public void setImage(Image image) { this.image = image; }
    public Storage getStorage() { return storage; }
    public void setStorage(Storage storage) { this.storage = storage; }
}
