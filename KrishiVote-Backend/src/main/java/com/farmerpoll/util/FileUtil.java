package com.farmerpoll.util;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

@Component
public class FileUtil {

    private static final List<String> ALLOWED_IMAGE_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );

    private static final List<String> ALLOWED_DOCUMENT_EXTENSIONS = Arrays.asList(
            "pdf", "doc", "docx", "txt", "rtf", "odt"
    );

    private static final List<String> ALLOWED_SPREADSHEET_EXTENSIONS = Arrays.asList(
            "xls", "xlsx", "csv", "ods"
    );

    /**
     * Get file extension
     */
    public String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * Get file extension from MultipartFile
     */
    public String getFileExtension(MultipartFile file) {
        if (file == null || file.getOriginalFilename() == null) {
            return "";
        }
        return getFileExtension(file.getOriginalFilename());
    }

    /**
     * Get filename without extension
     */
    public String getFilenameWithoutExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return filename;
        }
        return filename.substring(0, filename.lastIndexOf("."));
    }

    /**
     * Generate unique filename
     */
    public String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String nameWithoutExt = getFilenameWithoutExtension(originalFilename);
        String timestamp = String.valueOf(System.currentTimeMillis());

        return nameWithoutExt + "_" + timestamp + "." + extension;
    }

    /**
     * Generate safe filename
     */
    public String generateSafeFilename(String filename) {
        if (filename == null) return "file";

        return filename.replaceAll("[^a-zA-Z0-9._-]", "_")
                .replaceAll("_{2,}", "_")
                .toLowerCase();
    }

    /**
     * Check if file extension is allowed
     */
    public boolean isAllowedExtension(String filename, List<String> allowedExtensions) {
        String extension = getFileExtension(filename);
        return allowedExtensions.contains(extension.toLowerCase());
    }

    /**
     * Check if file is an image
     */
    public boolean isImageFile(String filename) {
        return isAllowedExtension(filename, ALLOWED_IMAGE_EXTENSIONS);
    }

    /**
     * Check if file is a document
     */
    public boolean isDocumentFile(String filename) {
        return isAllowedExtension(filename, ALLOWED_DOCUMENT_EXTENSIONS);
    }

    /**
     * Check if file is a spreadsheet
     */
    public boolean isSpreadsheetFile(String filename) {
        return isAllowedExtension(filename, ALLOWED_SPREADSHEET_EXTENSIONS);
    }

    /**
     * Validate file size
     */
    public boolean isValidFileSize(long fileSize, long maxSize) {
        return fileSize > 0 && fileSize <= maxSize;
    }

    /**
     * Validate MultipartFile
     */
    public boolean isValidFile(MultipartFile file, List<String> allowedExtensions, long maxSize) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        return isAllowedExtension(file.getOriginalFilename(), allowedExtensions) &&
                isValidFileSize(file.getSize(), maxSize);
    }

    /**
     * Save file to directory
     */
    public String saveFile(MultipartFile file, String uploadDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String filename = generateUniqueFilename(file.getOriginalFilename());
        Path filePath = uploadPath.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }

    /**
     * Save file with custom name
     */
    public String saveFileWithName(MultipartFile file, String uploadDir, String customName) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty");
        }

        // Create directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Use custom name with original extension
        String extension = getFileExtension(file.getOriginalFilename());
        String filename = customName + (extension.isEmpty() ? "" : "." + extension);
        Path filePath = uploadPath.resolve(filename);

        // Save file
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }

    /**
     * Delete file
     */
    public boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Check if file exists
     */
    public boolean fileExists(String filePath) {
        return Files.exists(Paths.get(filePath));
    }

    /**
     * Get file size
     */
    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            return 0;
        }
    }

    /**
     * Get file content type
     */
    public String getContentType(String filename) {
        String extension = getFileExtension(filename);

        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "txt":
                return "text/plain";
            case "csv":
                return "text/csv";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * Calculate file checksum (MD5)
     */
    public String calculateChecksum(MultipartFile file) throws IOException {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (Exception e) {
            throw new IOException("Failed to create MD5 digest", e);
        }

        try (InputStream is = file.getInputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
        }

        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Calculate file checksum from path
     */
    public String calculateChecksum(String filePath) throws IOException {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (Exception e) {
            throw new IOException("Failed to create MD5 digest", e);
        }

        try (InputStream is = Files.newInputStream(Paths.get(filePath))) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                md.update(buffer, 0, bytesRead);
            }
        }

        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Convert bytes to human readable format
     */
    public String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.1f MB", bytes / (1024.0 * 1024));
        return String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024));
    }

    /**
     * Create directory if it doesn't exist
     */
    public boolean createDirectoryIfNotExists(String directoryPath) {
        try {
            Path path = Paths.get(directoryPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * List files in directory
     */
    public List<String> listFiles(String directoryPath) {
        List<String> files = new ArrayList<>();
        try {
            Files.list(Paths.get(directoryPath))
                    .filter(Files::isRegularFile)
                    .forEach(path -> files.add(path.getFileName().toString()));
        } catch (IOException e) {
            // Return empty list on error
        }
        return files;
    }

    /**
     * Copy file
     */
    public boolean copyFile(String sourcePath, String destinationPath) {
        try {
            Files.copy(Paths.get(sourcePath), Paths.get(destinationPath), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Move file
     */
    public boolean moveFile(String sourcePath, String destinationPath) {
        try {
            Files.move(Paths.get(sourcePath), Paths.get(destinationPath), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Read file content as string
     */
    public String readFileAsString(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    /**
     * Write string to file
     */
    public boolean writeStringToFile(String content, String filePath) {
        try {
            Files.write(Paths.get(filePath), content.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Get file creation time
     */
    public java.time.LocalDateTime getFileCreationTime(String filePath) {
        try {
            java.nio.file.attribute.BasicFileAttributes attrs = Files.readAttributes(Paths.get(filePath), java.nio.file.attribute.BasicFileAttributes.class);
            return java.time.LocalDateTime.ofInstant(attrs.creationTime().toInstant(), java.time.ZoneId.systemDefault());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Get file last modified time
     */
    public java.time.LocalDateTime getFileLastModifiedTime(String filePath) {
        try {
            java.nio.file.attribute.BasicFileAttributes attrs = Files.readAttributes(Paths.get(filePath), java.nio.file.attribute.BasicFileAttributes.class);
            return java.time.LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(), java.time.ZoneId.systemDefault());
        } catch (IOException e) {
            return null;
        }
    }
}
