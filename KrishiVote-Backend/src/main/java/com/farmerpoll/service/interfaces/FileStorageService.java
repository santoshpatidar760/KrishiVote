package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.file.FileUploadRequest;
import com.farmerpoll.dto.response.file.FileUploadResponse;
import com.farmerpoll.dto.response.file.FileListResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.FileMetadata;
import com.farmerpoll.enums.FileType;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface FileStorageService {

    /**
     * Upload single file
     */
    FileUploadResponse uploadFile(MultipartFile file, Long uploadedBy, String description);

    /**
     * Upload multiple files
     */
    List<FileUploadResponse> uploadFiles(List<MultipartFile> files, Long uploadedBy, String description);

    /**
     * Upload file with custom path
     */
    FileUploadResponse uploadFileToPath(MultipartFile file, String customPath, Long uploadedBy);

    /**
     * Upload avatar/profile image
     */
    FileUploadResponse uploadAvatar(MultipartFile file, Long userId);

    /**
     * Upload crop image
     */
    FileUploadResponse uploadCropImage(MultipartFile file, Long cropId, Long uploadedBy);

    /**
     * Upload poll image
     */
    FileUploadResponse uploadPollImage(MultipartFile file, Long pollId, Long uploadedBy);

    /**
     * Upload verification document
     */
    FileUploadResponse uploadVerificationDocument(MultipartFile file, Long farmerId, Long uploadedBy);

    /**
     * Get file by ID
     */
    FileMetadata getFileById(Long fileId);

    /**
     * Get file by stored filename
     */
    FileMetadata getFileByStoredFilename(String storedFilename);

    /**
     * Download file
     */
    Resource downloadFile(Long fileId, Long userId);

    /**
     * Download file by filename
     */
    Resource downloadFileByName(String storedFilename, Long userId);

    /**
     * Get file stream
     */
    InputStream getFileStream(Long fileId, Long userId);

    /**
     * Get file URL
     */
    String getFileUrl(Long fileId);

    /**
     * Get public file URL
     */
    String getPublicFileUrl(String storedFilename);

    /**
     * Get thumbnail URL
     */
    String getThumbnailUrl(Long fileId);

    /**
     * Delete file
     */
    ApiResponse deleteFile(Long fileId, Long userId);

    /**
     * Delete file permanently
     */
    ApiResponse deleteFilePermanently(Long fileId, Long userId);

    /**
     * Archive file
     */
    ApiResponse archiveFile(Long fileId, Long userId);

    /**
     * Restore archived file
     */
    ApiResponse restoreArchivedFile(Long fileId, Long userId);

    /**
     * Get user files
     */
    PagedResponse<FileMetadata> getUserFiles(Long userId, Pageable pageable);

    /**
     * Get files by type
     */
    PagedResponse<FileMetadata> getFilesByType(FileType fileType, Long userId, Pageable pageable);

    /**
     * Get public files
     */
    PagedResponse<FileMetadata> getPublicFiles(Pageable pageable);

    /**
     * Search files
     */
    PagedResponse<FileMetadata> searchFiles(String searchTerm, Long userId, Pageable pageable);

    /**
     * Get recent files
     */
    List<FileMetadata> getRecentFiles(Long userId, Integer limit);

    /**
     * Get large files
     */
    List<FileMetadata> getLargeFiles(Long minSizeBytes, Long userId);

    /**
     * Get files by tags
     */
    List<FileMetadata> getFilesByTags(List<String> tags, Long userId);

    /**
     * Generate thumbnail
     */
    ApiResponse generateThumbnail(Long fileId);

    /**
     * Generate compressed version
     */
    ApiResponse generateCompressedVersion(Long fileId);

    /**
     * Process image
     */
    ApiResponse processImage(Long fileId, String operations);

    /**
     * Scan file for virus
     */
    ApiResponse scanFileForVirus(Long fileId);

    /**
     * Validate file
     */
    boolean validateFile(MultipartFile file, FileType expectedType);

    /**
     * Check file permissions
     */
    boolean hasFileAccess(Long fileId, Long userId);

    /**
     * Update file metadata
     */
    ApiResponse updateFileMetadata(Long fileId, String description, List<String> tags, Long userId);

    /**
     * Mark file as public
     */
    ApiResponse makeFilePublic(Long fileId, Long userId);

    /**
     * Mark file as private
     */
    ApiResponse makeFilePrivate(Long fileId, Long userId);

    /**
     * Get file statistics
     */
    Object getFileStatistics(Long userId);

    /**
     * Get storage usage
     */
    Object getStorageUsage(Long userId);

    /**
     * Get system storage statistics
     */
    Object getSystemStorageStatistics();

    /**
     * Cleanup expired files
     */
    ApiResponse cleanupExpiredFiles();

    /**
     * Cleanup unused files
     */
    ApiResponse cleanupUnusedFiles();

    /**
     * Get file access logs
     */
    Object getFileAccessLogs(Long fileId);

    /**
     * Track file access
     */
    void trackFileAccess(Long fileId, Long userId, String accessType);

    /**
     * Export files metadata
     */
    Object exportFilesMetadata(Long userId, String format);

    /**
     * Bulk file operations
     */
    ApiResponse bulkDeleteFiles(List<Long> fileIds, Long userId);

    /**
     * Bulk archive files
     */
    ApiResponse bulkArchiveFiles(List<Long> fileIds, Long userId);

    /**
     * Get duplicate files
     */
    List<List<FileMetadata>> findDuplicateFiles(Long userId);

    /**
     * Optimize storage
     */
    ApiResponse optimizeStorage();
}
