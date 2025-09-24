package com.farmerpoll.enums;

import java.util.Arrays;
import java.util.List;

public enum FileType {
    IMAGE("Image", "Image files",
            Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "svg"),
            10485760L, "🖼️"), // 10MB

    DOCUMENT("Document", "Document files",
            Arrays.asList("pdf", "doc", "docx", "txt", "rtf", "odt"),
            52428800L, "📄"), // 50MB

    VIDEO("Video", "Video files",
            Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "webm", "mkv"),
            104857600L, "🎥"), // 100MB

    AUDIO("Audio", "Audio files",
            Arrays.asList("mp3", "wav", "flac", "aac", "ogg", "m4a"),
            20971520L, "🎵"), // 20MB

    SPREADSHEET("Spreadsheet", "Spreadsheet files",
            Arrays.asList("xls", "xlsx", "csv", "ods"),
            20971520L, "📊"), // 20MB

    PRESENTATION("Presentation", "Presentation files",
            Arrays.asList("ppt", "pptx", "odp"),
            52428800L, "📈"), // 50MB

    ARCHIVE("Archive", "Compressed archive files",
            Arrays.asList("zip", "rar", "7z", "tar", "gz"),
            104857600L, "📦"), // 100MB

    OTHER("Other", "Other file types",
            Arrays.asList(),
            10485760L, "📎"); // 10MB

    private final String displayName;
    private final String description;
    private final List<String> allowedExtensions;
    private final Long maxSizeBytes;
    private final String emoji;

    FileType(String displayName, String description, List<String> allowedExtensions, Long maxSizeBytes, String emoji) {
        this.displayName = displayName;
        this.description = description;
        this.allowedExtensions = allowedExtensions;
        this.maxSizeBytes = maxSizeBytes;
        this.emoji = emoji;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getAllowedExtensions() {
        return allowedExtensions;
    }

    public Long getMaxSizeBytes() {
        return maxSizeBytes;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public String getMaxSizeFormatted() {
        long bytes = maxSizeBytes;
        if (bytes < 1024 * 1024) {
            return (bytes / 1024) + " KB";
        }
        return (bytes / (1024 * 1024)) + " MB";
    }

    public boolean isAllowedExtension(String extension) {
        if (extension == null) return false;
        return allowedExtensions.contains(extension.toLowerCase());
    }

    public boolean isValidSize(Long fileSize) {
        return fileSize != null && fileSize <= maxSizeBytes;
    }

    public boolean requiresProcessing() {
        return this == IMAGE || this == VIDEO;
    }

    public boolean canHaveThumbnail() {
        return this == IMAGE || this == VIDEO || this == DOCUMENT;
    }

    public boolean isMediaFile() {
        return this == IMAGE || this == VIDEO || this == AUDIO;
    }

    public static FileType fromExtension(String extension) {
        if (extension == null) return OTHER;

        String ext = extension.toLowerCase().replace(".", "");

        for (FileType type : values()) {
            if (type.isAllowedExtension(ext)) {
                return type;
            }
        }
        return OTHER;
    }

    public static FileType fromContentType(String contentType) {
        if (contentType == null) return OTHER;

        String ct = contentType.toLowerCase();

        if (ct.startsWith("image/")) return IMAGE;
        if (ct.startsWith("video/")) return VIDEO;
        if (ct.startsWith("audio/")) return AUDIO;
        if (ct.contains("pdf") || ct.contains("document") || ct.contains("text")) return DOCUMENT;
        if (ct.contains("spreadsheet") || ct.contains("csv")) return SPREADSHEET;
        if (ct.contains("presentation")) return PRESENTATION;
        if (ct.contains("zip") || ct.contains("archive")) return ARCHIVE;

        return OTHER;
    }

    public static FileType fromString(String type) {
        for (FileType ft : FileType.values()) {
            if (ft.name().equalsIgnoreCase(type)) {
                return ft;
            }
        }
        throw new IllegalArgumentException("Unknown file type: " + type);
    }
}
