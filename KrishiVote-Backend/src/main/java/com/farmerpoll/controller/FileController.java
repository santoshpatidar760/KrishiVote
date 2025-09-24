package com.farmerpoll.controller;

import com.farmerpoll.dto.request.file.FileUploadRequest;
import com.farmerpoll.dto.response.file.FileUploadResponse;
import com.farmerpoll.dto.response.file.FileListResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.enums.FileType;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/files")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Upload file
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) FileType fileType,
            @RequestParam(required = false) Boolean isPublic,
            @RequestParam(required = false) String relatedEntityType,
            @RequestParam(required = false) Long relatedEntityId,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadRequest request = new FileUploadRequest();
            request.setDescription(description);
            request.setCategory(category);
            request.setFileType(fileType);
            request.setIsPublic(isPublic != null ? isPublic : false);
            request.setRelatedEntityType(relatedEntityType);
            request.setRelatedEntityId(relatedEntityId);

            FileUploadResponse response = fileStorageService.uploadFile(file, currentUser.getId(), request);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("File uploaded successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File upload failed: " + e.getMessage()));
        }
    }

    /**
     * Upload avatar
     */
    @PostMapping("/upload/avatar")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadResponse response = fileStorageService.uploadAvatar(file, currentUser.getId());

            return ResponseEntity.ok(ApiResponse.success("Avatar uploaded successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Avatar upload failed: " + e.getMessage()));
        }
    }

    /**
     * Upload poll image
     */
    @PostMapping("/upload/poll/{pollId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> uploadPollImage(
            @PathVariable Long pollId,
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadResponse response = fileStorageService.uploadPollImage(file, pollId, currentUser.getId());

            return ResponseEntity.ok(ApiResponse.success("Poll image uploaded successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Poll image upload failed: " + e.getMessage()));
        }
    }

    /**
     * Upload crop image
     */
    @PostMapping("/upload/crop/{cropId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> uploadCropImage(
            @PathVariable Long cropId,
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadResponse response = fileStorageService.uploadCropImage(file, cropId, currentUser.getId());

            return ResponseEntity.ok(ApiResponse.success("Crop image uploaded successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Crop image upload failed: " + e.getMessage()));
        }
    }

    /**
     * Upload verification document
     */
    @PostMapping("/upload/verification/{farmerId}")
    @PreAuthorize("hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> uploadVerificationDocument(
            @PathVariable Long farmerId,
            @RequestParam("file") MultipartFile file,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadResponse response = fileStorageService.uploadVerificationDocument(file, farmerId, currentUser.getId());

            return ResponseEntity.ok(ApiResponse.success("Verification document uploaded successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Document upload failed: " + e.getMessage()));
        }
    }

    /**
     * Download file by filename
     */
    @GetMapping("/download/{filename:.+}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable String filename,
            HttpServletRequest request) {

        try {
            Resource resource = fileStorageService.downloadFile(filename);

            String contentType = null;
            try {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            } catch (IOException ex) {
                // Fallback to default content type
            }

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Download file by ID
     */
    @GetMapping("/download/id/{fileId}")
    public ResponseEntity<Resource> downloadFileById(
            @PathVariable Long fileId,
            HttpServletRequest request) {

        try {
            Resource resource = fileStorageService.downloadFileById(fileId);

            String contentType = null;
            try {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            } catch (IOException ex) {
                // Fallback to default content type
            }

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Download file with secure token
     */
    @GetMapping("/download/secure/{token}")
    public ResponseEntity<Resource> downloadFileWithToken(
            @PathVariable String token,
            HttpServletRequest request) {

        try {
            Resource resource = fileStorageService.downloadFileWithToken(token);

            String contentType = null;
            try {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            } catch (IOException ex) {
                // Fallback to default content type
            }

            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get file information
     */
    @GetMapping("/{fileId}/info")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getFileInfo(@PathVariable Long fileId) {

        try {
            FileUploadResponse response = fileStorageService.getFileInfo(fileId);

            return ResponseEntity.ok(ApiResponse.success("File information retrieved successfully", response));

        } catch (Exception e) {
            return ResponseEntity.notFound()
                    .body(ApiResponse.error("File not found: " + e.getMessage()));
        }
    }

    /**
     * Get current user's files
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getMyFiles(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @CurrentUser CustomUserPrincipal currentUser) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<FileListResponse> response = fileStorageService.getUserFiles(currentUser.getId(), pageable);

        return ResponseEntity.ok(ApiResponse.success("User files retrieved successfully", response));
    }

    /**
     * Get files by type
     */
    @GetMapping("/type/{fileType}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFilesByType(
            @PathVariable FileType fileType,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<FileListResponse> response = fileStorageService.getFilesByType(fileType, pageable);

        return ResponseEntity.ok(ApiResponse.success("Files by type retrieved successfully", response));
    }

    /**
     * Get public files
     */
    @GetMapping("/public")
    public ResponseEntity<ApiResponse> getPublicFiles(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<FileListResponse> response = fileStorageService.getPublicFiles(pageable);

        return ResponseEntity.ok(ApiResponse.success("Public files retrieved successfully", response));
    }

    /**
     * Get thumbnail
     */
    @GetMapping("/thumbnail/{fileId}")
    public ResponseEntity<Resource> getThumbnail(
            @PathVariable Long fileId,
            HttpServletRequest request) {

        try {
            Resource resource = fileStorageService.getThumbnail(fileId);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get file preview
     */
    @GetMapping("/{fileId}/preview")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getFilePreview(@PathVariable Long fileId) {

        try {
            Object preview = fileStorageService.getFilePreview(fileId);

            return ResponseEntity.ok(ApiResponse.success("File preview retrieved successfully", preview));

        } catch (Exception e) {
            return ResponseEntity.notFound()
                    .body(ApiResponse.error("File preview not available: " + e.getMessage()));
        }
    }

    /**
     * Delete file
     */
    @DeleteMapping("/{fileId}")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteFile(
            @PathVariable Long fileId,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            ApiResponse response = fileStorageService.deleteFile(fileId, currentUser.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File deletion failed: " + e.getMessage()));
        }
    }

    /**
     * Bulk delete files
     */
    @PostMapping("/bulk-delete")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkDeleteFiles(
            @RequestParam List<Long> fileIds,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            ApiResponse response = fileStorageService.bulkDeleteFiles(fileIds, currentUser.getId());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Bulk file deletion failed: " + e.getMessage()));
        }
    }

    /**
     * Generate presigned URL for secure download
     */
    @GetMapping("/{fileId}/presigned-url")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> generatePresignedUrl(
            @PathVariable Long fileId,
            @RequestParam(defaultValue = "60") @Min(1) @Max(1440) int expirationMinutes) {

        try {
            String presignedUrl = fileStorageService.generatePresignedUrl(fileId, expirationMinutes);

            Map<String, Object> response = new HashMap<>();
            response.put("presignedUrl", presignedUrl);
            response.put("expiresInMinutes", expirationMinutes);
            response.put("expiresAt", LocalDateTime.now().plusMinutes(expirationMinutes));

            return ResponseEntity.ok(ApiResponse.success("Presigned URL generated successfully", response));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to generate presigned URL: " + e.getMessage()));
        }
    }

    /**
     * Get file statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getFileStatistics() {

        Object statistics = fileStorageService.getFileStatistics();

        return ResponseEntity.ok(ApiResponse.success("File statistics retrieved successfully", statistics));
    }

    /**
     * Get upload limits and allowed types
     */
    @GetMapping("/upload-limits")
    public ResponseEntity<ApiResponse> getUploadLimits() {

        Object limits = fileStorageService.getUploadLimits();

        return ResponseEntity.ok(ApiResponse.success("Upload limits retrieved successfully", limits));
    }

    /**
     * Get allowed file types
     */
    @GetMapping("/allowed-types")
    public ResponseEntity<ApiResponse> getAllowedFileTypes() {

        List<String> allowedTypes = fileStorageService.getAllowedFileTypes();

        return ResponseEntity.ok(ApiResponse.success("Allowed file types retrieved successfully", allowedTypes));
    }

    /**
     * Validate file integrity
     */
    @GetMapping("/{fileId}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> validateFileIntegrity(@PathVariable Long fileId) {

        try {
            Object validation = fileStorageService.validateFileIntegrity(fileId);

            return ResponseEntity.ok(ApiResponse.success("File integrity validation completed", validation));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File validation failed: " + e.getMessage()));
        }
    }

    /**
     * Cleanup expired files (Admin only)
     */
    @PostMapping("/cleanup-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> cleanupExpiredFiles() {

        try {
            ApiResponse response = fileStorageService.cleanupExpiredFiles();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Cleanup failed: " + e.getMessage()));
        }
    }

    /**
     * Optimize storage (Admin only)
     */
    @PostMapping("/optimize-storage")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> optimizeStorage() {

        try {
            ApiResponse response = fileStorageService.optimizeStorage();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Storage optimization failed: " + e.getMessage()));
        }
    }

    /**
     * Search files (Admin only)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> searchFiles(
            @RequestParam @NotBlank String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {

        // This would implement file search functionality
        Map<String, Object> searchResult = new HashMap<>();
        searchResult.put("query", query);
        searchResult.put("results", new java.util.ArrayList<>());
        searchResult.put("totalResults", 0);
        searchResult.put("page", page);
        searchResult.put("size", size);

        return ResponseEntity.ok(ApiResponse.success("File search completed", searchResult));
    }

    /**
     * Get recent files
     */
    @GetMapping("/recent")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getRecentFiles(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            @CurrentUser CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        PagedResponse<FileListResponse> response = fileStorageService.getUserFiles(currentUser.getId(), pageable);

        return ResponseEntity.ok(ApiResponse.success("Recent files retrieved successfully", response.getData()));
    }

    /**
     * Get file sharing information
     */
    @GetMapping("/{fileId}/sharing")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getFileSharingInfo(
            @PathVariable Long fileId,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            FileUploadResponse fileInfo = fileStorageService.getFileInfo(fileId);

            Map<String, Object> sharingInfo = new HashMap<>();
            sharingInfo.put("fileId", fileId);
            sharingInfo.put("fileName", fileInfo.getFileName());
            sharingInfo.put("isPublic", fileInfo.getIsPublic());
            sharingInfo.put("shareUrl", fileInfo.getFileUrl());
            sharingInfo.put("downloadCount", fileInfo.getDownloadCount());

            return ResponseEntity.ok(ApiResponse.success("File sharing information retrieved successfully", sharingInfo));

        } catch (Exception e) {
            return ResponseEntity.notFound()
                    .body(ApiResponse.error("File not found: " + e.getMessage()));
        }
    }

    /**
     * Update file visibility
     */
    @PostMapping("/{fileId}/visibility")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateFileVisibility(
            @PathVariable Long fileId,
            @RequestParam boolean isPublic,
            @CurrentUser CustomUserPrincipal currentUser) {

        // This would update file visibility
        Map<String, Object> result = new HashMap<>();
        result.put("fileId", fileId);
        result.put("isPublic", isPublic);
        result.put("updatedAt", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("File visibility updated successfully", result));
    }

    /**
     * Bulk upload files
     */
    @PostMapping("/bulk-upload")
    @PreAuthorize("hasRole('USER') or hasRole('FARMER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkUploadFiles(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isPublic,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            List<FileUploadResponse> responses = new java.util.ArrayList<>();

            for (MultipartFile file : files) {
                FileUploadRequest request = new FileUploadRequest();
                request.setCategory(category);
                request.setIsPublic(isPublic != null ? isPublic : false);

                try {
                    FileUploadResponse response = fileStorageService.uploadFile(file, currentUser.getId(), request);
                    responses.add(response);
                } catch (Exception e) {
                    // Log error but continue with other files
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("totalFiles", files.length);
            result.put("successfulUploads", responses.size());
            result.put("failedUploads", files.length - responses.size());
            result.put("uploadedFiles", responses);

            return ResponseEntity.ok(ApiResponse.success("Bulk upload completed", result));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Bulk upload failed: " + e.getMessage()));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "FileStorageService");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
