package com.farmerpoll.controller;

import com.farmerpoll.dto.request.auth.FarmerRegisterRequest;
import com.farmerpoll.dto.request.farmer.UpdateFarmerRequest;
import com.farmerpoll.dto.request.farmer.FarmerFilterRequest;
import com.farmerpoll.dto.response.farmer.FarmerResponse;
import com.farmerpoll.dto.response.farmer.FarmerListResponse;
import com.farmerpoll.dto.response.farmer.FarmerStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.service.interfaces.FarmerService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/farmers")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class FarmerController {

    @Autowired
    private FarmerService farmerService;

    /**
     * Register farmer profile for existing user
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse> registerFarmer(
            @Valid @RequestBody FarmerRegisterRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        FarmerResponse response = farmerService.registerFarmer(currentUser.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Farmer registration submitted successfully. Verification pending.", response));
    }

    /**
     * Get farmer by ID
     */
    @GetMapping("/{farmerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR') or @farmerService.canAccessFarmer(#farmerId, authentication.name)")
    public ResponseEntity<ApiResponse> getFarmerById(@PathVariable Long farmerId) {

        FarmerResponse response = farmerService.getFarmerById(farmerId);

        return ResponseEntity.ok(ApiResponse.success("Farmer retrieved successfully", response));
    }

    /**
     * Get current farmer profile
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getCurrentFarmerProfile(
            @CurrentUser CustomUserPrincipal currentUser) {

        FarmerResponse response = farmerService.getFarmerByUserId(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Farmer profile retrieved successfully", response));
    }

    /**
     * Update current farmer profile
     */
    @PutMapping("/me")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> updateCurrentFarmerProfile(
            @Valid @RequestBody UpdateFarmerRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        FarmerResponse farmerProfile = farmerService.getFarmerByUserId(currentUser.getId());
        FarmerResponse response = farmerService.updateFarmer(farmerProfile.getFarmerId(), request);

        return ResponseEntity.ok(ApiResponse.success("Farmer profile updated successfully", response));
    }

    /**
     * Update farmer profile (Admin only)
     */
    @PutMapping("/{farmerId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> updateFarmer(
            @PathVariable Long farmerId,
            @Valid @RequestBody UpdateFarmerRequest request) {

        FarmerResponse response = farmerService.updateFarmer(farmerId, request);

        return ResponseEntity.ok(ApiResponse.success("Farmer profile updated successfully", response));
    }

    /**
     * Upload verification document
     */
    @PostMapping("/me/verification-document")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> uploadVerificationDocument(
            @RequestParam("document") MultipartFile document,
            @CurrentUser CustomUserPrincipal currentUser) {

        FarmerResponse farmerProfile = farmerService.getFarmerByUserId(currentUser.getId());
        ApiResponse response = farmerService.uploadVerificationDocument(farmerProfile.getFarmerId(), document);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all farmers (Admin only)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getAllFarmers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<FarmerResponse> response = farmerService.getAllFarmers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Farmers retrieved successfully", response));
    }

    /**
     * Get farmers by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersByStatus(
            @PathVariable FarmerStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<FarmerResponse> response = farmerService.getFarmersByStatus(status, pageable);

        return ResponseEntity.ok(ApiResponse.success("Farmers by status retrieved successfully", response));
    }

    /**
     * Get pending farmers (Admin only)
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPendingFarmers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());

        PagedResponse<FarmerResponse> response = farmerService.getPendingFarmers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Pending farmers retrieved successfully", response));
    }

    /**
     * Get verified farmers
     */
    @GetMapping("/verified")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getVerifiedFarmers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("verifiedAt").descending());

        PagedResponse<FarmerResponse> response = farmerService.getVerifiedFarmers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Verified farmers retrieved successfully", response));
    }

    /**
     * Get farmers by location
     */
    @GetMapping("/location")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersByLocation(
            @RequestParam String state,
            @RequestParam(required = false) String district,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<FarmerResponse> response = farmerService.getFarmersByLocation(state, district, pageable);

        return ResponseEntity.ok(ApiResponse.success("Farmers by location retrieved successfully", response));
    }

    /**
     * Search farmers
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> searchFarmers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("relevanceScore").descending());

        PagedResponse<FarmerResponse> response = farmerService.searchFarmers(query, pageable);

        return ResponseEntity.ok(ApiResponse.success("Farmer search results retrieved successfully", response));
    }

    /**
     * Filter farmers with advanced criteria
     */
    @PostMapping("/filter")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> filterFarmers(
            @Valid @RequestBody FarmerFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<FarmerResponse> response = farmerService.filterFarmers(filterRequest, pageable);

        return ResponseEntity.ok(ApiResponse.success("Filtered farmers retrieved successfully", response));
    }

    /**
     * Verify farmer (Admin only)
     */
    @PostMapping("/{farmerId}/verify")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> verifyFarmer(
            @PathVariable Long farmerId,
            @RequestParam(required = false) String comments,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = farmerService.verifyFarmer(farmerId, currentUser.getId(), comments);

        return ResponseEntity.ok(response);
    }

    /**
     * Reject farmer (Admin only)
     */
    @PostMapping("/{farmerId}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> rejectFarmer(
            @PathVariable Long farmerId,
            @RequestParam String reason,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = farmerService.rejectFarmer(farmerId, currentUser.getId(), reason);

        return ResponseEntity.ok(response);
    }

    /**
     * Suspend farmer (Admin only)
     */
    @PostMapping("/{farmerId}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> suspendFarmer(
            @PathVariable Long farmerId,
            @RequestParam String reason) {

        ApiResponse response = farmerService.suspendFarmer(farmerId, reason);

        return ResponseEntity.ok(response);
    }

    /**
     * Reactivate farmer (Admin only)
     */
    @PostMapping("/{farmerId}/reactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> reactivateFarmer(@PathVariable Long farmerId) {

        ApiResponse response = farmerService.reactivateFarmer(farmerId);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete farmer (Admin only)
     */
    @DeleteMapping("/{farmerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteFarmer(@PathVariable Long farmerId) {

        ApiResponse response = farmerService.deleteFarmer(farmerId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get farmer statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getFarmerStatistics() {

        FarmerStatsResponse response = farmerService.getFarmerStatistics();

        return ResponseEntity.ok(ApiResponse.success("Farmer statistics retrieved successfully", response));
    }

    /**
     * Get farmers count by status
     */
    @GetMapping("/statistics/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersCountByStatus() {

        Object response = farmerService.getFarmersCountByStatus();

        return ResponseEntity.ok(ApiResponse.success("Farmers count by status retrieved successfully", response));
    }

    /**
     * Get farmers count by state
     */
    @GetMapping("/statistics/state")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersCountByState() {

        Object response = farmerService.getFarmersCountByState();

        return ResponseEntity.ok(ApiResponse.success("Farmers count by state retrieved successfully", response));
    }

    /**
     * Get farmers by farm size range
     */
    @GetMapping("/farm-size")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersByFarmSize(
            @RequestParam Double minSize,
            @RequestParam Double maxSize) {

        List<FarmerResponse> response = farmerService.getFarmersByFarmSize(minSize, maxSize);

        return ResponseEntity.ok(ApiResponse.success("Farmers by farm size retrieved successfully", response));
    }

    /**
     * Get farmers by experience
     */
    @GetMapping("/experience")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersByExperience(
            @RequestParam Integer minYears) {

        List<FarmerResponse> response = farmerService.getFarmersByExperience(minYears);

        return ResponseEntity.ok(ApiResponse.success("Farmers by experience retrieved successfully", response));
    }

    /**
     * Get farmer activity summary
     */
    @GetMapping("/me/activity")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getFarmerActivity(
            @CurrentUser CustomUserPrincipal currentUser) {

        FarmerResponse farmerProfile = farmerService.getFarmerByUserId(currentUser.getId());
        Object response = farmerService.getFarmerActivitySummary(farmerProfile.getFarmerId());

        return ResponseEntity.ok(ApiResponse.success("Farmer activity retrieved successfully", response));
    }

    /**
     * Get farmer activity summary (Admin can view any farmer)
     */
    @GetMapping("/{farmerId}/activity")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmerActivityAdmin(@PathVariable Long farmerId) {

        Object response = farmerService.getFarmerActivitySummary(farmerId);

        return ResponseEntity.ok(ApiResponse.success("Farmer activity retrieved successfully", response));
    }

    /**
     * Get top farmers by vote count
     */
    @GetMapping("/top-voters")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getTopFarmersByVoteCount(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {

        Pageable pageable = PageRequest.of(0, limit);
        List<FarmerResponse> response = farmerService.getTopFarmersByVoteCount(pageable);

        return ResponseEntity.ok(ApiResponse.success("Top voting farmers retrieved successfully", response));
    }

    /**
     * Bulk update farmer status (Admin only)
     */
    @PostMapping("/bulk-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkUpdateFarmerStatus(
            @RequestParam List<Long> farmerIds,
            @RequestParam FarmerStatus status) {

        ApiResponse response = farmerService.bulkUpdateFarmerStatus(farmerIds, status);

        return ResponseEntity.ok(response);
    }

    /**
     * Check if Aadhar number exists
     */
    @GetMapping("/check-aadhar/{aadharNumber}")
    public ResponseEntity<ApiResponse> checkAadharNumber(@PathVariable String aadharNumber) {

        boolean exists = farmerService.farmerExists(aadharNumber);

        Map<String, Object> data = new HashMap<>();
        data.put("aadharNumber", aadharNumber);
        data.put("exists", exists);
        data.put("available", !exists);

        return ResponseEntity.ok(ApiResponse.success("Aadhar number availability checked", data));
    }

    /**
     * Generate farmer registration number (Internal use)
     */
    @GetMapping("/generate-registration-number")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> generateRegistrationNumber() {

        String registrationNumber = farmerService.generateRegistrationNumber();

        Map<String, Object> data = new HashMap<>();
        data.put("registrationNumber", registrationNumber);

        return ResponseEntity.ok(ApiResponse.success("Registration number generated", data));
    }

    /**
     * Validate Aadhar number format
     */
    @PostMapping("/validate-aadhar")
    public ResponseEntity<ApiResponse> validateAadharNumber(@RequestParam String aadharNumber) {

        boolean isValid = farmerService.validateAadharNumber(aadharNumber);

        Map<String, Object> data = new HashMap<>();
        data.put("aadharNumber", aadharNumber);
        data.put("valid", isValid);

        String message = isValid ? "Aadhar number format is valid" : "Aadhar number format is invalid";

        return ResponseEntity.ok(ApiResponse.success(message, data));
    }

    /**
     * Get farmers without recent votes (Admin only)
     */
    @GetMapping("/inactive-voters")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmersWithoutRecentVotes(
            @RequestParam(defaultValue = "30") int daysAgo) {

        java.time.LocalDateTime fromDate = java.time.LocalDateTime.now().minusDays(daysAgo);
        List<FarmerResponse> response = farmerService.getFarmersWithoutRecentVotes(fromDate);

        return ResponseEntity.ok(ApiResponse.success("Inactive voting farmers retrieved successfully", response));
    }

    /**
     * Export farmers data (Admin only)
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> exportFarmersData(
            @RequestParam(defaultValue = "json") String format) {

        Object response = farmerService.exportFarmersData(format);

        return ResponseEntity.ok(ApiResponse.success("Farmers data exported successfully", response));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "FarmerService");
        health.put("timestamp", java.time.LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
