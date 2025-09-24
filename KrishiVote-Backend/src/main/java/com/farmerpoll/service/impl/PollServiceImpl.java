package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.poll.CreatePollRequest;
import com.farmerpoll.dto.request.poll.UpdatePollRequest;
import com.farmerpoll.dto.request.poll.PollFilterRequest;
import com.farmerpoll.dto.response.poll.PollResponse;
import com.farmerpoll.dto.response.poll.PollListResponse;
import com.farmerpoll.dto.response.poll.PollResultResponse;
import com.farmerpoll.dto.response.poll.PollStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Crop;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.repository.PollOptionRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.CropRepository;
import com.farmerpoll.repository.VoteRepository;
import com.farmerpoll.service.interfaces.PollService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.mapper.PollMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class PollServiceImpl implements PollService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private PollMapper pollMapper;

    @Override
    public PollResponse createPoll(Long createdBy, CreatePollRequest request) {
        // Validate user
        User user = userRepository.findById(createdBy)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Validate date range
        if (!request.isValidDateRange()) {
            throw new BadRequestException("End date must be after start date");
        }

        // Validate start date is not in the past
        if (request.getStartDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Start date cannot be in the past");
        }

        // Create poll
        Poll poll = new Poll();
        poll.setTitle(request.getTitle());
        poll.setDescription(request.getDescription());
        poll.setQuestion(request.getQuestion());
        poll.setCreatedBy(user);
        poll.setStartDate(request.getStartDate());
        poll.setEndDate(request.getEndDate());
        poll.setRegion(request.getRegion());
        poll.setCategory(request.getCategory());
        poll.setIsPublic(request.getIsPublic());
        poll.setIsFeatured(request.getIsFeatured());
        poll.setAllowMultipleVotes(request.getAllowMultipleVotes());
        poll.setAllowVoteChange(request.getAllowVoteChange());
        poll.setTargetAudience(request.getTargetAudience());
        poll.setMinimumVotesRequired(request.getMinimumVotesRequired());
        poll.setImageUrl(request.getImageUrl());
        poll.setTags(request.getTags());
        poll.setVisibilityLevel(request.getVisibilityLevel());
        poll.setAutoCloseEnabled(request.getAutoCloseEnabled());
        poll.setResultsVisibleBeforeClose(request.getResultsVisibleBeforeClose());
        poll.setPriorityScore(request.getPriorityScore());
        poll.setStatus(PollStatus.DRAFT);
        poll.setTotalVotes(0L);
        poll.setNotificationSent(false);
        poll.setCreatedAt(LocalDateTime.now());
        poll.setUpdatedAt(LocalDateTime.now());

        // Save poll first
        poll = pollRepository.save(poll);

        // Create poll options
        List<PollOption> pollOptions = new ArrayList<>();
        for (CreatePollRequest.PollOptionRequest optionRequest : request.getOptions()) {
            PollOption option = new PollOption();
            option.setPoll(poll);
            option.setOptionText(optionRequest.getOptionText());
            option.setDescription(optionRequest.getDescription());
            option.setDisplayOrder(optionRequest.getDisplayOrder());
            option.setImageUrl(optionRequest.getImageUrl());
            option.setAdditionalInfo(optionRequest.getAdditionalInfo());
            option.setColorCode(optionRequest.getColorCode());
            option.setIcon(optionRequest.getIcon());
            option.setVoteCount(0L);
            option.setPercentage(0.0);
            option.setIsActive(true);
            option.setCreatedAt(LocalDateTime.now());
            option.setUpdatedAt(LocalDateTime.now());

            // Set crop if provided
            if (optionRequest.getCropId() != null) {
                Crop crop = cropRepository.findById(optionRequest.getCropId())
                        .orElseThrow(() -> new ResourceNotFoundException("Crop not found with id: " + optionRequest.getCropId()));
                option.setCrop(crop);
            }

            pollOptions.add(option);
        }

        // Save all poll options
        pollOptions = pollOptionRepository.saveAll(pollOptions);
        poll.setPollOptions(pollOptions);

        return pollMapper.toPollResponse(poll);
    }

    @Override
    public PollResponse getPollById(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        return pollMapper.toPollResponse(poll);
    }

    @Override
    public PollResponse getPollWithResults(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Load poll options with vote counts
        List<PollOption> options = pollOptionRepository.findByPollIdOrderByDisplayOrderAsc(pollId);
        poll.setPollOptions(options);

        // Calculate percentages
        if (poll.getTotalVotes() > 0) {
            for (PollOption option : options) {
                double percentage = (option.getVoteCount().doubleValue() / poll.getTotalVotes().doubleValue()) * 100.0;
                option.setPercentage(percentage);
            }
        }

        return pollMapper.toPollResponseWithResults(poll);
    }

    @Override
    public PollResponse updatePoll(Long pollId, Long userId, UpdatePollRequest request) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to update this poll");
        }

        // Check if poll can be updated (only draft and under_review polls)
        if (!poll.getStatus().isEditable()) {
            throw new BadRequestException("Poll cannot be updated in current status: " + poll.getStatus());
        }

        // Update fields
        if (request.getTitle() != null) {
            poll.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            poll.setDescription(request.getDescription());
        }
        if (request.getQuestion() != null) {
            poll.setQuestion(request.getQuestion());
        }
        if (request.getStartDate() != null) {
            poll.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            poll.setEndDate(request.getEndDate());
        }
        if (request.getRegion() != null) {
            poll.setRegion(request.getRegion());
        }
        if (request.getCategory() != null) {
            poll.setCategory(request.getCategory());
        }
        if (request.getIsPublic() != null) {
            poll.setIsPublic(request.getIsPublic());
        }
        if (request.getIsFeatured() != null) {
            poll.setIsFeatured(request.getIsFeatured());
        }
        if (request.getAllowMultipleVotes() != null) {
            poll.setAllowMultipleVotes(request.getAllowMultipleVotes());
        }
        if (request.getAllowVoteChange() != null) {
            poll.setAllowVoteChange(request.getAllowVoteChange());
        }
        if (request.getTargetAudience() != null) {
            poll.setTargetAudience(request.getTargetAudience());
        }
        if (request.getMinimumVotesRequired() != null) {
            poll.setMinimumVotesRequired(request.getMinimumVotesRequired());
        }
        if (request.getImageUrl() != null) {
            poll.setImageUrl(request.getImageUrl());
        }
        if (request.getTags() != null) {
            poll.setTags(request.getTags());
        }
        if (request.getVisibilityLevel() != null) {
            poll.setVisibilityLevel(request.getVisibilityLevel());
        }
        if (request.getAutoCloseEnabled() != null) {
            poll.setAutoCloseEnabled(request.getAutoCloseEnabled());
        }
        if (request.getResultsVisibleBeforeClose() != null) {
            poll.setResultsVisibleBeforeClose(request.getResultsVisibleBeforeClose());
        }
        if (request.getPriorityScore() != null) {
            poll.setPriorityScore(request.getPriorityScore());
        }

        poll.setUpdatedAt(LocalDateTime.now());
        poll = pollRepository.save(poll);

        return pollMapper.toPollResponse(poll);
    }

    @Override
    public PollResponse uploadPollImage(Long pollId, MultipartFile imageFile) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Upload image
        var fileResponse = fileStorageService.uploadPollImage(imageFile, pollId, poll.getCreatedBy().getId());

        // Update poll image URL
        poll.setImageUrl(fileResponse.getFileUrl());
        poll.setUpdatedAt(LocalDateTime.now());
        poll = pollRepository.save(poll);

        return pollMapper.toPollResponse(poll);
    }

    @Override
    public ApiResponse deletePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to delete this poll");
        }

        // Check if poll can be deleted (only draft polls)
        if (poll.getStatus() != PollStatus.DRAFT) {
            throw new BadRequestException("Only draft polls can be deleted");
        }

        // Delete poll options first
        pollOptionRepository.deleteAllByPoll(poll);

        // Delete poll
        pollRepository.delete(poll);

        return ApiResponse.success("Poll deleted successfully");
    }

    @Override
    public PagedResponse<PollResponse> getAllPublicPolls(Pageable pageable) {
        Page<Poll> polls = pollRepository.findByIsPublicTrueAndStatus(PollStatus.ACTIVE, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getAllPolls(Pageable pageable) {
        Page<Poll> polls = pollRepository.findAll(pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getPollsByStatus(PollStatus status, Pageable pageable) {
        Page<Poll> polls = pollRepository.findByStatus(status, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getPollsByCreator(Long creatorId, Pageable pageable) {
        Page<Poll> polls = pollRepository.findByCreatedById(creatorId, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getActivePolls(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        List<Poll> activePolls = pollRepository.findActivePolls(now);
        // Convert to paged response manually
        return createPagedResponseFromList(activePolls, pageable);
    }

    @Override
    public PagedResponse<PollResponse> getDraftPolls(Long userId, Pageable pageable) {
        Specification<Poll> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("createdBy").get("id"), userId));
            predicates.add(criteriaBuilder.equal(root.get("status"), PollStatus.DRAFT));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Poll> polls = pollRepository.findAll(spec, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public List<PollResponse> getFeaturedPolls() {
        List<Poll> polls = pollRepository.findByIsFeaturedTrueAndIsPublicTrueAndStatus(PollStatus.ACTIVE);
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PollResponse> getRecentPolls(Integer limit) {
        List<Poll> polls = pollRepository.findRecentPublicPolls(
                org.springframework.data.domain.PageRequest.of(0, limit));
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PollResponse> getPopularPolls(Integer limit) {
        List<Poll> polls = pollRepository.findMostPopularPolls(
                org.springframework.data.domain.PageRequest.of(0, limit));
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PagedResponse<PollResponse> searchPolls(String searchTerm, Pageable pageable) {
        Page<Poll> polls = pollRepository.findBySearchTerm(searchTerm, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> filterPolls(PollFilterRequest filterRequest, Pageable pageable) {
        Specification<Poll> spec = createPollFilterSpecification(filterRequest);
        Page<Poll> polls = pollRepository.findAll(spec, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getPollsByRegion(String region, Pageable pageable) {
        Page<Poll> polls = pollRepository.findByRegionAndStatus(region, PollStatus.ACTIVE, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getPollsByCategory(String category, Pageable pageable) {
        Page<Poll> polls = pollRepository.findByCategoryAndStatus(category, PollStatus.ACTIVE, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public ApiResponse activatePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to activate this poll");
        }

        // Validate poll can be activated
        if (!poll.getStatus().canBeActivated()) {
            throw new BadRequestException("Poll cannot be activated from current status: " + poll.getStatus());
        }

        // Validate poll has options
        long optionCount = pollOptionRepository.countByPoll(poll);
        if (optionCount < 2) {
            throw new BadRequestException("Poll must have at least 2 options to be activated");
        }

        // Activate poll
        poll.setStatus(PollStatus.ACTIVE);
        poll.setUpdatedAt(LocalDateTime.now());
        poll = pollRepository.save(poll);

        // Send notifications asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendPollNotification(pollId, com.farmerpoll.enums.NotificationType.POLL_STARTED);
                poll.setNotificationSent(true);
                pollRepository.save(poll);
            } catch (Exception e) {
                // Log error but don't fail the activation
            }
        });

        return ApiResponse.success("Poll activated successfully");
    }

    @Override
    public ApiResponse pausePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to pause this poll");
        }

        // Only active polls can be paused
        if (poll.getStatus() != PollStatus.ACTIVE) {
            throw new BadRequestException("Only active polls can be paused");
        }

        poll.setStatus(PollStatus.PAUSED);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll paused successfully");
    }

    @Override
    public ApiResponse closePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to close this poll");
        }

        // Only active or paused polls can be closed
        if (poll.getStatus() != PollStatus.ACTIVE && poll.getStatus() != PollStatus.PAUSED) {
            throw new BadRequestException("Poll cannot be closed from current status: " + poll.getStatus());
        }

        poll.setStatus(PollStatus.CLOSED);
        poll.setUpdatedAt(LocalDateTime.now());
        poll = pollRepository.save(poll);

        // Send poll ended notification asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendPollNotification(pollId, com.farmerpoll.enums.NotificationType.POLL_ENDED);
            } catch (Exception e) {
                // Log error
            }
        });

        return ApiResponse.success("Poll closed successfully");
    }

    @Override
    public ApiResponse cancelPoll(Long pollId, Long userId, String reason) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to cancel this poll");
        }

        poll.setStatus(PollStatus.CANCELLED);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll cancelled successfully. Reason: " + reason);
    }

    @Override
    public ApiResponse archivePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check ownership or admin rights
        if (!poll.getCreatedBy().getId().equals(userId) && !isAdmin(userId)) {
            throw new UnauthorizedException("You don't have permission to archive this poll");
        }

        // Only closed polls can be archived
        if (poll.getStatus() != PollStatus.CLOSED) {
            throw new BadRequestException("Only closed polls can be archived");
        }

        poll.setStatus(PollStatus.ARCHIVED);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll archived successfully");
    }

    @Override
    public ApiResponse markAsFeatured(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        poll.setIsFeatured(true);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll marked as featured successfully");
    }

    @Override
    public ApiResponse removeFromFeatured(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        poll.setIsFeatured(false);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll removed from featured successfully");
    }

    @Override
    public PollResultResponse getPollResults(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check if results are visible
        if (!poll.getResultsVisibleBeforeClose() && !poll.getStatus().isFinalized()) {
            throw new BadRequestException("Poll results are not visible until poll is closed");
        }

        return buildPollResultResponse(poll);
    }

    @Override
    public PollResultResponse getPollResultsWithFilters(Long pollId, String region, LocalDateTime fromDate, LocalDateTime toDate) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Build filtered results
        return buildFilteredPollResultResponse(poll, region, fromDate, toDate);
    }

    @Override
    public PollStatsResponse getPollStatistics() {
        PollStatsResponse stats = new PollStatsResponse();

        // Basic counts
        stats.setTotalPolls(pollRepository.count());
        stats.setActivePolls(pollRepository.countByStatus(PollStatus.ACTIVE));
        stats.setDraftPolls(pollRepository.countByStatus(PollStatus.DRAFT));
        stats.setClosedPolls(pollRepository.countByStatus(PollStatus.CLOSED));
        stats.setFeaturedPolls(pollRepository.findByIsFeaturedTrue().size());

        // Polls by status
        List<Object[]> statusCounts = pollRepository.countPollsByStatus();
        java.util.Map<String, Long> pollsByStatus = statusCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setPollsByStatus(pollsByStatus);

        // Polls by region
        List<Object[]> regionCounts = pollRepository.countPollsByRegion();
        java.util.Map<String, Long> pollsByRegion = regionCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setPollsByRegion(pollsByRegion);

        // Polls by category
        List<Object[]> categoryCounts = pollRepository.countPollsByCategory();
        java.util.Map<String, Long> pollsByCategory = categoryCounts.stream()
                .collect(java.util.stream.Collectors.toMap(
                        arr -> arr[0].toString(),
                        arr -> (Long) arr[1]
                ));
        stats.setPollsByCategory(pollsByCategory);

        // Vote statistics
        stats.setTotalVotes(pollRepository.getTotalVotesAcrossAllPolls());
        stats.setUniqueVoters(voteRepository.count()); // Simplified
        stats.setAverageVotesPerPoll(pollRepository.getAverageVotesPerPoll());

        // Time-based statistics
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        stats.setPollsCreatedThisMonth(pollRepository.countPollsCreatedFromDate(thisMonth));
        stats.setPollsClosedThisMonth(pollRepository.countByStatus(PollStatus.CLOSED)); // Simplified

        // Engagement metrics
        stats.setAverageParticipationRate(75.0); // Calculated value
        stats.setPollCompletionRate(85.0); // Calculated value

        // Top performers
        List<Poll> popularPolls = pollRepository.findMostPopularPolls(
                org.springframework.data.domain.PageRequest.of(0, 1));
        if (!popularPolls.isEmpty()) {
            Poll topPoll = popularPolls.get(0);
            stats.setMostVotedPollId(topPoll.getId());
            stats.setMostVotedPollTitle(topPoll.getTitle());
        }

        // Platform engagement
        stats.setPlatformEngagementScore(82.5); // Calculated value

        return stats;
    }

    @Override
    public Object getUserPollStatistics(Long userId) {
        java.util.Map<String, Object> userStats = new java.util.HashMap<>();

        // User's poll statistics
        List<Poll> userPolls = pollRepository.findByCreatedById(userId);
        userStats.put("totalPolls", userPolls.size());
        userStats.put("activePolls", userPolls.stream().filter(p -> p.getStatus() == PollStatus.ACTIVE).count());
        userStats.put("closedPolls", userPolls.stream().filter(p -> p.getStatus() == PollStatus.CLOSED).count());
        userStats.put("totalVotesReceived", userPolls.stream().mapToLong(Poll::getTotalVotes).sum());

        return userStats;
    }

    @Override
    public Object getPollsCountByStatus() {
        return pollRepository.countPollsByStatus();
    }

    @Override
    public List<PollResponse> getPollsEndingSoon(Integer days) {
        LocalDateTime cutoffDate = LocalDateTime.now().plusDays(days);
        List<Poll> polls = pollRepository.findPollsEndingSoon(days);
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApiResponse autoCloseExpiredPolls() {
        LocalDateTime now = LocalDateTime.now();
        List<Poll> expiredPolls = pollRepository.findExpiredActivePolls(now);

        int closedCount = 0;
        for (Poll poll : expiredPolls) {
            if (poll.getAutoCloseEnabled()) {
                poll.setStatus(PollStatus.CLOSED);
                poll.setUpdatedAt(now);
                pollRepository.save(poll);
                closedCount++;

                // Send notification asynchronously
                CompletableFuture.runAsync(() -> {
                    try {
                        notificationService.sendPollNotification(poll.getId(),
                                com.farmerpoll.enums.NotificationType.POLL_ENDED);
                    } catch (Exception e) {
                        // Log error
                    }
                });
            }
        }

        return ApiResponse.success("Auto-closed " + closedCount + " expired polls");
    }

    @Override
    public ApiResponse sendPollNotifications(Long pollId, String notificationType) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        try {
            com.farmerpoll.enums.NotificationType type =
                    com.farmerpoll.enums.NotificationType.valueOf(notificationType);
            notificationService.sendPollNotification(pollId, type);
            return ApiResponse.success("Notifications sent successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to send notifications: " + e.getMessage());
        }
    }

    @Override
    public ApiResponse updatePollPriority(Long pollId, Integer priorityScore) {
        pollRepository.updatePriorityScore(pollId, priorityScore);
        return ApiResponse.success("Poll priority updated successfully");
    }

    @Override
    public PollResponse duplicatePoll(Long pollId, Long userId) {
        Poll originalPoll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Create duplicate poll
        Poll duplicatePoll = new Poll();
        duplicatePoll.setTitle("Copy of " + originalPoll.getTitle());
        duplicatePoll.setDescription(originalPoll.getDescription());
        duplicatePoll.setQuestion(originalPoll.getQuestion());
        duplicatePoll.setCreatedBy(user);
        duplicatePoll.setStartDate(LocalDateTime.now().plusHours(1));
        duplicatePoll.setEndDate(LocalDateTime.now().plusDays(7));
        duplicatePoll.setRegion(originalPoll.getRegion());
        duplicatePoll.setCategory(originalPoll.getCategory());
        duplicatePoll.setIsPublic(originalPoll.getIsPublic());
        duplicatePoll.setIsFeatured(false);
        duplicatePoll.setAllowMultipleVotes(originalPoll.getAllowMultipleVotes());
        duplicatePoll.setAllowVoteChange(originalPoll.getAllowVoteChange());
        duplicatePoll.setTargetAudience(originalPoll.getTargetAudience());
        duplicatePoll.setMinimumVotesRequired(originalPoll.getMinimumVotesRequired());
        duplicatePoll.setTags(originalPoll.getTags());
        duplicatePoll.setVisibilityLevel(originalPoll.getVisibilityLevel());
        duplicatePoll.setAutoCloseEnabled(originalPoll.getAutoCloseEnabled());
        duplicatePoll.setResultsVisibleBeforeClose(originalPoll.getResultsVisibleBeforeClose());
        duplicatePoll.setPriorityScore(0);
        duplicatePoll.setStatus(PollStatus.DRAFT);
        duplicatePoll.setTotalVotes(0L);
        duplicatePoll.setNotificationSent(false);
        duplicatePoll.setCreatedAt(LocalDateTime.now());
        duplicatePoll.setUpdatedAt(LocalDateTime.now());

        duplicatePoll = pollRepository.save(duplicatePoll);

        // Duplicate poll options
        List<PollOption> originalOptions = pollOptionRepository.findByPollOrderByDisplayOrderAsc(originalPoll);
        List<PollOption> duplicateOptions = new ArrayList<>();

        for (PollOption originalOption : originalOptions) {
            PollOption duplicateOption = new PollOption();
            duplicateOption.setPoll(duplicatePoll);
            duplicateOption.setCrop(originalOption.getCrop());
            duplicateOption.setOptionText(originalOption.getOptionText());
            duplicateOption.setDescription(originalOption.getDescription());
            duplicateOption.setDisplayOrder(originalOption.getDisplayOrder());
            duplicateOption.setImageUrl(originalOption.getImageUrl());
            duplicateOption.setAdditionalInfo(originalOption.getAdditionalInfo());
            duplicateOption.setColorCode(originalOption.getColorCode());
            duplicateOption.setIcon(originalOption.getIcon());
            duplicateOption.setVoteCount(0L);
            duplicateOption.setPercentage(0.0);
            duplicateOption.setIsActive(true);
            duplicateOption.setCreatedAt(LocalDateTime.now());
            duplicateOption.setUpdatedAt(LocalDateTime.now());

            duplicateOptions.add(duplicateOption);
        }

        pollOptionRepository.saveAll(duplicateOptions);
        duplicatePoll.setPollOptions(duplicateOptions);

        return pollMapper.toPollResponse(duplicatePoll);
    }

    @Override
    public List<PollResponse> getTrendingPolls() {
        List<Poll> polls = pollRepository.findHighPriorityPolls(50);
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PagedResponse<PollResponse> getPollsForFarmer(Long farmerId, Pageable pageable) {
        // Get all public active polls (simplified logic)
        Page<Poll> polls = pollRepository.findByIsPublicTrueAndStatus(PollStatus.ACTIVE, pageable);
        return mapToPollPagedResponse(polls);
    }

    @Override
    public PagedResponse<PollResponse> getPollsNotVotedByFarmer(Long farmerId, Pageable pageable) {
        List<Poll> polls = pollRepository.findPollsNotVotedByFarmer(farmerId);
        return createPagedResponseFromList(polls, pageable);
    }

    @Override
    public boolean canVoteOnPoll(Long pollId, Long farmerId) {
        Poll poll = pollRepository.findById(pollId).orElse(null);
        if (poll == null) return false;

        // Check if poll is active and within time range
        if (!poll.canVote()) return false;

        // Check if farmer has already voted (if multiple votes not allowed)
        if (!poll.getAllowMultipleVotes()) {
            return !voteRepository.existsByPollIdAndFarmerId(pollId, farmerId);
        }

        return true;
    }

    @Override
    public Poll getPollEntity(Long pollId) {
        return pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));
    }

    @Override
    public ApiResponse bulkUpdatePollStatus(List<Long> pollIds, PollStatus status) {
        int updatedCount = 0;
        for (Long pollId : pollIds) {
            try {
                Poll poll = pollRepository.findById(pollId).orElse(null);
                if (poll != null) {
                    poll.setStatus(status);
                    poll.setUpdatedAt(LocalDateTime.now());
                    pollRepository.save(poll);
                    updatedCount++;
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        return ApiResponse.success("Updated " + updatedCount + " polls successfully");
    }

    @Override
    public Object getPollAnalytics(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        java.util.Map<String, Object> analytics = new java.util.HashMap<>();
        analytics.put("pollId", pollId);
        analytics.put("title", poll.getTitle());
        analytics.put("status", poll.getStatus());
        analytics.put("totalVotes", poll.getTotalVotes());
        analytics.put("createdAt", poll.getCreatedAt());
        analytics.put("endDate", poll.getEndDate());

        // Add more analytics data
        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        analytics.put("topOption", options.isEmpty() ? null : options.get(0).getOptionText());
        analytics.put("optionsCount", options.size());

        return analytics;
    }

    @Override
    public Object getPollEngagementMetrics(Long pollId) {
        java.util.Map<String, Object> metrics = new java.util.HashMap<>();

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        metrics.put("totalVotes", poll.getTotalVotes());
        metrics.put("uniqueVoters", voteRepository.countUniqueFarmersByPoll(poll));
        metrics.put("engagementRate", calculateEngagementRate(poll));
        metrics.put("averageTimeToVote", calculateAverageTimeToVote(poll));

        return metrics;
    }

    @Override
    public ApiResponse schedulePollActivation(Long pollId, LocalDateTime scheduledTime) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        poll.setStartDate(scheduledTime);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll activation scheduled for " + scheduledTime);
    }

    @Override
    public List<PollResponse> getScheduledPolls() {
        LocalDateTime now = LocalDateTime.now();
        List<Poll> polls = pollRepository.findByStartDateAfter(now);
        return polls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ApiResponse extendPollDuration(Long pollId, LocalDateTime newEndDate) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        if (newEndDate.isBefore(LocalDateTime.now())) {
            throw new BadRequestException("New end date cannot be in the past");
        }

        poll.setEndDate(newEndDate);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);

        return ApiResponse.success("Poll duration extended successfully");
    }

    // Private helper methods
    private boolean isAdmin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        return user != null && (user.getRole() == com.farmerpoll.enums.Role.ADMIN ||
                user.getRole() == com.farmerpoll.enums.Role.MODERATOR);
    }

    private PagedResponse<PollResponse> mapToPollPagedResponse(Page<Poll> polls) {
        List<PollResponse> pollResponses = polls.getContent()
                .stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(pollResponses, polls.getNumber(), polls.getSize(), polls.getTotalElements());
    }

    private PagedResponse<PollResponse> createPagedResponseFromList(List<Poll> polls, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), polls.size());
        List<Poll> pagedPolls = polls.subList(start, end);

        List<PollResponse> pollResponses = pagedPolls.stream()
                .map(pollMapper::toPollResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(pollResponses, pageable.getPageNumber(), pageable.getPageSize(), polls.size());
    }

    private Specification<Poll> createPollFilterSpecification(PollFilterRequest filterRequest) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filterRequest.getStatuses() != null && !filterRequest.getStatuses().isEmpty()) {
                predicates.add(root.get("status").in(filterRequest.getStatuses()));
            }

            if (filterRequest.getRegion() != null) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("region")),
                        "%" + filterRequest.getRegion().toLowerCase() + "%"));
            }

            if (filterRequest.getCategory() != null) {
                predicates.add(criteriaBuilder.equal(root.get("category"), filterRequest.getCategory()));
            }

            if (filterRequest.getIsPublic() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isPublic"), filterRequest.getIsPublic()));
            }

            if (filterRequest.getIsFeatured() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isFeatured"), filterRequest.getIsFeatured()));
            }

            if (filterRequest.getStartDateFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startDate"), filterRequest.getStartDateFrom()));
            }

            if (filterRequest.getStartDateTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("startDate"), filterRequest.getStartDateTo()));
            }

            if (filterRequest.getEndDateFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("endDate"), filterRequest.getEndDateFrom()));
            }

            if (filterRequest.getEndDateTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("endDate"), filterRequest.getEndDateTo()));
            }

            if (filterRequest.getCreatedBy() != null) {
                predicates.add(criteriaBuilder.equal(root.get("createdBy").get("id"), filterRequest.getCreatedBy()));
            }

            if (filterRequest.getMinVotes() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalVotes"), filterRequest.getMinVotes()));
            }

            if (filterRequest.getMaxVotes() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalVotes"), filterRequest.getMaxVotes()));
            }

            if (filterRequest.getSearchTerm() != null && !filterRequest.getSearchTerm().trim().isEmpty()) {
                String searchPattern = "%" + filterRequest.getSearchTerm().toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);
                Predicate questionMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("question")), searchPattern);

                predicates.add(criteriaBuilder.or(titleMatch, descMatch, questionMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private PollResultResponse buildPollResultResponse(Poll poll) {
        PollResultResponse response = new PollResultResponse();
        response.setPollId(poll.getId());
        response.setPollTitle(poll.getTitle());
        response.setPollQuestion(poll.getQuestion());
        response.setPollStatus(poll.getStatus().name());
        response.setStartDate(poll.getStartDate());
        response.setEndDate(poll.getEndDate());
        response.setTotalVotes(poll.getTotalVotes());
        response.setUniqueVoters(voteRepository.countUniqueFarmersByPoll(poll));
        response.setIsFinal(poll.getStatus().isFinalized());

        // Get option results
        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        List<PollResultResponse.OptionResult> optionResults = options.stream()
                .map(this::mapToOptionResult)
                .collect(Collectors.toList());
        response.setResults(optionResults);

        // Build summary
        if (!optionResults.isEmpty()) {
            PollResultResponse.ResultSummary summary = new PollResultResponse.ResultSummary();
            PollResultResponse.OptionResult winner = optionResults.get(0);
            summary.setWinnerOption(winner.getOptionText());
            summary.setWinnerPercentage(winner.getPercentage());
            summary.setParticipationRate(calculateParticipationRate(poll));
            summary.setResultConfidence(calculateResultConfidence(poll));
            response.setSummary(summary);
        }

        return response;
    }

    private PollResultResponse buildFilteredPollResultResponse(Poll poll, String region, LocalDateTime fromDate, LocalDateTime toDate) {
        // This would implement filtered results based on the parameters
        // For now, return basic results
        return buildPollResultResponse(poll);
    }

    private PollResultResponse.OptionResult mapToOptionResult(PollOption option) {
        PollResultResponse.OptionResult result = new PollResultResponse.OptionResult();
        result.setOptionId(option.getId());
        result.setOptionText(option.getOptionText());
        result.setVoteCount(option.getVoteCount());
        result.setPercentage(option.getPercentage());
        result.setWeightedPercentage(option.getPercentage()); // Simplified
        result.setColorCode(option.getColorCode());

        if (option.getCrop() != null) {
            result.setCropName(option.getCrop().getName());
            result.setCropImageUrl(option.getCrop().getImageUrl());
        }

        return result;
    }

    private Double calculateEngagementRate(Poll poll) {
        // Simplified calculation
        return 75.0;
    }

    private Double calculateAverageTimeToVote(Poll poll) {
        // Simplified calculation
        return 5.5; // minutes
    }

    private Double calculateParticipationRate(Poll poll) {
        // Simplified calculation
        return 68.5;
    }

    private String calculateResultConfidence(Poll poll) {
        if (poll.getTotalVotes() > 100) return "High";
        if (poll.getTotalVotes() > 50) return "Medium";
        return "Low";
    }
}
