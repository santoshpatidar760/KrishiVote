package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.auth.FarmerRegisterRequest;
import com.farmerpoll.dto.request.farmer.UpdateFarmerRequest;
import com.farmerpoll.dto.request.farmer.FarmerFilterRequest;
import com.farmerpoll.dto.response.farmer.FarmerResponse;
import com.farmerpoll.dto.response.farmer.FarmerListResponse;
import com.farmerpoll.dto.response.farmer.FarmerStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.enums.Role;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.VoteRepository;
import com.farmerpoll.service.interfaces.FarmerService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.mapper.FarmerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Service
@Transactional
public class FarmerServiceImpl implements FarmerService {

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private FarmerMapper farmerMapper;

    // Aadhar number pattern for validation
    private static final Pattern AADHAR_PATTERN = Pattern.compile("^\\d{12}$");

    @Override
    public FarmerResponse registerFarmer(Long userId, FarmerRegisterRequest request) {
        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Check if user already has farmer profile
        if (farmerRepository.existsByUser(user)) {
            throw new BadRequestException("User already has a farmer profile");
        }

        // Validate Aadhar number
        if (!validateAadharNumber(request.getAadharNumber())) {
            throw new BadRequestException("Invalid Aadhar number format");
        }

        // Check Aadhar uniqueness
        if (farmerRepository.existsByAadharNumber(request.getAadharNumber())) {
            throw new BadRequestException("Farmer with this Aadhar number already exists");
        }

        // Create farmer profile
        Farmer farmer = new Farmer();
        farmer.setUser(user);
        farmer.setFarmName(request.getFarmName());
        farmer.setLocation(request.getLocation());
        farmer.setFarmSize(request.getFarmSize());
        farmer.setFarmSizeUnit(request.getFarmSizeUnit());
        farmer.setAadharNumber(request.getAadharNumber());
        farmer.setPinCode(request.getPinCode());
        farmer.setAddress(request.getAddress());
        farmer.setState(request.getState());
        farmer.setDistrict(request.getDistrict());
        farmer.setVillage(request.getVillage());
        farmer.setYearsOfExperience(request.getYearsOfExperience());
        farmer.setPrimaryCrops(request.getPrimaryCrops());
        farmer.setFarmingType(request.getFarmingType());
        farmer.setIrrigationType(request.getIrrigationType());
        farmer.setAnnualIncome(request.getAnnualIncome());
        farmer.setBankAccountNumber(request.getBankAccountNumber());
        farmer.setIfscCode(request.getIfscCode());
        farmer.setStatus(FarmerStatus.PENDING);
        farmer.setRegistrationNumber(generateRegistrationNumber());
        farmer.setIsActive(true);
        farmer.setCreatedAt(LocalDateTime.now());
        farmer.setUpdatedAt(LocalDateTime.now());

        // Update user role to FARMER
        user.setRole(Role.FARMER);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Save farmer
        farmer = farmerRepository.save(farmer);

        // Send notification to admin for verification
        CompletableFuture.runAsync(() -> {
            try {
                sendFarmerRegistrationNotificationToAdmins(farmer);
            } catch (Exception e) {
                // Log error but don't fail the registration
            }
        });

        return farmerMapper.toFarmerResponse(farmer);
    }

