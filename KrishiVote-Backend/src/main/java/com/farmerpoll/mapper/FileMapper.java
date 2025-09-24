package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.file.FileUploadRequest;
import com.farmerpoll.dto.response.file.FileUploadResponse;
import com.farmerpoll.dto.response.file.FileListResponse;
import com.farmerpoll.entity.FileMetadata;
import com.farmerpoll.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class FileMapper {

    /**
     * Convert FileMetadata entity to FileUploadResponse DTO
     */
    public FileUploadResponse toFileUploadResponse(FileMetadata fileMetadata) {
        if (fileMetadata == null) {
            return null;
        }

        FileUploadResponse response = new FileUploadResponse();
        response.setId(fileMetadata.getId());
        response.setOriginalName(fileMetadata.getOriginalName());
        response.setStoredName(fileMetadata.getStoredName());
        response.setFilePath(fileMetadata.getFilePath());
        response.setFileUrl(fileMetadata.getFileUrl());
        response.setFileType(fileMetadata.getFileType());
        response.setContentType(fileMetadata.getContentType());
        response.setFileSize(fileMetadata.getFileSize());
        response.setChecksum(fileMetadata.getChecksum());
        response.setUploadedBy(fileMetadata.getUploadedBy().getId());
        response.setUploaderName(fileMetadata.getUploadedBy().getFullName());
        response.setCategory(fileMetadata.getCategory());
        response.setDescription(fileMetadata.getDescription());
        response.setIsPublic(fileMetadata.getIsPublic());
        response.setRelatedEntityType(fileMetadata.getRelatedEntityType());
        response.setRelatedEntityId(fileMetadata.getRelatedEntityId());
        response.setDownloadCount(fileMetadata.getDownloadCount());
        response.setExpiresAt(fileMetadata.getExpiresAt());
        response.setCreatedAt(fileMetadata.getCreatedAt());
        response.setUpdatedAt(fileMetadata.getUpdatedAt());

        return response;
    }

    /**
     * Convert FileMetadata entity to FileListResponse DTO
     */
    public FileListResponse toFileListResponse(FileMetadata fileMetadata) {
        if (fileMetadata == null) {
            return null;
        }

        FileListResponse response = new FileListResponse();
        response.setId(fileMetadata.getId());
        response.setOriginalName(fileMetadata.getOriginalName());
        response.setFileType(fileMetadata.getFileType());
        response.setFileSize(fileMetadata.getFileSize());
        response.setCategory(fileMetadata.getCategory());
        response.setIsPublic(fileMetadata.getIsPublic());
        response.setDownloadCount(fileMetadata.getDownloadCount());
        response.setUploaderName(fileMetadata.getUploadedBy().getFullName());
        response.setCreatedAt(fileMetadata.getCreatedAt());

        return response;
    }

    /**
     * Convert FileUploadRequest to FileMetadata entity
     */
    public FileMetadata toFileMetadata(FileUploadRequest request, User uploadedBy,
                                       String originalName, String storedName, String filePath, String fileUrl,
                                       String fileType, String contentType, Long fileSize, String checksum) {

        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setOriginalName(originalName);
        fileMetadata.setStoredName(storedName);
        fileMetadata.setFilePath(filePath);
        fileMetadata.setFileUrl(fileUrl);
        fileMetadata.setFileType(fileType);
        fileMetadata.setContentType(contentType);
        fileMetadata.setFileSize(fileSize);
        fileMetadata.setChecksum(checksum);
        fileMetadata.setUploadedBy(uploadedBy);
        fileMetadata.setCategory(request != null ? request.getCategory() : null);
        fileMetadata.setDescription(request != null ? request.getDescription() : null);
        fileMetadata.setIsPublic(request != null ? request.getIsPublic() : false);
        fileMetadata.setRelatedEntityType(request != null ? request.getRelatedEntityType() : null);
        fileMetadata.setRelatedEntityId(request != null ? request.getRelatedEntityId() : null);
        fileMetadata.setDownloadCount(0);
        fileMetadata.setExpiresAt(request != null ? request.getExpiresAt() : null);

        return fileMetadata;
    }

    /**
     * Update FileMetadata entity from FileUploadRequest
     */
    public void updateFileMetadataFromRequest(FileMetadata fileMetadata, FileUploadRequest request) {
        if (fileMetadata == null || request == null) {
            return;
        }

        if (request.getCategory() != null) {
            fileMetadata.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            fileMetadata.setDescription(request.getDescription());
        }
        if (request.getIsPublic() != null) {
            fileMetadata.setIsPublic(request.getIsPublic());
        }
        if (request.getRelatedEntityType() != null) {
            fileMetadata.setRelatedEntityType(request.getRelatedEntityType());
        }
        if (request.getRelatedEntityId() != null) {
            fileMetadata.setRelatedEntityId(request.getRelatedEntityId());
        }
        if (request.getExpiresAt() != null) {
            fileMetadata.setExpiresAt(request.getExpiresAt());
        }
    }

    /**
     * Create avatar file metadata
     */
    public FileMetadata createAvatarFileMetadata(User uploadedBy, String originalName,
                                                 String storedName, String filePath, String fileUrl, String fileType,
                                                 String contentType, Long fileSize, String checksum) {

        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setOriginalName(originalName);
        fileMetadata.setStoredName(storedName);
        fileMetadata.setFilePath(filePath);
        fileMetadata.setFileUrl(fileUrl);
        fileMetadata.setFileType(fileType);
        fileMetadata.setContentType(contentType);
        fileMetadata.setFileSize(fileSize);
        fileMetadata.setChecksum(checksum);
        fileMetadata.setUploadedBy(uploadedBy);
        fileMetadata.setCategory("avatar");
        fileMetadata.setDescription("User avatar image");
        fileMetadata.setIsPublic(true);
        fileMetadata.setRelatedEntityType("User");
        fileMetadata.setRelatedEntityId(uploadedBy.getId());
        fileMetadata.setDownloadCount(0);

        return fileMetadata;
    }

    /**
     * Create document file metadata
     */
    public FileMetadata createDocumentFileMetadata(User uploadedBy, String originalName,
                                                   String storedName, String filePath, String fileUrl, String fileType,
                                                   String contentType, Long fileSize, String checksum, String documentType,
                                                   Long relatedEntityId) {

        FileMetadata fileMetadata = new FileMetadata();
        fileMetadata.setOriginalName(originalName);
        fileMetadata.setStoredName(storedName);
        fileMetadata.setFilePath(filePath);
        fileMetadata.setFileUrl(fileUrl);
        fileMetadata.setFileType(fileType);
        fileMetadata.setContentType(contentType);
        fileMetadata.setFileSize(fileSize);
        fileMetadata.setChecksum(checksum);
        fileMetadata.setUploadedBy(uploadedBy);
        fileMetadata.setCategory("document");
        fileMetadata.setDescription(documentType + " document");
        fileMetadata.setIsPublic(false);
        fileMetadata.setRelatedEntityType(documentType);
        fileMetadata.setRelatedEntityId(relatedEntityId);
        fileMetadata.setDownloadCount(0);

        return fileMetadata;
    }

    /**
     * Convert list of FileMetadata entities to list of FileUploadResponse DTOs
     */
    public List<FileUploadResponse> toFileUploadResponseList(List<FileMetadata> fileMetadataList) {
        if (fileMetadataList == null) {
            return null;
        }

        return fileMetadataList.stream()
                .map(this::toFileUploadResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of FileMetadata entities to list of FileListResponse DTOs
     */
    public List<FileListResponse> toFileListResponseList(List<FileMetadata> fileMetadataList) {
        if (fileMetadataList == null) {
            return null;
        }

        return fileMetadataList.stream()
                .map(this::toFileListResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create file statistics response
     */
    public java.util.Map<String, Object> createFileStatisticsResponse(
            long totalFiles, long totalSize, java.util.Map<String, Long> filesByType,
            java.util.Map<String, Long> filesByCategory, java.util.Map<String, Long> uploadsByMonth) {

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("totalFiles", totalFiles);
        response.put("totalSize", totalSize);
        response.put("filesByType", filesByType);
        response.put("filesByCategory", filesByCategory);
        response.put("uploadsByMonth", uploadsByMonth);
        response.put("generatedAt", java.time.LocalDateTime.now());

        return response;
    }
}
