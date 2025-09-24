package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.file.FileUploadRequest;
import com.farmerpoll.dto.response.file.FileUploadResponse;
import com.farmerpoll.dto.response.file.FileListResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.FileMetadata;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.FileType;
import com.farmerpoll.exception.FileStorageException;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.repository.FileMetadataRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.mapper.FileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.util.StringUtils;
import org.springframework.scheduling.annotation.Async;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class FileStorageServiceImpl implements FileStorageService {

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FileMapper fileMapper;

    @Autowired
    private CacheService cacheService;

    @Value("${file.upload.dir:uploads}")
    private String uploadDir;

    @Value("${file.max-size:10485760}") // 10MB default
    private long maxFileSize;

    @Value("${file.allowed-types:jpg,jpeg,png,gif,pdf,doc,docx,txt}")
    private String allowedTypes;

    @Value("${app.url:http://localhost:8080}")
    private String appUrl;

    @Value("${file.image.max-width:1920}")
    private int maxImageWidth;

    @Value("${file.image.max-height:1080}")
    private int maxImageHeight;

    @Value("${file.thumbnail.size:300}")
    private int thumbnailSize;

    @Value("${file.storage.provider:local}")
    private String storageProvider; // local, s3, cloudinary, etc.

    // Supported image formats
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "bmp", "webp");
    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of("pdf", "doc", "docx", "txt", "csv", "xlsx");
    private static final Set<String> VIDEO_EXTENSIONS = Set.of("mp4", "avi", "mov", "wmv", "flv", "webm");

    // File paths
    private static final String AVATAR_PATH = "avatars";
    private static final String POLL_IMAGES_PATH = "polls";
    private static final String CROP_IMAGES_PATH = "crops";
    private static final String DOCUMENTS_PATH = "documents";
    private static final String THUMBNAILS_PATH = "thumbnails";

    @Override
    public FileUploadResponse uploadFile(MultipartFile file, Long userId, FileUploadRequest request) {
        validateFile(file);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        try {
            // Generate unique filename
            String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = getFileExtension(originalFilename);
            String storedFilename = generateUniqueFilename(originalFilename);

            // Determine file type
            FileType fileType = determineFileType(fileExtension);
            if (request != null && request.getFileType() != null) {
                fileType = request.getFileType();
            }

            // Create directory if not exists
            String subPath = getSubPath(fileType);
            Path uploadPath = createDirectoryIfNotExists(subPath);
            Path filePath = uploadPath.resolve(storedFilename);

            // Process image if needed
            if (isImageFile(fileExtension)) {
                processAndSaveImage(file, filePath, request);
            } else {
                // Save file directly
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            // Calculate file hash
            String fileHash = calculateFileHash(filePath);

            // Check for duplicates
            Optional<FileMetadata> existingFile = fileMetadataRepository.findByFileHash(fileHash);
            if (existingFile.isPresent() && !allowDuplicates()) {
                // Delete the newly uploaded file and return existing file info
                Files.deleteIfExists(filePath);
                return fileMapper.toFileUploadResponse(existingFile.get());
            }

            // Get file dimensions for images
            Integer width = null, height = null;
            if (isImageFile(fileExtension)) {
                Dimension dimensions = getImageDimensions(filePath);
                if (dimensions != null) {
                    width = dimensions.width;
                    height = dimensions.height;
                }
            }

            // Create file metadata
            FileMetadata fileMetadata = new FileMetadata();
            fileMetadata.setOriginalFilename(originalFilename);
            fileMetadata.setStoredFilename(storedFilename);
            fileMetadata.setContentType(file.getContentType());
            fileMetadata.setFileSize(file.getSize());
            fileMetadata.setUploadPath(subPath);
            fileMetadata.setFileType(fileType);
            fileMetadata.setIsPublic(request != null ? request.getIsPublic() : false);
            fileMetadata.setDescription(request != null ? request.getDescription() : null);
            fileMetadata.setAltText(request != null ? request.getAltText() : null);
            fileMetadata.setUploadedBy(user);
            fileMetadata.setFileHash(fileHash);
            fileMetadata.setWidth(width);
            fileMetadata.setHeight(height);
            fileMetadata.setIsProcessed(true);
            fileMetadata.setProcessingStatus("COMPLETED");
            fileMetadata.setDownloadCount(0L);
            fileMetadata.setCreatedAt(LocalDateTime.now());
            fileMetadata.setUpdatedAt(LocalDateTime.now());

            // Set additional metadata
            if (request != null) {
                fileMetadata.setTags(request.getTags() != null ? String.join(",", request.getTags()) : null);
                fileMetadata.setCategory(request.getCategory());
                fileMetadata.setRelatedEntityType(request.getRelatedEntityType());
                fileMetadata.setRelatedEntityId(request.getRelatedEntityId());
                fileMetadata.setExpiryDate(request.getExpiryDate());
            }

            // Save metadata
            fileMetadata = fileMetadataRepository.save(fileMetadata);

            // Generate thumbnail for images
            if (isImageFile(fileExtension) &&
                    (request == null || request.getGenerateThumbnail())) {
                generateThumbnailAsync(fileMetadata);
            }

            return fileMapper.toFileUploadResponse(fileMetadata);

        } catch (IOException e) {
            throw new FileStorageException("Failed to store file: " + file.getOriginalFilename(), e);
        }
    }

    @Override
    public FileUploadResponse uploadAvatar(MultipartFile file, Long userId) {
        validateImageFile(file);

        FileUploadRequest request = new FileUploadRequest();
        request.setDescription("User avatar");
        request.setIsPublic(true);
        request.setGenerateThumbnail(true);
        request.setCompressImage(true);
        request.setMaxWidth(300);
        request.setMaxHeight(300);
        request.setQuality(90);

        FileUploadResponse response = uploadFile(file, userId, request);

        // Update user avatar URL
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setAvatar(response.getFileUrl());
            userRepository.save(user);
        }

        return response;
    }

    @Override
    public FileUploadResponse uploadPollImage(MultipartFile file, Long pollId, Long userId) {
        validateImageFile(file);

        FileUploadRequest request = new FileUploadRequest();
        request.setDescription("Poll image");
        request.setIsPublic(true);
        request.setRelatedEntityType("POLL");
        request.setRelatedEntityId(pollId);
        request.setGenerateThumbnail(true);
        request.setCompressImage(true);
        request.setMaxWidth(maxImageWidth);
        request.setMaxHeight(maxImageHeight);
        request.setQuality(85);

        return uploadFile(file, userId, request);
    }

    @Override
    public FileUploadResponse uploadCropImage(MultipartFile file, Long cropId, Long userId) {
        validateImageFile(file);

        FileUploadRequest request = new FileUploadRequest();
        request.setDescription("Crop image");
        request.setIsPublic(true);
        request.setRelatedEntityType("CROP");
        request.setRelatedEntityId(cropId);
        request.setGenerateThumbnail(true);
        request.setCompressImage(true);
        request.setMaxWidth(800);
        request.setMaxHeight(600);
        request.setQuality(85);

        return uploadFile(file, userId, request);
    }

    @Override
    public FileUploadResponse uploadVerificationDocument(MultipartFile file, Long farmerId, Long userId) {
        validateDocumentFile(file);

        FileUploadRequest request = new FileUploadRequest();
        request.setDescription("Farmer verification document");
        request.setIsPublic(false);
        request.setRelatedEntityType("FARMER");
        request.setRelatedEntityId(farmerId);
        request.setFileType(FileType.DOCUMENT);

        return uploadFile(file, userId, request);
    }

    @Override
    public Resource downloadFile(String filename) {
        try {
            FileMetadata fileMetadata = fileMetadataRepository.findByStoredFilename(filename)
                    .orElseThrow(() -> new ResourceNotFoundException("File not found: " + filename));

            Path filePath = Paths.get(uploadDir)
                    .resolve(fileMetadata.getUploadPath())
                    .resolve(filename)
                    .normalize();

            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                // Increment download count
                incrementDownloadCount(fileMetadata);
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found or not readable: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new FileStorageException("File not found: " + filename, e);
        }
    }

    @Override
    public Resource downloadFileById(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));

        return downloadFile(fileMetadata.getStoredFilename());
    }

    @Override
    public FileUploadResponse getFileInfo(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));

        return fileMapper.toFileUploadResponse(fileMetadata);
    }

    @Override
    public PagedResponse<FileListResponse> getUserFiles(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Page<FileMetadata> files = fileMetadataRepository.findByUploadedByOrderByCreatedAtDesc(user, pageable);
        List<FileListResponse> fileResponses = files.getContent()
                .stream()
                .map(fileMapper::toFileListResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(fileResponses, files.getNumber(), files.getSize(), files.getTotalElements());
    }

    @Override
    public PagedResponse<FileListResponse> getFilesByType(FileType fileType, Pageable pageable) {
        Page<FileMetadata> files = fileMetadataRepository.findByFileTypeOrderByCreatedAtDesc(fileType, pageable);
        List<FileListResponse> fileResponses = files.getContent()
                .stream()
                .map(fileMapper::toFileListResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(fileResponses, files.getNumber(), files.getSize(), files.getTotalElements());
    }

    @Override
    public PagedResponse<FileListResponse> getPublicFiles(Pageable pageable) {
        Page<FileMetadata> files = fileMetadataRepository.findByIsPublicTrueOrderByCreatedAtDesc(pageable);
        List<FileListResponse> fileResponses = files.getContent()
                .stream()
                .map(fileMapper::toFileListResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(fileResponses, files.getNumber(), files.getSize(), files.getTotalElements());
    }

    @Override
    public ApiResponse deleteFile(Long fileId, Long userId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found with id: " + fileId));

        // Check ownership or admin privileges
        if (!fileMetadata.getUploadedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new BadRequestException("You don't have permission to delete this file");
        }

        try {
            // Delete physical file
            Path filePath = Paths.get(uploadDir)
                    .resolve(fileMetadata.getUploadPath())
                    .resolve(fileMetadata.getStoredFilename())
                    .normalize();

            Files.deleteIfExists(filePath);

            // Delete thumbnail if exists
            if (fileMetadata.getThumbnailUrl() != null) {
                String thumbnailFilename = extractFilenameFromUrl(fileMetadata.getThumbnailUrl());
                if (thumbnailFilename != null) {
                    Path thumbnailPath = Paths.get(uploadDir)
                            .resolve(THUMBNAILS_PATH)
                            .resolve(thumbnailFilename)
                            .normalize();
                    Files.deleteIfExists(thumbnailPath);
                }
            }

            // Delete metadata
            fileMetadataRepository.delete(fileMetadata);

            return ApiResponse.success("File deleted successfully");

        } catch (IOException e) {
            throw new FileStorageException("Failed to delete file", e);
        }
    }

    @Override
    public ApiResponse bulkDeleteFiles(List<Long> fileIds, Long userId) {
        int deletedCount = 0;
        for (Long fileId : fileIds) {
            try {
                deleteFile(fileId, userId);
                deletedCount++;
            } catch (Exception e) {
                // Log error but continue with next file
            }
        }

        return ApiResponse.success("Deleted " + deletedCount + " files successfully");
    }

    @Override
    public Object getFileStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // Basic counts
        stats.put("totalFiles", fileMetadataRepository.count());
        stats.put("totalSize", fileMetadataRepository.getTotalFileSize());
        stats.put("publicFiles", fileMetadataRepository.countByIsPublicTrue());
        stats.put("privateFiles", fileMetadataRepository.countByIsPublicFalse());

        // Files by type
        Map<String, Long> filesByType = new HashMap<>();
        for (FileType type : FileType.values()) {
            Long count = fileMetadataRepository.countByFileType(type);
            filesByType.put(type.name(), count);
        }
        stats.put("filesByType", filesByType);

        // Files by size ranges
        Map<String, Long> filesBySize = new HashMap<>();
        filesBySize.put("small (< 1MB)", fileMetadataRepository.countByFileSizeLessThan(1024 * 1024L));
        filesBySize.put("medium (1-10MB)", fileMetadataRepository.countByFileSizeBetween(1024 * 1024L, 10 * 1024 * 1024L));
        filesBySize.put("large (> 10MB)", fileMetadataRepository.countByFileSizeGreaterThan(10 * 1024 * 1024L));
        stats.put("filesBySize", filesBySize);

        // Recent uploads
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        stats.put("uploadsThisWeek", fileMetadataRepository.countByCreatedAtAfter(lastWeek));

        // Top uploaders
        List<Object[]> topUploaders = fileMetadataRepository.getTopUploaders(5);
        List<Map<String, Object>> uploaderStats = topUploaders.stream().map(row -> {
            Map<String, Object> uploader = new HashMap<>();
            uploader.put("userId", row[0]);
            uploader.put("username", row[1]);
            uploader.put("fileCount", row[2]);
            return uploader;
        }).collect(Collectors.toList());
        stats.put("topUploaders", uploaderStats);

        return stats;
    }

    @Override
    public String generatePresignedUrl(Long fileId, int expirationMinutes) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        // Generate temporary access token
        String token = generateTemporaryToken(fileId, expirationMinutes);

        // Cache the token
        String cacheKey = "file_token_" + token;
        cacheService.put(cacheKey, fileId, expirationMinutes * 60);

        return appUrl + "/api/files/download/secure/" + token;
    }

    @Override
    public Resource downloadFileWithToken(String token) {
        String cacheKey = "file_token_" + token;
        Long fileId = cacheService.get(cacheKey, Long.class);

        if (fileId == null) {
            throw new BadRequestException("Invalid or expired download token");
        }

        return downloadFileById(fileId);
    }

    @Override
    @Async("fileProcessingExecutor")
    public CompletableFuture<Void> processImageAsync(Long fileId) {
        return CompletableFuture.runAsync(() -> {
            try {
                FileMetadata fileMetadata = fileMetadataRepository.findById(fileId).orElse(null);
                if (fileMetadata == null || !isImageFile(getFileExtension(fileMetadata.getOriginalFilename()))) {
                    return;
                }

                fileMetadata.setProcessingStatus("PROCESSING");
                fileMetadataRepository.save(fileMetadata);

                // Process image (resize, optimize, etc.)
                Path filePath = Paths.get(uploadDir)
                        .resolve(fileMetadata.getUploadPath())
                        .resolve(fileMetadata.getStoredFilename());

                if (Files.exists(filePath)) {
                    // Generate thumbnail
                    generateThumbnail(fileMetadata);

                    // Update processing status
                    fileMetadata.setProcessingStatus("COMPLETED");
                    fileMetadata.setIsProcessed(true);
                    fileMetadata.setUpdatedAt(LocalDateTime.now());
                    fileMetadataRepository.save(fileMetadata);
                }

            } catch (Exception e) {
                // Update error status
                FileMetadata fileMetadata = fileMetadataRepository.findById(fileId).orElse(null);
                if (fileMetadata != null) {
                    fileMetadata.setProcessingStatus("FAILED");
                    fileMetadataRepository.save(fileMetadata);
                }
            }
        });
    }

    @Override
    public Object validateFileIntegrity(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        Map<String, Object> result = new HashMap<>();
        result.put("fileId", fileId);
        result.put("filename", fileMetadata.getStoredFilename());

        try {
            Path filePath = Paths.get(uploadDir)
                    .resolve(fileMetadata.getUploadPath())
                    .resolve(fileMetadata.getStoredFilename());

            if (!Files.exists(filePath)) {
                result.put("status", "FILE_MISSING");
                result.put("message", "Physical file not found");
                return result;
            }

            // Check file size
            long actualSize = Files.size(filePath);
            if (!actualSize.equals(fileMetadata.getFileSize())) {
                result.put("status", "SIZE_MISMATCH");
                result.put("expectedSize", fileMetadata.getFileSize());
                result.put("actualSize", actualSize);
                return result;
            }

            // Check file hash
            String actualHash = calculateFileHash(filePath);
            if (!actualHash.equals(fileMetadata.getFileHash())) {
                result.put("status", "HASH_MISMATCH");
                result.put("expectedHash", fileMetadata.getFileHash());
                result.put("actualHash", actualHash);
                return result;
            }

            result.put("status", "VALID");
            result.put("message", "File integrity verified");

        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("message", "Error validating file: " + e.getMessage());
        }

        return result;
    }

    @Override
    public ApiResponse cleanupExpiredFiles() {
        LocalDateTime now = LocalDateTime.now();
        List<FileMetadata> expiredFiles = fileMetadataRepository.findExpiredFiles(now);

        int deletedCount = 0;
        for (FileMetadata file : expiredFiles) {
            try {
                deletePhysicalFile(file);
                fileMetadataRepository.delete(file);
                deletedCount++;
            } catch (Exception e) {
                // Log error but continue
            }
        }

        return ApiResponse.success("Cleaned up " + deletedCount + " expired files");
    }

    @Override
    public ApiResponse optimizeStorage() {
        Map<String, Object> result = new HashMap<>();

        // Find and remove duplicate files
        int duplicatesRemoved = removeDuplicateFiles();
        result.put("duplicatesRemoved", duplicatesRemoved);

        // Compress large images
        int imagesOptimized = optimizeImages();
        result.put("imagesOptimized", imagesOptimized);

        // Remove orphaned thumbnails
        int orphanedThumbnailsRemoved = removeOrphanedThumbnails();
        result.put("orphanedThumbnailsRemoved", orphanedThumbnailsRemoved);

        // Calculate space saved
        long spaceSaved = calculateSpaceSaved();
        result.put("spaceSavedMB", spaceSaved / (1024 * 1024));

        return ApiResponse.success("Storage optimization completed", result);
    }

    @Override
    public Resource getThumbnail(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        if (fileMetadata.getThumbnailUrl() == null) {
            throw new ResourceNotFoundException("Thumbnail not available for this file");
        }

        String thumbnailFilename = extractFilenameFromUrl(fileMetadata.getThumbnailUrl());
        if (thumbnailFilename == null) {
            throw new ResourceNotFoundException("Invalid thumbnail URL");
        }

        try {
            Path thumbnailPath = Paths.get(uploadDir)
                    .resolve(THUMBNAILS_PATH)
                    .resolve(thumbnailFilename);

            Resource resource = new UrlResource(thumbnailPath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("Thumbnail file not found");
            }
        } catch (MalformedURLException e) {
            throw new FileStorageException("Invalid thumbnail path", e);
        }
    }

    @Override
    public Object getFilePreview(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found"));

        Map<String, Object> preview = new HashMap<>();
        preview.put("fileId", fileId);
        preview.put("filename", fileMetadata.getOriginalFilename());
        preview.put("fileType", fileMetadata.getFileType());
        preview.put("contentType", fileMetadata.getContentType());
        preview.put("fileSize", fileMetadata.getFileSize());
        preview.put("fileSizeFormatted", formatFileSize(fileMetadata.getFileSize()));

        String fileExtension = getFileExtension(fileMetadata.getOriginalFilename());

        if (isImageFile(fileExtension)) {
            preview.put("previewType", "image");
            preview.put("imageUrl", fileMetadata.getFileUrl());
            preview.put("thumbnailUrl", fileMetadata.getThumbnailUrl());
            preview.put("width", fileMetadata.getWidth());
            preview.put("height", fileMetadata.getHeight());
        } else if (isDocumentFile(fileExtension)) {
            preview.put("previewType", "document");
            preview.put("icon", getDocumentIcon(fileExtension));
        } else if (isVideoFile(fileExtension)) {
            preview.put("previewType", "video");
            preview.put("videoUrl", fileMetadata.getFileUrl());
        } else {
            preview.put("previewType", "generic");
            preview.put("icon", "file");
        }

        return preview;
    }

    @Override
    public List<String> getAllowedFileTypes() {
        return Arrays.asList(allowedTypes.split(","));
    }

    @Override
    public Object getUploadLimits() {
        Map<String, Object> limits = new HashMap<>();
        limits.put("maxFileSize", maxFileSize);
        limits.put("maxFileSizeFormatted", formatFileSize(maxFileSize));
        limits.put("allowedTypes", getAllowedFileTypes());
        limits.put("maxImageWidth", maxImageWidth);
        limits.put("maxImageHeight", maxImageHeight);
        limits.put("thumbnailSize", thumbnailSize);

        return limits;
    }

    // Private helper methods
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new BadRequestException("File size exceeds maximum allowed size of " + formatFileSize(maxFileSize));
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.contains("..")) {
            throw new BadRequestException("Invalid filename");
        }

        String fileExtension = getFileExtension(filename).toLowerCase();
        List<String> allowedExtensions = getAllowedFileTypes();

        if (!allowedExtensions.contains(fileExtension)) {
            throw new BadRequestException("File type not allowed. Allowed types: " + String.join(", ", allowedExtensions));
        }
    }

    private void validateImageFile(MultipartFile file) {
        validateFile(file);

        String fileExtension = getFileExtension(file.getOriginalFilename()).toLowerCase();
        if (!IMAGE_EXTENSIONS.contains(fileExtension)) {
            throw new BadRequestException("File must be an image. Allowed formats: " + String.join(", ", IMAGE_EXTENSIONS));
        }
    }

    private void validateDocumentFile(MultipartFile file) {
        validateFile(file);

        String fileExtension = getFileExtension(file.getOriginalFilename()).toLowerCase();
        if (!DOCUMENT_EXTENSIONS.contains(fileExtension)) {
            throw new BadRequestException("File must be a document. Allowed formats: " + String.join(", ", DOCUMENT_EXTENSIONS));
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }

    private FileType determineFileType(String fileExtension) {
        if (IMAGE_EXTENSIONS.contains(fileExtension)) {
            return FileType.IMAGE;
        } else if (VIDEO_EXTENSIONS.contains(fileExtension)) {
            return FileType.VIDEO;
        } else if (DOCUMENT_EXTENSIONS.contains(fileExtension)) {
            return FileType.DOCUMENT;
        } else {
            return FileType.OTHER;
        }
    }

    private String generateUniqueFilename(String originalFilename) {
        String fileExtension = getFileExtension(originalFilename);
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = UUID.randomUUID().toString().substring(0, 8);

        return timestamp + "_" + random + "." + fileExtension;
    }

    private String getSubPath(FileType fileType) {
        switch (fileType) {
            case IMAGE:
                return "images";
            case VIDEO:
                return "videos";
            case DOCUMENT:
                return DOCUMENTS_PATH;
            default:
                return "files";
        }
    }

    private Path createDirectoryIfNotExists(String subPath) throws IOException {
        Path uploadPath = Paths.get(uploadDir).resolve(subPath);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        return uploadPath;
    }

    private boolean isImageFile(String fileExtension) {
        return IMAGE_EXTENSIONS.contains(fileExtension.toLowerCase());
    }

    private boolean isDocumentFile(String fileExtension) {
        return DOCUMENT_EXTENSIONS.contains(fileExtension.toLowerCase());
    }

    private boolean isVideoFile(String fileExtension) {
        return VIDEO_EXTENSIONS.contains(fileExtension.toLowerCase());
    }

    private void processAndSaveImage(MultipartFile file, Path filePath, FileUploadRequest request) throws IOException {
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new FileStorageException("Invalid image file");
        }

        BufferedImage processedImage = originalImage;

        // Resize if needed
        if (request != null && (request.getMaxWidth() != null || request.getMaxHeight() != null)) {
            int targetWidth = request.getMaxWidth() != null ? request.getMaxWidth() : originalImage.getWidth();
            int targetHeight = request.getMaxHeight() != null ? request.getMaxHeight() : originalImage.getHeight();

            // Maintain aspect ratio
            Dimension newSize = calculateNewSize(originalImage.getWidth(), originalImage.getHeight(), targetWidth, targetHeight);
            processedImage = resizeImage(originalImage, newSize.width, newSize.height);
        }

        // Apply compression/quality
        float quality = 0.85f; // default quality
        if (request != null && request.getQuality() != null) {
            quality = request.getQuality() / 100.0f;
        }

        // Save processed image
        String formatName = getFileExtension(filePath.getFileName().toString());
        if ("jpg".equals(formatName) || "jpeg".equals(formatName)) {
            saveJpegImage(processedImage, filePath, quality);
        } else {
            ImageIO.write(processedImage, formatName, filePath.toFile());
        }
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();

        // Enable anti-aliasing for better quality
        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        graphics2D.dispose();

        return resizedImage;
    }

    private void saveJpegImage(BufferedImage image, Path filePath, float quality) throws IOException {
        Iterator<javax.imageio.ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        if (!writers.hasNext()) {
            throw new IllegalStateException("No writers found for JPEG format");
        }

        javax.imageio.ImageWriter writer = writers.next();
        javax.imageio.ImageWriteParam writeParam = writer.getDefaultWriteParam();

        if (writeParam.canWriteCompressed()) {
            writeParam.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
            writeParam.setCompressionQuality(quality);
        }

        try (FileOutputStream fos = new FileOutputStream(filePath.toFile());
             javax.imageio.stream.ImageOutputStream ios = ImageIO.createImageOutputStream(fos)) {

            writer.setOutput(ios);
            writer.write(null, new javax.imageio.IIOImage(image, null, null), writeParam);
        } finally {
            writer.dispose();
        }
    }

    private Dimension calculateNewSize(int originalWidth, int originalHeight, int maxWidth, int maxHeight) {
        double widthRatio = (double) maxWidth / originalWidth;
        double heightRatio = (double) maxHeight / originalHeight;
        double ratio = Math.min(widthRatio, heightRatio);

        int newWidth = (int) (originalWidth * ratio);
        int newHeight = (int) (originalHeight * ratio);

        return new Dimension(newWidth, newHeight);
    }

    private Dimension getImageDimensions(Path imagePath) {
        try {
            BufferedImage image = ImageIO.read(imagePath.toFile());
            if (image != null) {
                return new Dimension(image.getWidth(), image.getHeight());
            }
        } catch (IOException e) {
            // Log error but don't fail
        }
        return null;
    }

    private String calculateFileHash(Path filePath) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream is = Files.newInputStream(filePath);
                 DigestInputStream dis = new DigestInputStream(is, md)) {

                byte[] buffer = new byte[8192];
                while (dis.read(buffer) != -1) {
                    // Reading file to calculate hash
                }
            }

            byte[] hash = md.digest();
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException | IOException e) {
            throw new FileStorageException("Failed to calculate file hash", e);
        }
    }

    private boolean allowDuplicates() {
        return false; // Configure based on requirements
    }

    @Async("thumbnailExecutor")
    private CompletableFuture<Void> generateThumbnailAsync(FileMetadata fileMetadata) {
        return CompletableFuture.runAsync(() -> {
            try {
                generateThumbnail(fileMetadata);
            } catch (Exception e) {
                // Log error but don't fail
            }
        });
    }

    private void generateThumbnail(FileMetadata fileMetadata) {
        try {
            String fileExtension = getFileExtension(fileMetadata.getOriginalFilename());
            if (!isImageFile(fileExtension)) {
                return;
            }

            Path originalPath = Paths.get(uploadDir)
                    .resolve(fileMetadata.getUploadPath())
                    .resolve(fileMetadata.getStoredFilename());

            if (!Files.exists(originalPath)) {
                return;
            }

            // Create thumbnails directory
            Path thumbnailDir = createDirectoryIfNotExists(THUMBNAILS_PATH);

            // Generate thumbnail filename
            String thumbnailFilename = "thumb_" + fileMetadata.getStoredFilename();
            Path thumbnailPath = thumbnailDir.resolve(thumbnailFilename);

            // Read and resize image
            BufferedImage originalImage = ImageIO.read(originalPath.toFile());
            if (originalImage == null) {
                return;
            }

            // Calculate thumbnail dimensions
            Dimension thumbnailSize = calculateNewSize(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    this.thumbnailSize,
                    this.thumbnailSize
            );

            BufferedImage thumbnail = resizeImage(originalImage, thumbnailSize.width, thumbnailSize.height);

            // Save thumbnail
            ImageIO.write(thumbnail, fileExtension, thumbnailPath.toFile());

            // Update file metadata
            String thumbnailUrl = appUrl + "/api/files/thumbnail/" + fileMetadata.getId();
            fileMetadata.setThumbnailUrl(thumbnailUrl);
            fileMetadata.setUpdatedAt(LocalDateTime.now());
            fileMetadataRepository.save(fileMetadata);

        } catch (IOException e) {
            // Log error but don't fail the main upload process
        }
    }

    private void incrementDownloadCount(FileMetadata fileMetadata) {
        fileMetadata.setDownloadCount(fileMetadata.getDownloadCount() + 1);
        fileMetadata.setUpdatedAt(LocalDateTime.now());
        fileMetadataRepository.save(fileMetadata);
    }

    private boolean isAdmin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        return user != null && (user.getRole() == com.farmerpoll.enums.Role.ADMIN ||
                user.getRole() == com.farmerpoll.enums.Role.MODERATOR);
    }

    private String extractFilenameFromUrl(String url) {
        if (url == null) return null;
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private String generateTemporaryToken(Long fileId, int expirationMinutes) {
        String data = fileId + ":" + System.currentTimeMillis() + ":" + expirationMinutes;
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    private void deletePhysicalFile(FileMetadata fileMetadata) throws IOException {
        Path filePath = Paths.get(uploadDir)
                .resolve(fileMetadata.getUploadPath())
                .resolve(fileMetadata.getStoredFilename());
        Files.deleteIfExists(filePath);

        // Delete thumbnail if exists
        if (fileMetadata.getThumbnailUrl() != null) {
            String thumbnailFilename = extractFilenameFromUrl(fileMetadata.getThumbnailUrl());
            if (thumbnailFilename != null) {
                Path thumbnailPath = Paths.get(uploadDir)
                        .resolve(THUMBNAILS_PATH)
                        .resolve(thumbnailFilename);
                Files.deleteIfExists(thumbnailPath);
            }
        }
    }

    private int removeDuplicateFiles() {
        List<Object[]> duplicates = fileMetadataRepository.findDuplicateFiles();
        int removedCount = 0;

        for (Object[] duplicate : duplicates) {
            String fileHash = (String) duplicate[0];
            Long count = (Long) duplicate[1];

            if (count > 1) {
                List<FileMetadata> duplicateFiles = fileMetadataRepository.findByFileHashOrderByCreatedAt(fileHash);
                // Keep the first file, delete the rest
                for (int i = 1; i < duplicateFiles.size(); i++) {
                    try {
                        deletePhysicalFile(duplicateFiles.get(i));
                        fileMetadataRepository.delete(duplicateFiles.get(i));
                        removedCount++;
                    } catch (Exception e) {
                        // Log error but continue
                    }
                }
            }
        }

        return removedCount;
    }

    private int optimizeImages() {
        // Find large images that can be optimized
        List<FileMetadata> largeImages = fileMetadataRepository.findLargeImages(5 * 1024 * 1024L); // > 5MB
        int optimizedCount = 0;

        for (FileMetadata image : largeImages) {
            try {
                // Re-compress image with lower quality
                Path imagePath = Paths.get(uploadDir)
                        .resolve(image.getUploadPath())
                        .resolve(image.getStoredFilename());

                if (Files.exists(imagePath)) {
                    BufferedImage bufferedImage = ImageIO.read(imagePath.toFile());
                    if (bufferedImage != null) {
                        saveJpegImage(bufferedImage, imagePath, 0.7f); // 70% quality

                        // Update file size
                        long newSize = Files.size(imagePath);
                        image.setFileSize(newSize);
                        fileMetadataRepository.save(image);
                        optimizedCount++;
                    }
                }
            } catch (Exception e) {
                // Log error but continue
            }
        }

        return optimizedCount;
    }

    private int removeOrphanedThumbnails() {
        try {
            Path thumbnailDir = Paths.get(uploadDir).resolve(THUMBNAILS_PATH);
            if (!Files.exists(thumbnailDir)) {
                return 0;
            }

            int removedCount = 0;
            List<String> thumbnailFilenames = fileMetadataRepository.getAllThumbnailFilenames();
            Set<String> validThumbnails = new HashSet<>(thumbnailFilenames);

            try (var stream = Files.list(thumbnailDir)) {
                List<Path> thumbnailFiles = stream.collect(Collectors.toList());

                for (Path thumbnailFile : thumbnailFiles) {
                    String filename = thumbnailFile.getFileName().toString();
                    if (!validThumbnails.contains(filename)) {
                        Files.deleteIfExists(thumbnailFile);
                        removedCount++;
                    }
                }
            }

            return removedCount;
        } catch (IOException e) {
            return 0;
        }
    }

    private long calculateSpaceSaved() {
        // This would track space saved from optimization operations
        return 0L; // Placeholder implementation
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    private String getDocumentIcon(String fileExtension) {
        switch (fileExtension.toLowerCase()) {
            case "pdf": return "file-pdf";
            case "doc":
            case "docx": return "file-word";
            case "xls":
            case "xlsx": return "file-excel";
            case "ppt":
            case "pptx": return "file-powerpoint";
            case "txt": return "file-text";
            case "csv": return "file-csv";
            default: return "file";
        }
    }
}
