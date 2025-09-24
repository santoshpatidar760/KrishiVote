package com.farmerpoll.repository;

import com.farmerpoll.entity.FileMetadata;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.FileType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long>, JpaSpecificationExecutor<FileMetadata> {

    // Basic finder methods
    Optional<FileMetadata> findByStoredFilename(String storedFilename);

    List<FileMetadata> findByOriginalFilename(String originalFilename);

    List<FileMetadata> findByUploadedBy(User uploadedBy);

    List<FileMetadata> findByUploadedById(Long uploadedById);

    boolean existsByStoredFilename(String storedFilename);

    boolean existsByFileHash(String fileHash);

    // File type queries
    List<FileMetadata> findByFileType(FileType fileType);

    List<FileMetadata> findByFileTypeIn(List<FileType> fileTypes);

    List<FileMetadata> findByContentType(String contentType);

    long countByFileType(FileType fileType);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.contentType LIKE :contentTypePattern")
    List<FileMetadata> findByContentTypePattern(@Param("contentTypePattern") String contentTypePattern);

    // Public/Private queries
    List<FileMetadata> findByIsPublicTrue();

    List<FileMetadata> findByIsPublicFalse();

    List<FileMetadata> findByUploadedByAndIsPublic(User uploadedBy, Boolean isPublic);

    Page<FileMetadata> findByIsPublic(Boolean isPublic, Pageable pageable);

    // Processing status queries
    List<FileMetadata> findByIsProcessedTrue();

    List<FileMetadata> findByIsProcessedFalse();

    List<FileMetadata> findByProcessingStatus(String processingStatus);

    List<FileMetadata> findByFileTypeAndIsProcessedFalse(FileType fileType);

    // File size queries
    List<FileMetadata> findByFileSizeGreaterThan(Long minSize);

    List<FileMetadata> findByFileSizeBetween(Long minSize, Long maxSize);

    List<FileMetadata> findByFileSizeLessThan(Long maxSize);

    @Query("SELECT SUM(fm.fileSize) FROM FileMetadata fm WHERE fm.uploadedBy = :user")
    Long getTotalFileSizeByUser(@Param("user") User user);

    @Query("SELECT AVG(fm.fileSize) FROM FileMetadata fm WHERE fm.fileType = :fileType")
    Double getAverageFileSizeByType(@Param("fileType") FileType fileType);

    // Time-based queries
    List<FileMetadata> findByCreatedAtAfter(LocalDateTime afterTime);

    List<FileMetadata> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<FileMetadata> findByLastAccessedAtAfter(LocalDateTime afterTime);

    List<FileMetadata> findByLastAccessedAtIsNull();

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.createdAt >= :fromDate ORDER BY fm.createdAt DESC")
    List<FileMetadata> findRecentFiles(@Param("fromDate") LocalDateTime fromDate);

    // Expiry queries
    List<FileMetadata> findByExpiryDateBefore(LocalDateTime expiryTime);

    List<FileMetadata> findByExpiryDateIsNull();

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.expiryDate IS NOT NULL AND fm.expiryDate < :now")
    List<FileMetadata> findExpiredFiles(@Param("now") LocalDateTime now);

    // Archive queries
    List<FileMetadata> findByIsArchivedTrue();

    List<FileMetadata> findByIsArchivedFalse();

    List<FileMetadata> findByUploadedByAndIsArchivedFalse(User uploadedBy);

    // Virus scan queries
    List<FileMetadata> findByVirusScanStatus(String scanStatus);

    List<FileMetadata> findByVirusScanResult(String scanResult);

    List<FileMetadata> findByVirusScanStatusAndVirusScanResult(String scanStatus, String scanResult);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.virusScanStatus = 'PENDING' OR fm.virusScanResult IS NULL")
    List<FileMetadata> findFilesNeedingVirusScan();

    // Download/Access queries
    List<FileMetadata> findByDownloadCountGreaterThan(Long minDownloads);

    List<FileMetadata> findByAccessCountGreaterThan(Long minAccess);

    @Query("SELECT fm FROM FileMetadata fm ORDER BY fm.downloadCount DESC")
    List<FileMetadata> findMostDownloadedFiles(Pageable pageable);

    @Query("SELECT fm FROM FileMetadata fm ORDER BY fm.accessCount DESC")
    List<FileMetadata> findMostAccessedFiles(Pageable pageable);

    // Search queries
    @Query("SELECT fm FROM FileMetadata fm WHERE " +
            "LOWER(fm.originalFilename) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(fm.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(fm.tags) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<FileMetadata> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.tags LIKE %:tag%")
    List<FileMetadata> findByTag(@Param("tag") String tag);

    // Dimensions queries (for images/videos)
    List<FileMetadata> findByWidthGreaterThan(Integer minWidth);

    List<FileMetadata> findByHeightGreaterThan(Integer minHeight);

    List<FileMetadata> findByWidthAndHeight(Integer width, Integer height);

    List<FileMetadata> findByDurationSecondsGreaterThan(Integer minDuration);

    // Path queries
    List<FileMetadata> findByUploadPath(String uploadPath);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.uploadPath LIKE :pathPattern")
    List<FileMetadata> findByUploadPathPattern(@Param("pathPattern") String pathPattern);

    List<FileMetadata> findByThumbnailPathIsNotNull();

    List<FileMetadata> findByCompressedPathIsNotNull();

    // Statistics queries
    @Query("SELECT COUNT(fm) FROM FileMetadata fm WHERE fm.uploadedBy = :user")
    long countByUploadedBy(@Param("user") User user);

    @Query("SELECT COUNT(fm) FROM FileMetadata fm WHERE fm.createdAt >= :fromDate")
    long countFilesFromDate(@Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT fm.fileType, COUNT(fm) FROM FileMetadata fm GROUP BY fm.fileType")
    List<Object[]> countFilesByType();

    @Query("SELECT fm.processingStatus, COUNT(fm) FROM FileMetadata fm GROUP BY fm.processingStatus")
    List<Object[]> countFilesByProcessingStatus();

    @Query("SELECT SUM(fm.fileSize) FROM FileMetadata fm")
    Long getTotalStorageUsed();

    @Query("SELECT fm.uploadedBy.id, SUM(fm.fileSize) FROM FileMetadata fm GROUP BY fm.uploadedBy.id")
    List<Object[]> getStorageUsageByUser();

    // Update queries
    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.downloadCount = fm.downloadCount + 1 WHERE fm.id = :fileId")
    int incrementDownloadCount(@Param("fileId") Long fileId);

    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.accessCount = fm.accessCount + 1, fm.lastAccessedAt = :accessTime WHERE fm.id = :fileId")
    int incrementAccessCount(@Param("fileId") Long fileId, @Param("accessTime") LocalDateTime accessTime);

    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.isProcessed = true, fm.processingStatus = 'COMPLETED' WHERE fm.id = :fileId")
    int markAsProcessed(@Param("fileId") Long fileId);

    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.virusScanStatus = :status, fm.virusScanResult = :result WHERE fm.id = :fileId")
    int updateVirusScanResult(@Param("fileId") Long fileId, @Param("status") String status, @Param("result") String result);

    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.isArchived = :isArchived WHERE fm.id = :fileId")
    int updateArchiveStatus(@Param("fileId") Long fileId, @Param("isArchived") Boolean isArchived);

    @Modifying
    @Query("UPDATE FileMetadata fm SET fm.thumbnailPath = :thumbnailPath WHERE fm.id = :fileId")
    int updateThumbnailPath(@Param("fileId") Long fileId, @Param("thumbnailPath") String thumbnailPath);

    // Cleanup queries
    @Modifying
    @Query("DELETE FROM FileMetadata fm WHERE fm.expiryDate < :expiryTime")
    int deleteExpiredFiles(@Param("expiryTime") LocalDateTime expiryTime);

    @Modifying
    @Query("DELETE FROM FileMetadata fm WHERE fm.isArchived = true AND fm.createdAt < :cutoffDate")
    int deleteOldArchivedFiles(@Param("cutoffDate") LocalDateTime cutoffDate);

    // Complex queries
    @Query("SELECT fm FROM FileMetadata fm WHERE fm.fileType IN ('IMAGE', 'VIDEO') AND fm.isProcessed = false")
    List<FileMetadata> findMediaFilesNeedingProcessing();

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.uploadedBy = :user AND fm.fileSize > :minSize ORDER BY fm.createdAt DESC")
    List<FileMetadata> findUserLargeFiles(@Param("user") User user, @Param("minSize") Long minSize);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.downloadCount = 0 AND fm.createdAt < :cutoffDate")
    List<FileMetadata> findUnusedFiles(@Param("cutoffDate") LocalDateTime cutoffDate);

    @Query("SELECT fm FROM FileMetadata fm WHERE fm.isPublic = true AND fm.virusScanResult = 'CLEAN' ORDER BY fm.downloadCount DESC")
    List<FileMetadata> findPopularPublicFiles(Pageable pageable);

    // Pagination queries
    Page<FileMetadata> findByUploadedBy(User uploadedBy, Pageable pageable);

    Page<FileMetadata> findByFileType(FileType fileType, Pageable pageable);

    Page<FileMetadata> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
}
