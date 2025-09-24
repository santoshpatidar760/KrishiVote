package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.auth.FarmerRegisterRequest;
import com.farmerpoll.dto.request.farmer.UpdateFarmerRequest;
import com.farmerpoll.dto.request.farmer.FarmerFilterRequest;
import com.farmerpoll.dto.response.farmer.FarmerResponse;
import com.farmerpoll.dto.response.farmer.FarmerListResponse;
import com.farmerpoll.dto.response.farmer.FarmerStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.enums.FarmerStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface FarmerService {

    /**
     * Register a new farmer
     */
    FarmerResponse registerFarmer(Long userId, FarmerRegisterRequest request);

    /**
     * Get farmer by ID
     */
    FarmerResponse getFarmerById(Long farmerId);

    /**
     * Get farmer by user ID
     */
    FarmerResponse getFarmerByUserId(Long userId);

    /**
     * Get farmer by Aadhar number
     */
    FarmerResponse getFarmerByAadharNumber(String aadharNumber);

    /**
     * Update farmer information
     */
    FarmerResponse updateFarmer(Long farmerId, UpdateFarmerRequest request);

    /**
     * Upload farmer verification document
     */
    ApiResponse uploadVerificationDocument(Long farmerId, MultipartFile document);

    /**
     * Get all farmers with pagination
     */
    PagedResponse<FarmerResponse> getAllFarmers(Pageable pageable);

    /**
     * Get farmers by status
     */
    PagedResponse<FarmerResponse> getFarmersByStatus(FarmerStatus status, Pageable pageable);

    /**
     * Get farmers by location
     */
    PagedResponse<FarmerResponse> getFarmersByLocation(String state, String district, Pageable pageable);

    /**
     * Search farmers
     */
    PagedResponse<FarmerResponse> searchFarmers(String searchTerm, Pageable pageable);

    /**
     * Filter farmers
     */
    PagedResponse<FarmerResponse> filterFarmers(FarmerFilterRequest filterRequest, Pageable pageable);

    /**
     * Get pending farmers for verification
     */
    PagedResponse<FarmerResponse> getPendingFarmers(Pageable pageable);

    /**
     * Get verified farmers
     */
    PagedResponse<FarmerResponse> getVerifiedFarmers(Pageable pageable);

    /**
     * Verify farmer
     */
    ApiResponse verifyFarmer(Long farmerId, Long verifiedBy, String comments);

    /**
     * Reject farmer verification
     */
    ApiResponse rejectFarmer(Long farmerId, Long rejectedBy, String reason);

    /**
     * Suspend farmer
     */
    ApiResponse suspendFarmer(Long farmerId, String reason);

    /**
     * Reactivate farmer
     */
    ApiResponse reactivateFarmer(Long farmerId);

    /**
     * Delete farmer
     */
    ApiResponse deleteFarmer(Long farmerId);

    /**
     * Get farmer statistics
     */
    FarmerStatsResponse getFarmerStatistics();

    /**
     * Get farmers count by status
     */
    Object getFarmersCountByStatus();

    /**
     * Get farmers count by state
     */
    Object getFarmersCountByState();

    /**
     * Get farmers by farm size range
     */
    List<FarmerResponse> getFarmersByFarmSize(Double minSize, Double maxSize);

    /**
     * Get farmers by experience
     */
    List<FarmerResponse> getFarmersByExperience(Integer minYears);

    /**
     * Get active farmers for voting
     */
    List<Farmer> getActiveFarmersForVoting();

    /**
     * Get farmers without recent votes
     */
    List<FarmerResponse> getFarmersWithoutRecentVotes(LocalDateTime fromDate);

    /**
     * Get top farmers by vote count
     */
    List<FarmerResponse> getTopFarmersByVoteCount(Pageable pageable);

    /**
     * Bulk update farmer status
     */
    ApiResponse bulkUpdateFarmerStatus(List<Long> farmerIds, FarmerStatus status);

    /**
     * Generate farmer registration number
     */
    String generateRegistrationNumber();

    /**
     * Validate Aadhar number
     */
    boolean validateAadharNumber(String aadharNumber);

    /**
     * Check if farmer exists
     */
    boolean farmerExists(String aadharNumber);

    /**
     * Get farmer activity summary
     */
    Object getFarmerActivitySummary(Long farmerId);
}