    @Override
    public FarmerResponse getFarmerById(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));
        return farmerMapper.toFarmerResponse(farmer);
    }

    @Override
    public FarmerResponse getFarmerByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Farmer farmer = farmerRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer profile not found for user"));

        return farmerMapper.toFarmerResponse(farmer);
    }

    @Override
    public FarmerResponse getFarmerByAadharNumber(String aadharNumber) {
        Farmer farmer = farmerRepository.findByAadharNumber(aadharNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with Aadhar number: " + aadharNumber));
        return farmerMapper.toFarmerResponse(farmer);
    }

    @Override
    public FarmerResponse updateFarmer(Long farmerId, UpdateFarmerRequest request) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Only allow updates if farmer is in PENDING or VERIFIED status
        if (farmer.getStatus() == FarmerStatus.REJECTED) {
            throw new BadRequestException("Cannot update rejected farmer profile. Please create a new application.");
        }

        // Update fields
        if (request.getFarmName() != null) {
            farmer.setFarmName(request.getFarmName());
        }
        if (request.getLocation() != null) {
            farmer.setLocation(request.getLocation());
        }
        if (request.getFarmSize() != null) {
            farmer.setFarmSize(request.getFarmSize());
        }
        if (request.getFarmSizeUnit() != null) {
            farmer.setFarmSizeUnit(request.getFarmSizeUnit());
        }
        if (request.getAddress() != null) {
            farmer.setAddress(request.getAddress());
        }
        if (request.getState() != null) {
            farmer.setState(request.getState());
        }
        if (request.getDistrict() != null) {
            farmer.setDistrict(request.getDistrict());
        }
        if (request.getVillage() != null) {
            farmer.setVillage(request.getVillage());
        }
        if (request.getYearsOfExperience() != null) {
            farmer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getPrimaryCrops() != null) {
            farmer.setPrimaryCrops(request.getPrimaryCrops());
        }
        if (request.getFarmingType() != null) {
            farmer.setFarmingType(request.getFarmingType());
        }
        if (request.getIrrigationType() != null) {
            farmer.setIrrigationType(request.getIrrigationType());
        }
        if (request.getAnnualIncome() != null) {
            farmer.setAnnualIncome(request.getAnnualIncome());
        }
        if (request.getBankAccountNumber() != null) {
            farmer.setBankAccountNumber(request.getBankAccountNumber());
        }
        if (request.getIfscCode() != null) {
            farmer.setIfscCode(request.getIfscCode());
        }

        farmer.setUpdatedAt(LocalDateTime.now());
        farmer = farmerRepository.save(farmer);

        return farmerMapper.toFarmerResponse(farmer);
    }

    @Override
    public ApiResponse uploadVerificationDocument(Long farmerId, MultipartFile document) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Upload document
        var fileResponse = fileStorageService.uploadVerificationDocument(document, farmerId, farmer.getUser().getId());

        // Update farmer verification document path
        farmer.setVerificationDocument(fileResponse.getStoredFilename());
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        return ApiResponse.success("Verification document uploaded successfully");
    }

    @Override
    public PagedResponse<FarmerResponse> getAllFarmers(Pageable pageable) {
        Page<Farmer> farmers = farmerRepository.findAll(pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> getFarmersByStatus(FarmerStatus status, Pageable pageable) {
        Page<Farmer> farmers = farmerRepository.findByStatus(status, pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> getFarmersByLocation(String state, String district, Pageable pageable) {
        Page<Farmer> farmers;
        if (district != null && !district.trim().isEmpty()) {
            farmers = farmerRepository.findByStateAndDistrict(state, district, pageable);
        } else {
            farmers = farmerRepository.findByState(state, pageable);
        }
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> searchFarmers(String searchTerm, Pageable pageable) {
        Page<Farmer> farmers = farmerRepository.findBySearchTerm(searchTerm, pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> filterFarmers(FarmerFilterRequest filterRequest, Pageable pageable) {
        Specification<Farmer> spec = createFarmerFilterSpecification(filterRequest);
        Page<Farmer> farmers = farmerRepository.findAll(spec, pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> getPendingFarmers(Pageable pageable) {
        Page<Farmer> farmers = farmerRepository.findByStatus(FarmerStatus.PENDING, pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public PagedResponse<FarmerResponse> getVerifiedFarmers(Pageable pageable) {
        Page<Farmer> farmers = farmerRepository.findByStatus(FarmerStatus.VERIFIED, pageable);
        return mapToFarmerPagedResponse(farmers);
    }

    @Override
    public ApiResponse verifyFarmer(Long farmerId, Long verifiedBy, String comments) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Check if farmer is in PENDING status
        if (farmer.getStatus() != FarmerStatus.PENDING) {
            throw new BadRequestException("Only pending farmers can be verified");
        }

        // Update farmer status
        farmer.setStatus(FarmerStatus.VERIFIED);
        farmer.setVerifiedAt(LocalDateTime.now());
        farmer.setVerifiedBy(verifiedBy);
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        // Send verification success notification and email
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendFarmerVerificationNotification(farmerId, true, comments);
                emailService.sendFarmerVerificationEmail(farmer.getUser(), true, comments);
            } catch (Exception e) {
                // Log error but don't fail the verification
            }
        });

        return ApiResponse.success("Farmer verified successfully");
    }

    @Override
    public ApiResponse rejectFarmer(Long farmerId, Long rejectedBy, String reason) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Check if farmer is in PENDING status
        if (farmer.getStatus() != FarmerStatus.PENDING) {
            throw new BadRequestException("Only pending farmers can be rejected");
        }

        // Update farmer status
        farmer.setStatus(FarmerStatus.REJECTED);
        farmer.setVerifiedBy(rejectedBy);
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        // Send rejection notification and email
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendFarmerVerificationNotification(farmerId, false, reason);
                emailService.sendFarmerVerificationEmail(farmer.getUser(), false, reason);
            } catch (Exception e) {
                // Log error
            }
        });

        return ApiResponse.success("Farmer application rejected. Reason: " + reason);
    }

    @Override
    public ApiResponse suspendFarmer(Long farmerId, String reason) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Only verified farmers can be suspended
        if (farmer.getStatus() != FarmerStatus.VERIFIED) {
            throw new BadRequestException("Only verified farmers can be suspended");
        }

        farmer.setStatus(FarmerStatus.SUSPENDED);
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        // Send suspension notification
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendAccountSuspensionEmail(farmer.getUser(), reason);
            } catch (Exception e) {
                // Log error
            }
        });

        return ApiResponse.success("Farmer suspended successfully. Reason: " + reason);
    }

    @Override
    public ApiResponse reactivateFarmer(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Only suspended farmers can be reactivated
        if (farmer.getStatus() != FarmerStatus.SUSPENDED) {
            throw new BadRequestException("Only suspended farmers can be reactivated");
        }

        farmer.setStatus(FarmerStatus.VERIFIED);
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        // Send reactivation notification
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendAccountReactivationEmail(farmer.getUser());
            } catch (Exception e) {
                // Log error
            }
        });

        return ApiResponse.success("Farmer reactivated successfully");
    }

    @Override
    public ApiResponse deleteFarmer(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Check if farmer has any votes
        long voteCount = voteRepository.countByFarmer(farmer);
        if (voteCount > 0) {
            throw new BadRequestException("Cannot delete farmer with existing votes. Deactivate instead.");
        }

        // Soft delete - deactivate instead of hard delete
        farmer.setIsActive(false);
        farmer.setUpdatedAt(LocalDateTime.now());
        farmerRepository.save(farmer);

        return ApiResponse.success("Farmer deactivated successfully");
    }

    @Override
    public FarmerStatsResponse getFarmerStatistics() {
        FarmerStatsResponse stats = new FarmerStatsResponse();

        // Basic counts
        stats.setTotalFarmers(farmerRepository.count());
        stats.setVerifiedFarmers(farmerRepository.countByStatus(FarmerStatus.VERIFIED));
        stats.setPendingFarmers(farmerRepository.countByStatus(FarmerStatus.PENDING));
        stats.setRejectedFarmers(farmerRepository.countByStatus(FarmerStatus.REJECTED));
        stats.setActiveFarmers(farmerRepository.countByIsActiveTrue());

        // Farmers by status
        List<Object[]> statusCounts = farmerRepository.countFarmersByStatus();
        Map<String, Long> farmersByStatus = statusCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setFarmersByStatus(farmersByStatus);

        // Farmers by state
        List<Object[]> stateCounts = farmerRepository.countVerifiedFarmersByState();
        Map<String, Long> farmersByState = stateCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setFarmersByState(farmersByState);

        // Farmers by district (top 10)
        List<Object[]> districtCounts = farmerRepository.countVerifiedFarmersByDistrict("Maharashtra"); // Example
        Map<String, Long> farmersByDistrict = districtCounts.stream()
                .limit(10)
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setFarmersByDistrict(farmersByDistrict);

        // Average metrics
        stats.setAverageFarmSize(farmerRepository.getAverageFarmSize().doubleValue());
        stats.setAverageExperience(calculateAverageExperience());

        // Farming type distribution
        Map<String, Long> farmingTypes = getFarmingTypeDistribution();
        stats.setFarmersByFarmingType(farmingTypes);

        // Irrigation type distribution
        Map<String, Long> irrigationTypes = getIrrigationTypeDistribution();
        stats.setFarmersByIrrigationType(irrigationTypes);

        // Time-based statistics
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        stats.setFarmersRegisteredThisMonth(farmerRepository.countNewFarmersFromDate(thisMonth));
        stats.setFarmersVerifiedThisMonth(calculateFarmersVerifiedThisMonth());

        // Calculate rates
        double totalFarmers = stats.getTotalFarmers().doubleValue();
        if (totalFarmers > 0) {
            stats.setVerificationRate((stats.getVerifiedFarmers().doubleValue() / totalFarmers) * 100);
            stats.setRetentionRate(calculateRetentionRate());
        }

        return stats;
    }

    @Override
    public Object getFarmersCountByStatus() {
        return farmerRepository.countFarmersByStatus();
    }

    @Override
    public Object getFarmersCountByState() {
        return farmerRepository.countVerifiedFarmersByState();
    }

    @Override
    public List<FarmerResponse> getFarmersByFarmSize(Double minSize, Double maxSize) {
        BigDecimal min = BigDecimal.valueOf(minSize);
        BigDecimal max = BigDecimal.valueOf(maxSize);
        List<Farmer> farmers = farmerRepository.findByFarmSizeBetween(min, max);
        return farmers.stream()
                .map(farmerMapper::toFarmerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmerResponse> getFarmersByExperience(Integer minYears) {
        List<Farmer> farmers = farmerRepository.findByYearsOfExperienceGreaterThan(minYears);
        return farmers.stream()
                .map(farmerMapper::toFarmerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<Farmer> getActiveFarmersForVoting() {
        return farmerRepository.findAllActiveVerifiedFarmers();
    }

    @Override
    public List<FarmerResponse> getFarmersWithoutRecentVotes(LocalDateTime fromDate) {
        List<Farmer> farmers = farmerRepository.findFarmersWithoutRecentVotes(fromDate);
        return farmers.stream()
                .map(farmerMapper::toFarmerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<FarmerResponse> getTopFarmersByVoteCount(Pageable pageable) {
        List<Farmer> farmers = farmerRepository.findFarmersWithMinimumVotes(1L);

        // Sort by vote count (would need additional query)
        farmers = farmers.stream()
                .sorted((f1, f2) -> getVoteCountForFarmer(f2).compareTo(getVoteCountForFarmer(f1)))
                .limit(pageable.getPageSize())
                .collect(Collectors.toList());

        return farmers.stream()
                .map(farmerMapper::toFarmerResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApiResponse bulkUpdateFarmerStatus(List<Long> farmerIds, FarmerStatus status) {
        int updatedCount = 0;
        for (Long farmerId : farmerIds) {
            try {
                Optional<Farmer> farmerOpt = farmerRepository.findById(farmerId);
                if (farmerOpt.isPresent()) {
                    Farmer farmer = farmerOpt.get();
                    farmer.setStatus(status);
                    farmer.setUpdatedAt(LocalDateTime.now());
                    if (status == FarmerStatus.VERIFIED) {
                        farmer.setVerifiedAt(LocalDateTime.now());
                    }
                    farmerRepository.save(farmer);
                    updatedCount++;
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        return ApiResponse.success("Updated " + updatedCount + " farmers successfully");
    }

    @Override
    public String generateRegistrationNumber() {
        String prefix = "FRM";
        String year = String.valueOf(LocalDateTime.now().getYear()).substring(2);
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        String random = String.format("%03d", (int) (Math.random() * 1000));
        return prefix + year + timestamp + random;
    }

    @Override
    public boolean validateAadharNumber(String aadharNumber) {
        if (aadharNumber == null || aadharNumber.trim().isEmpty()) {
            return false;
        }
        return AADHAR_PATTERN.matcher(aadharNumber.trim()).matches();
    }

    @Override
    public boolean farmerExists(String aadharNumber) {
        return farmerRepository.existsByAadharNumber(aadharNumber);
    }

    @Override
    public Object getFarmerActivitySummary(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        Map<String, Object> summary = new HashMap<>();
        summary.put("farmerId", farmerId);
        summary.put("farmerName", farmer.getUser().getFullName());
        summary.put("registrationNumber", farmer.getRegistrationNumber());
        summary.put("status", farmer.getStatus());
        summary.put("joinedDate", farmer.getCreatedAt());
        summary.put("verifiedDate", farmer.getVerifiedAt());

        // Voting activity
        Long totalVotes = voteRepository.countByFarmer(farmer);
        summary.put("totalVotes", totalVotes);

        Long recentVotes = voteRepository.countByFarmerAndTimestampAfter(farmer, LocalDateTime.now().minusMonths(1));
        summary.put("recentVotes", recentVotes);

        // Engagement metrics
        if (totalVotes > 0) {
            Double averageConfidence = voteRepository.getAverageConfidenceLevel(farmer);
            summary.put("averageConfidence", averageConfidence);

            Long votesWithReasons = voteRepository.countByFarmerAndReasonIsNotNullAndIsActiveTrue(farmer);
            summary.put("votesWithReasons", votesWithReasons);

            Double reasonsPercentage = (votesWithReasons.doubleValue() / totalVotes.doubleValue()) * 100;
            summary.put("reasonsPercentage", reasonsPercentage);
        }

        // Profile completion
        Double profileCompletion = calculateProfileCompletion(farmer);
        summary.put("profileCompletion", profileCompletion);

        // Farm details
        Map<String, Object> farmDetails = new HashMap<>();
        farmDetails.put("farmName", farmer.getFarmName());
        farmDetails.put("farmSize", farmer.getFarmSize() + " " + farmer.getFarmSizeUnit());
        farmDetails.put("location", farmer.getLocation());
        farmDetails.put("state", farmer.getState());
        farmDetails.put("district", farmer.getDistrict());
        farmDetails.put("primaryCrops", farmer.getPrimaryCrops());
        farmDetails.put("farmingType", farmer.getFarmingType());
        farmDetails.put("irrigationType", farmer.getIrrigationType());
        farmDetails.put("experience", farmer.getYearsOfExperience() + " years");
        summary.put("farmDetails", farmDetails);

        return summary;
    }

    // Private helper methods
    private PagedResponse<FarmerResponse> mapToFarmerPagedResponse(Page<Farmer> farmers) {
        List<FarmerResponse> farmerResponses = farmers.getContent()
                .stream()
                .map(farmerMapper::toFarmerResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(farmerResponses, farmers.getNumber(), farmers.getSize(), farmers.getTotalElements());
    }

    private Specification<Farmer> createFarmerFilterSpecification(FarmerFilterRequest filterRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Status filter
            if (filterRequest.getStatuses() != null && !filterRequest.getStatuses().isEmpty()) {
                predicates.add(root.get("status").in(filterRequest.getStatuses()));
            }

            // Location filters
            if (filterRequest.getState() != null && !filterRequest.getState().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("state"), filterRequest.getState()));
            }
            if (filterRequest.getDistrict() != null && !filterRequest.getDistrict().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("district"), filterRequest.getDistrict()));
            }
            if (filterRequest.getPinCode() != null && !filterRequest.getPinCode().trim().isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("pinCode"), filterRequest.getPinCode()));
            }

            // Farm size filters
            if (filterRequest.getMinFarmSize() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("farmSize"), filterRequest.getMinFarmSize()));
            }
            if (filterRequest.getMaxFarmSize() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("farmSize"), filterRequest.getMaxFarmSize()));
            }

            // Experience filters
            if (filterRequest.getMinExperience() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("yearsOfExperience"), filterRequest.getMinExperience()));
            }
            if (filterRequest.getMaxExperience() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("yearsOfExperience"), filterRequest.getMaxExperience()));
            }

            // Farming type filter
            if (filterRequest.getFarmingType() != null && !filterRequest.getFarmingType().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("farmingType")),
                        "%" + filterRequest.getFarmingType().toLowerCase() + "%"));
            }

            // Irrigation type filter
            if (filterRequest.getIrrigationType() != null && !filterRequest.getIrrigationType().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("irrigationType")),
                        "%" + filterRequest.getIrrigationType().toLowerCase() + "%"));
            }

            // Primary crops filter
            if (filterRequest.getPrimaryCrops() != null && !filterRequest.getPrimaryCrops().trim().isEmpty()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("primaryCrops")),
                        "%" + filterRequest.getPrimaryCrops().toLowerCase() + "%"));
            }

            // Search term filter
            if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
                String searchPattern = "%" + filterRequest.getSearchTerm().toLowerCase() + "%";
                Predicate farmNameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("farmName")), searchPattern);
                Predicate locationMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), searchPattern);
                Predicate userNameMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("user").get("fullName")), searchPattern);

                predicates.add(criteriaBuilder.or(farmNameMatch, locationMatch, userNameMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void sendFarmerRegistrationNotificationToAdmins(Farmer farmer) {
        // Get admin users and send notification
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            notificationService.sendNotificationToUser(
                    admin.getId(),
                    "New Farmer Registration",
                    "A new farmer " + farmer.getUser().getFullName() + " has registered and needs verification.",
                    com.farmerpoll.enums.NotificationType.FARMER_VERIFICATION
            );
        }
    }

    private Double calculateAverageExperience() {
        List<Farmer> verifiedFarmers = farmerRepository.findByStatus(FarmerStatus.VERIFIED);
        if (verifiedFarmers.isEmpty()) return 0.0;

        return verifiedFarmers.stream()
                .filter(f -> f.getYearsOfExperience() != null)
                .mapToInt(Farmer::getYearsOfExperience)
                .average()
                .orElse(0.0);
    }

    private Map<String, Long> getFarmingTypeDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Farmer> farmers = farmerRepository.findByStatus(FarmerStatus.VERIFIED);

        farmers.stream()
                .filter(f -> f.getFarmingType() != null)
                .collect(Collectors.groupingBy(Farmer::getFarmingType, Collectors.counting()))
                .forEach(distribution::put);

        return distribution;
    }

    private Map<String, Long> getIrrigationTypeDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Farmer> farmers = farmerRepository.findByStatus(FarmerStatus.VERIFIED);

        farmers.stream()
                .filter(f -> f.getIrrigationType() != null)
                .collect(Collectors.groupingBy(Farmer::getIrrigationType, Collectors.counting()))
                .forEach(distribution::put);

        return distribution;
    }

    private Long calculateFarmersVerifiedThisMonth() {
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        List<Farmer> farmers = farmerRepository.findByVerifiedAtBetween(thisMonth, LocalDateTime.now());
        return (long) farmers.size();
    }

    private Double calculateRetentionRate() {
        // Calculate farmer retention (active vs total registered)
        long totalFarmers = farmerRepository.count();
        long activeFarmers = farmerRepository.countByIsActiveTrue();

        if (totalFarmers == 0) return 100.0;
        return (activeFarmers * 100.0) / totalFarmers;
    }

    private Long getVoteCountForFarmer(Farmer farmer) {
        return voteRepository.countByFarmer(farmer);
    }

    private Double calculateProfileCompletion(Farmer farmer) {
        int totalFields = 20; // Total number of profile fields
        int completedFields = 0;

        // Check each field
        if (farmer.getFarmName() != null && !farmer.getFarmName().trim().isEmpty()) completedFields++;
        if (farmer.getLocation() != null && !farmer.getLocation().trim().isEmpty()) completedFields++;
        if (farmer.getFarmSize() != null) completedFields++;
        if (farmer.getAadharNumber() != null && !farmer.getAadharNumber().trim().isEmpty()) completedFields++;
        if (farmer.getPinCode() != null && !farmer.getPinCode().trim().isEmpty()) completedFields++;
        if (farmer.getAddress() != null && !farmer.getAddress().trim().isEmpty()) completedFields++;
        if (farmer.getState() != null && !farmer.getState().trim().isEmpty()) completedFields++;
        if (farmer.getDistrict() != null && !farmer.getDistrict().trim().isEmpty()) completedFields++;
        if (farmer.getVillage() != null && !farmer.getVillage().trim().isEmpty()) completedFields++;
        if (farmer.getYearsOfExperience() != null) completedFields++;
        if (farmer.getPrimaryCrops() != null && !farmer.getPrimaryCrops().trim().isEmpty()) completedFields++;
        if (farmer.getFarmingType() != null && !farmer.getFarmingType().trim().isEmpty()) completedFields++;
        if (farmer.getIrrigationType() != null && !farmer.getIrrigationType().trim().isEmpty()) completedFields++;
        if (farmer.getAnnualIncome() != null) completedFields++;
        if (farmer.getBankAccountNumber() != null && !farmer.getBankAccountNumber().trim().isEmpty()) completedFields++;
        if (farmer.getIfscCode() != null && !farmer.getIfscCode().trim().isEmpty()) completedFields++;
        if (farmer.getVerificationDocument() != null && !farmer.getVerificationDocument().trim().isEmpty()) completedFields++;

        // User fields
        if (farmer.getUser().getFullName() != null && !farmer.getUser().getFullName().trim().isEmpty()) completedFields++;
        if (farmer.getUser().getPhoneNumber() != null && !farmer.getUser().getPhoneNumber().trim().isEmpty()) completedFields++;
        if (farmer.getUser().getBio() != null && !farmer.getUser().getBio().trim().isEmpty()) completedFields++;

        return (completedFields * 100.0) / totalFields;
    }
}
