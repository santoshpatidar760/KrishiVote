package com.farmerpoll.service.impl;

import com.farmerpoll.dto.request.poll.VoteRequest;
import com.farmerpoll.dto.response.poll.VoteResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.enums.VoteWeight;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.exception.BadRequestException;
import com.farmerpoll.exception.UnauthorizedException;
import com.farmerpoll.repository.VoteRepository;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.repository.PollOptionRepository;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.service.interfaces.VotingService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.AnalyticsService;
import com.farmerpoll.mapper.VoteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class VotingServiceImpl implements VotingService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private VoteMapper voteMapper;

    @Override
    public VoteResponse castVote(Long farmerId, VoteRequest request) {
        // Validate farmer
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Check if farmer is verified and active
        if (farmer.getStatus() != FarmerStatus.VERIFIED) {
            throw new UnauthorizedException("Only verified farmers can vote");
        }

        if (!farmer.getIsActive()) {
            throw new UnauthorizedException("Farmer account is inactive");
        }

        // Validate poll
        Poll poll = pollRepository.findById(request.getPollId())
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + request.getPollId()));

        // Check if poll allows voting
        if (!canVoteOnPoll(poll, farmer)) {
            throw new BadRequestException("Voting is not allowed on this poll");
        }

        // Validate poll option
        PollOption pollOption = pollOptionRepository.findById(request.getPollOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Poll option not found with id: " + request.getPollOptionId()));

        // Check if poll option belongs to the poll
        if (!pollOption.getPoll().getId().equals(request.getPollId())) {
            throw new BadRequestException("Poll option does not belong to the specified poll");
        }

        // Check if option is active
        if (!pollOption.getIsActive()) {
            throw new BadRequestException("This poll option is no longer active");
        }

        // Check for existing vote if multiple votes not allowed
        if (!poll.getAllowMultipleVotes()) {
            Optional<Vote> existingVote = voteRepository.findByPollAndFarmerAndIsActiveTrue(poll, farmer);
            if (existingVote.isPresent()) {
                throw new BadRequestException("You have already voted on this poll. Multiple votes are not allowed.");
            }
        }

        // Calculate vote weight
        VoteWeight voteWeight = calculateVoteWeight(farmer);
        Double weightValue = getVoteWeightValue(voteWeight);

        // Create vote
        Vote vote = new Vote();
        vote.setPoll(poll);
        vote.setFarmer(farmer);
        vote.setPollOption(pollOption);
        vote.setReason(request.getReason());
        vote.setWeight(voteWeight);
        vote.setWeightValue(weightValue);
        vote.setTimestamp(LocalDateTime.now());
        vote.setIpAddress(request.getLocation()); // Simplified
        vote.setDeviceType(request.getDeviceType());
        vote.setLocation(request.getLocation());
        vote.setConfidenceLevel(request.getConfidenceLevel());
        vote.setIsActive(true);
        vote.setIsAnonymous(request.getIsAnonymous());
        vote.setVerificationStatus("VERIFIED");

        // Save vote
        vote = voteRepository.save(vote);

        // Update poll option vote count
        updatePollOptionVoteCount(pollOption);

        // Update poll total votes
        updatePollTotalVotes(poll);

        // Update poll option percentages
        updatePollOptionPercentages(poll);

        // Send vote confirmation notification asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendVoteConfirmationNotification(farmerId, poll.getId());
            } catch (Exception e) {
                // Log error but don't fail the vote
            }
        });

        // Update analytics asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                analyticsService.calculatePollAnalytics(poll.getId());
            } catch (Exception e) {
                // Log error
            }
        });

        return voteMapper.toVoteResponse(vote);
    }

    @Override
    public VoteResponse changeVote(Long farmerId, Long pollId, VoteRequest request) {
        // Validate farmer
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Validate poll
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Check if poll allows vote changes
        if (!poll.getAllowVoteChange()) {
            throw new BadRequestException("Vote changes are not allowed on this poll");
        }

        // Check if poll is still active and within time range
        if (!canVoteOnPoll(poll, farmer)) {
            throw new BadRequestException("Poll is no longer accepting votes");
        }

        // Find existing vote
        Vote existingVote = voteRepository.findByPollAndFarmerAndIsActiveTrue(poll, farmer)
                .orElseThrow(() -> new ResourceNotFoundException("No existing vote found to change"));

        // Validate new poll option
        PollOption newPollOption = pollOptionRepository.findById(request.getPollOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Poll option not found with id: " + request.getPollOptionId()));

        // Check if it's actually a different option
        if (existingVote.getPollOption().getId().equals(newPollOption.getId())) {
            throw new BadRequestException("You have already voted for this option");
        }

        // Store reference to old option for count updates
        PollOption oldPollOption = existingVote.getPollOption();

        // Update existing vote
        existingVote.setPollOption(newPollOption);
        existingVote.setReason(request.getReason());
        existingVote.setTimestamp(LocalDateTime.now());
        existingVote.setConfidenceLevel(request.getConfidenceLevel());
        existingVote.setIsAnonymous(request.getIsAnonymous());
        existingVote.setChangedAt(LocalDateTime.now());
        existingVote.setPreviousVoteId(existingVote.getId()); // Self-reference for tracking

        // Save updated vote
        existingVote = voteRepository.save(existingVote);

        // Update vote counts for both old and new options
        updatePollOptionVoteCount(oldPollOption);
        updatePollOptionVoteCount(newPollOption);

        // Update poll option percentages
        updatePollOptionPercentages(poll);

        // Send vote change notification
        CompletableFuture.runAsync(() -> {
            try {
                notificationService.sendVoteConfirmationNotification(farmerId, pollId);
            } catch (Exception e) {
                // Log error
            }
        });

        return voteMapper.toVoteResponse(existingVote);
    }

    @Override
    public ApiResponse removeVote(Long farmerId, Long pollId) {
        // Validate farmer
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found with id: " + farmerId));

        // Validate poll
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        // Find existing vote
        Vote existingVote = voteRepository.findByPollAndFarmerAndIsActiveTrue(poll, farmer)
                .orElseThrow(() -> new ResourceNotFoundException("No vote found to remove"));

        // Check if vote removal is allowed (business rule)
        if (!canRemoveVote(poll, existingVote)) {
            throw new BadRequestException("Vote removal is not allowed at this time");
        }

        // Deactivate vote instead of deleting
        existingVote.setIsActive(false);
        existingVote.setChangedAt(LocalDateTime.now());
        voteRepository.save(existingVote);

        // Update poll option vote count
        updatePollOptionVoteCount(existingVote.getPollOption());

        // Update poll total votes
        updatePollTotalVotes(poll);

        // Update poll option percentages
        updatePollOptionPercentages(poll);

        return ApiResponse.success("Vote removed successfully");
    }

    @Override
    public VoteResponse getVoteById(Long voteId) {
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found with id: " + voteId));
        return voteMapper.toVoteResponse(vote);
    }

    @Override
    public VoteResponse getFarmerVoteForPoll(Long farmerId, Long pollId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Vote vote = voteRepository.findByPollAndFarmerAndIsActiveTrue(poll, farmer)
                .orElseThrow(() -> new ResourceNotFoundException("No vote found for this farmer on this poll"));

        return voteMapper.toVoteResponse(vote);
    }

    @Override
    public boolean hasFarmerVotedOnPoll(Long farmerId, Long pollId) {
        return voteRepository.existsByPollIdAndFarmerIdAndIsActiveTrue(pollId, farmerId);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesForPoll(Long pollId, Pageable pageable) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Page<Vote> votes = voteRepository.findByPollAndIsActiveTrueOrderByTimestampDesc(poll, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesByFarmer(Long farmerId, Pageable pageable) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        Page<Vote> votes = voteRepository.findByFarmerAndIsActiveTrueOrderByTimestampDesc(farmer, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesByPollOption(Long pollOptionId, Pageable pageable) {
        PollOption pollOption = pollOptionRepository.findById(pollOptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll option not found"));

        Page<Vote> votes = voteRepository.findByPollOptionAndIsActiveTrueOrderByTimestampDesc(pollOption, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesByWeight(VoteWeight weight, Pageable pageable) {
        Page<Vote> votes = voteRepository.findByWeightAndIsActiveTrueOrderByTimestampDesc(weight, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public List<VoteResponse> getRecentVotes(Integer limit) {
        List<Vote> votes = voteRepository.findRecentVotes(limit);
        return votes.stream()
                .map(voteMapper::toVoteResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PagedResponse<VoteResponse> getVotesInTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        Page<Vote> votes = voteRepository.findByTimestampBetweenAndIsActiveTrue(startTime, endTime, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesByLocation(String location, Pageable pageable) {
        Page<Vote> votes = voteRepository.findByLocationContainingIgnoreCaseAndIsActiveTrue(location, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getAnonymousVotes(Pageable pageable) {
        Page<Vote> votes = voteRepository.findByIsAnonymousTrueAndIsActiveTrue(pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getVotesWithReasons(Long pollId, Pageable pageable) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Page<Vote> votes = voteRepository.findByPollAndReasonIsNotNullAndIsActiveTrue(poll, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getExpertVotes(Long pollId, Pageable pageable) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Page<Vote> votes = voteRepository.findByPollAndWeightAndIsActiveTrue(poll, VoteWeight.EXPERT, pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public PagedResponse<VoteResponse> getChangedVotes(Pageable pageable) {
        Page<Vote> votes = voteRepository.findByPreviousVoteIdIsNotNullAndIsActiveTrue(pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public boolean validateVoteRequest(Long farmerId, VoteRequest request) {
        try {
            // Validate farmer exists and is active
            Farmer farmer = farmerRepository.findById(farmerId).orElse(null);
            if (farmer == null || !farmer.getIsActive() || farmer.getStatus() != FarmerStatus.VERIFIED) {
                return false;
            }

            // Validate poll exists and is active
            Poll poll = pollRepository.findById(request.getPollId()).orElse(null);
            if (poll == null || !canVoteOnPoll(poll, farmer)) {
                return false;
            }

            // Validate poll option exists and belongs to poll
            PollOption pollOption = pollOptionRepository.findById(request.getPollOptionId()).orElse(null);
            if (pollOption == null || !pollOption.getPoll().getId().equals(request.getPollId())) {
                return false;
            }

            // Check for duplicate votes if not allowed
            if (!poll.getAllowMultipleVotes()) {
                return !voteRepository.existsByPollIdAndFarmerIdAndIsActiveTrue(request.getPollId(), farmerId);
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public VoteWeight calculateVoteWeight(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId).orElse(null);
        if (farmer == null) return VoteWeight.NORMAL;

        // Calculate vote weight based on farmer's experience and verified status
        if (farmer.getStatus() != FarmerStatus.VERIFIED) {
            return VoteWeight.LOW;
        }

        Integer experience = farmer.getYearsOfExperience();
        if (experience == null) return VoteWeight.NORMAL;

        if (experience >= 20) {
            return VoteWeight.EXPERT;
        } else if (experience >= 10) {
            return VoteWeight.HIGH;
        } else if (experience >= 5) {
            return VoteWeight.NORMAL;
        } else {
            return VoteWeight.LOW;
        }
    }

    @Override
    public Object getVoteStatisticsForPoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("pollId", pollId);
        stats.put("pollTitle", poll.getTitle());
        stats.put("totalVotes", poll.getTotalVotes());
        stats.put("uniqueVoters", voteRepository.countUniqueFarmersByPoll(poll));
        stats.put("votesWithReasons", voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll));
        stats.put("anonymousVotes", voteRepository.countByPollAndIsAnonymousTrueAndIsActiveTrue(poll));
        stats.put("expertVotes", voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.EXPERT));
        stats.put("highWeightVotes", voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.HIGH));
        stats.put("normalWeightVotes", voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.NORMAL));
        stats.put("lowWeightVotes", voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.LOW));
        stats.put("changedVotes", voteRepository.countByPollAndPreviousVoteIdIsNotNullAndIsActiveTrue(poll));

        return stats;
    }

    @Override
    public Object getVoteDistributionForPoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        Map<String, Object> distribution = new HashMap<>();

        for (PollOption option : options) {
            Map<String, Object> optionData = new HashMap<>();
            optionData.put("optionText", option.getOptionText());
            optionData.put("voteCount", option.getVoteCount());
            optionData.put("percentage", option.getPercentage());
            distribution.put("option_" + option.getId(), optionData);
        }

        return distribution;
    }

    @Override
    public Object getWeightedVoteDistribution(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        List<Object[]> weightedResults = voteRepository.getWeightedVoteDistribution(poll);
        Map<String, Object> distribution = new HashMap<>();

        for (Object[] result : weightedResults) {
            Long optionId = (Long) result[0];
            String optionText = (String) result[1];
            Double weightedScore = (Double) result[2];
            Long voteCount = (Long) result[3];

            Map<String, Object> optionData = new HashMap<>();
            optionData.put("optionText", optionText);
            optionData.put("voteCount", voteCount);
            optionData.put("weightedScore", weightedScore);
            distribution.put("option_" + optionId, optionData);
        }

        return distribution;
    }

    @Override
    public Object getVoteTimelineForPoll(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        List<Object[]> timeline = voteRepository.getVoteTimeline(poll);
        List<Map<String, Object>> timelineData = new ArrayList<>();

        for (Object[] entry : timeline) {
            Map<String, Object> timePoint = new HashMap<>();
            timePoint.put("date", entry[0]);
            timePoint.put("voteCount", entry[1]);
            timePoint.put("cumulativeVotes", entry[2]);
            timelineData.add(timePoint);
        }

        return timelineData;
    }

    @Override
    public Object getVotingPatternsByRegion(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        List<Object[]> patterns = voteRepository.getVotingPatternsByRegion(poll);
        Map<String, Object> regionPatterns = new HashMap<>();

        for (Object[] pattern : patterns) {
            String region = (String) pattern[0];
            String topOption = (String) pattern[1];
            Long voteCount = (Long) pattern[2];

            Map<String, Object> regionData = new HashMap<>();
            regionData.put("topOption", topOption);
            regionData.put("voteCount", voteCount);
            regionPatterns.put(region, regionData);
        }

        return regionPatterns;
    }

    @Override
    public Object getFarmerVotingHistory(Long farmerId) {
        Farmer farmer = farmerRepository.findById(farmerId)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));

        Map<String, Object> history = new HashMap<>();
        history.put("farmerId", farmerId);
        history.put("farmerName", farmer.getUser().getFullName());
        history.put("totalVotes", voteRepository.countByFarmerAndIsActiveTrue(farmer));
        history.put("votesThisMonth", voteRepository.countFarmerVotesInCurrentMonth(farmer));
        history.put("averageConfidence", voteRepository.getAverageConfidenceLevel(farmer));
        history.put("votesWithReasons", voteRepository.countByFarmerAndReasonIsNotNullAndIsActiveTrue(farmer));
        history.put("changedVotes", voteRepository.countByFarmerAndPreviousVoteIdIsNotNullAndIsActiveTrue(farmer));

        // Recent votes
        List<Vote> recentVotes = voteRepository.findByFarmerAndIsActiveTrueOrderByTimestampDesc(farmer,
                org.springframework.data.domain.PageRequest.of(0, 10)).getContent();
        List<Map<String, Object>> recentVoteData = recentVotes.stream().map(vote -> {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("pollTitle", vote.getPoll().getTitle());
            voteData.put("optionText", vote.getPollOption().getOptionText());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("weight", vote.getWeight());
            return voteData;
        }).collect(Collectors.toList());

        history.put("recentVotes", recentVoteData);

        return history;
    }

    @Override
    public Object getVoteConfidenceAnalysis(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> analysis = new HashMap<>();
        analysis.put("averageConfidence", voteRepository.getAverageConfidenceForPoll(poll));
        analysis.put("highConfidenceVotes", voteRepository.countByPollAndConfidenceLevelGreaterThanAndIsActiveTrue(poll, 80));
        analysis.put("mediumConfidenceVotes", voteRepository.countByPollAndConfidenceLevelBetweenAndIsActiveTrue(poll, 50, 80));
        analysis.put("lowConfidenceVotes", voteRepository.countByPollAndConfidenceLevelLessThanAndIsActiveTrue(poll, 50));

        // Confidence by option
        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        Map<String, Object> confidenceByOption = new HashMap<>();

        for (PollOption option : options) {
            Double avgConfidence = voteRepository.getAverageConfidenceForPollOption(option);
            confidenceByOption.put(option.getOptionText(), avgConfidence);
        }

        analysis.put("confidenceByOption", confidenceByOption);

        return analysis;
    }

    @Override
    public ApiResponse bulkValidateVotes(List<Long> voteIds) {
        int validatedCount = 0;
        for (Long voteId : voteIds) {
            try {
                Vote vote = voteRepository.findById(voteId).orElse(null);
                if (vote != null && vote.getIsActive()) {
                    vote.setVerificationStatus("VALIDATED");
                    voteRepository.save(vote);
                    validatedCount++;
                }
            } catch (Exception e) {
                // Log error and continue
            }
        }

        return ApiResponse.success("Validated " + validatedCount + " votes successfully");
    }

    @Override
    public Object getVoteInsights(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> insights = new HashMap<>();

        // Participation insights
        Long totalEligibleFarmers = farmerRepository.countByStatusAndIsActive(FarmerStatus.VERIFIED, true);
        Long actualVoters = voteRepository.countUniqueFarmersByPoll(poll);
        Double participationRate = (actualVoters.doubleValue() / totalEligibleFarmers.doubleValue()) * 100;

        insights.put("participationRate", participationRate);
        insights.put("eligibleFarmers", totalEligibleFarmers);
        insights.put("actualVoters", actualVoters);

        // Voting pattern insights
        LocalDateTime peakVotingTime = voteRepository.getPeakVotingTime(poll);
        insights.put("peakVotingTime", peakVotingTime);

        // Regional insights
        List<Object[]> regionalData = voteRepository.getVotingPatternsByRegion(poll);
        insights.put("topVotingRegions", regionalData);

        // Engagement insights
        Long votesWithReasons = voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll);
        Double reasonsPercentage = (votesWithReasons.doubleValue() / poll.getTotalVotes().doubleValue()) * 100;
        insights.put("votesWithReasonsPercentage", reasonsPercentage);

        return insights;
    }

    @Override
    public Object getVoteDemographics(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> demographics = new HashMap<>();

        // Experience-based demographics
        List<Object[]> experienceBreakdown = voteRepository.getVotesByExperience(poll);
        Map<String, Long> experienceData = new HashMap<>();
        for (Object[] data : experienceBreakdown) {
            String experienceRange = (String) data[0];
            Long count = (Long) data[1];
            experienceData.put(experienceRange, count);
        }
        demographics.put("byExperience", experienceData);

        // Location-based demographics
        List<Object[]> locationBreakdown = voteRepository.getVotesByLocation(poll);
        Map<String, Long> locationData = new HashMap<>();
        for (Object[] data : locationBreakdown) {
            String location = (String) data[0];
            Long count = (Long) data[1];
            locationData.put(location, count);
        }
        demographics.put("byLocation", locationData);

        // Device-based demographics
        List<Object[]> deviceBreakdown = voteRepository.getVotesByDevice(poll);
        Map<String, Long> deviceData = new HashMap<>();
        for (Object[] data : deviceBreakdown) {
            String device = (String) data[0];
            Long count = (Long) data[1];
            deviceData.put(device, count);
        }
        demographics.put("byDevice", deviceData);

        return demographics;
    }

    @Override
    public Object getVoteEngagementMetrics(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> metrics = new HashMap<>();

        // Time-based metrics
        Double averageTimeToVote = calculateAverageTimeToVote(poll);
        metrics.put("averageTimeToVote", averageTimeToVote);

        // Engagement quality metrics
        Double averageConfidence = voteRepository.getAverageConfidenceForPoll(poll);
        metrics.put("averageConfidence", averageConfidence);

        Long votesWithReasons = voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll);
        Double reasonsRate = (votesWithReasons.doubleValue() / poll.getTotalVotes().doubleValue()) * 100;
        metrics.put("reasonsProvidedRate", reasonsRate);

        // Change patterns
        Long changedVotes = voteRepository.countByPollAndPreviousVoteIdIsNotNullAndIsActiveTrue(poll);
        Double changeRate = (changedVotes.doubleValue() / poll.getTotalVotes().doubleValue()) * 100;
        metrics.put("voteChangeRate", changeRate);

        // Weight distribution
        Map<VoteWeight, Long> weightDistribution = new HashMap<>();
        for (VoteWeight weight : VoteWeight.values()) {
            Long count = voteRepository.countByPollAndWeightAndIsActiveTrue(poll, weight);
            weightDistribution.put(weight, count);
        }
        metrics.put("weightDistribution", weightDistribution);

        return metrics;
    }

    @Override
    public ApiResponse markVoteAsVerified(Long voteId) {
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found"));

        vote.setVerificationStatus("VERIFIED");
        voteRepository.save(vote);

        return ApiResponse.success("Vote marked as verified successfully");
    }

    @Override
    public ApiResponse flagSuspiciousVote(Long voteId, String reason) {
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found"));

        vote.setVerificationStatus("FLAGGED");
        // You might want to add a reason field to Vote entity
        voteRepository.save(vote);

        return ApiResponse.success("Vote flagged as suspicious. Reason: " + reason);
    }

    @Override
    public PagedResponse<VoteResponse> getFlaggedVotes(Pageable pageable) {
        Page<Vote> votes = voteRepository.findByVerificationStatusAndIsActiveTrue("FLAGGED", pageable);
        return mapToVotePagedResponse(votes);
    }

    @Override
    public Vote getVoteEntity(Long voteId) {
        return voteRepository.findById(voteId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found with id: " + voteId));
    }

    @Override
    public Object exportVotesData(Long pollId, String format) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        List<Vote> votes = voteRepository.findByPollAndIsActiveTrueOrderByTimestampDesc(poll);

        if ("CSV".equalsIgnoreCase(format)) {
            return exportVotesToCsv(votes);
        } else if ("JSON".equalsIgnoreCase(format)) {
            return exportVotesToJson(votes);
        } else {
            throw new BadRequestException("Unsupported export format: " + format);
        }
    }

    @Override
    public Object getVoteSummary(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found"));

        Map<String, Object> summary = new HashMap<>();
        summary.put("pollId", pollId);
        summary.put("pollTitle", poll.getTitle());
        summary.put("totalVotes", poll.getTotalVotes());
        summary.put("uniqueVoters", voteRepository.countUniqueFarmersByPoll(poll));
        summary.put("startDate", poll.getStartDate());
        summary.put("endDate", poll.getEndDate());
        summary.put("status", poll.getStatus());

        // Top option
        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        if (!options.isEmpty()) {
            PollOption topOption = options.get(0);
            summary.put("leadingOption", topOption.getOptionText());
            summary.put("leadingVotes", topOption.getVoteCount());
            summary.put("leadingPercentage", topOption.getPercentage());
        }

        // Voting activity
        summary.put("averageConfidence", voteRepository.getAverageConfidenceForPoll(poll));
        summary.put("votesWithReasons", voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll));
        summary.put("expertVotes", voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.EXPERT));

        return summary;
    }

    // Private helper methods
    private boolean canVoteOnPoll(Poll poll, Farmer farmer) {
        // Check poll status
        if (poll.getStatus() != PollStatus.ACTIVE) {
            return false;
        }

        // Check time range
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(poll.getStartDate()) || now.isAfter(poll.getEndDate())) {
            return false;
        }

        // Check if poll is public or farmer has access
        if (!poll.getIsPublic()) {
            // Add additional access checks here if needed
            return false;
        }

        return true;
    }

    private boolean canRemoveVote(Poll poll, Vote vote) {
        // Business rules for vote removal
        if (poll.getStatus() != PollStatus.ACTIVE) {
            return false;
        }

        // Allow removal within first hour of voting
        LocalDateTime oneHourAfterVote = vote.getTimestamp().plusHours(1);
        return LocalDateTime.now().isBefore(oneHourAfterVote);
    }

    private Double getVoteWeightValue(VoteWeight weight) {
        switch (weight) {
            case LOW: return 0.5;
            case NORMAL: return 1.0;
            case HIGH: return 1.5;
            case EXPERT: return 2.0;
            default: return 1.0;
        }
    }

    private void updatePollOptionVoteCount(PollOption pollOption) {
        Long voteCount = voteRepository.countByPollOptionAndIsActiveTrue(pollOption);
        pollOption.setVoteCount(voteCount);
        pollOption.setUpdatedAt(LocalDateTime.now());
        pollOptionRepository.save(pollOption);
    }

    private void updatePollTotalVotes(Poll poll) {
        Long totalVotes = voteRepository.countByPollAndIsActiveTrue(poll);
        poll.setTotalVotes(totalVotes);
        poll.setUpdatedAt(LocalDateTime.now());
        pollRepository.save(poll);
    }

    private void updatePollOptionPercentages(Poll poll) {
        List<PollOption> options = pollOptionRepository.findByPollOrderByDisplayOrderAsc(poll.getId());
        Long totalVotes = poll.getTotalVotes();

        if (totalVotes > 0) {
            for (PollOption option : options) {
                double percentage = (option.getVoteCount().doubleValue() / totalVotes.doubleValue()) * 100.0;
                option.setPercentage(Math.round(percentage * 100.0) / 100.0); // Round to 2 decimal places
                option.setUpdatedAt(LocalDateTime.now());
            }
            pollOptionRepository.saveAll(options);
        }
    }

    private PagedResponse<VoteResponse> mapToVotePagedResponse(Page<Vote> votes) {
        List<VoteResponse> voteResponses = votes.getContent()
                .stream()
                .map(voteMapper::toVoteResponse)
                .collect(Collectors.toList());

        return PagedResponse.of(voteResponses, votes.getNumber(), votes.getSize(), votes.getTotalElements());
    }

    private Double calculateAverageTimeToVote(Poll poll) {
        // Calculate average time between poll start and vote timestamp
        List<Vote> votes = voteRepository.findByPollAndIsActiveTrueOrderByTimestampAsc(poll);
        if (votes.isEmpty()) return 0.0;

        double totalMinutes = 0.0;
        for (Vote vote : votes) {
            long minutes = java.time.Duration.between(poll.getStartDate(), vote.getTimestamp()).toMinutes();
            totalMinutes += minutes;
        }

        return totalMinutes / votes.size();
    }

    private String exportVotesToCsv(List<Vote> votes) {
        StringBuilder csv = new StringBuilder();
        csv.append("Vote ID,Poll ID,Poll Title,Farmer ID,Farmer Name,Option,Vote Weight,Timestamp,Reason,Confidence\n");

        for (Vote vote : votes) {
            csv.append(vote.getId()).append(",")
                    .append(vote.getPoll().getId()).append(",")
                    .append("\"").append(vote.getPoll().getTitle()).append("\",")
                    .append(vote.getFarmer().getId()).append(",")
                    .append("\"").append(vote.getFarmer().getUser().getFullName()).append("\",")
                    .append("\"").append(vote.getPollOption().getOptionText()).append("\",")
                    .append(vote.getWeight()).append(",")
                    .append(vote.getTimestamp()).append(",")
                    .append("\"").append(vote.getReason() != null ? vote.getReason() : "").append("\",")
                    .append(vote.getConfidenceLevel() != null ? vote.getConfidenceLevel() : "")
                    .append("\n");
        }

        return csv.toString();
    }

    private List<Map<String, Object>> exportVotesToJson(List<Vote> votes) {
        return votes.stream().map(vote -> {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("voteId", vote.getId());
            voteData.put("pollId", vote.getPoll().getId());
            voteData.put("pollTitle", vote.getPoll().getTitle());
            voteData.put("farmerId", vote.getFarmer().getId());
            voteData.put("farmerName", vote.getFarmer().getUser().getFullName());
            voteData.put("optionText", vote.getPollOption().getOptionText());
            voteData.put("voteWeight", vote.getWeight());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("reason", vote.getReason());
            voteData.put("confidenceLevel", vote.getConfidenceLevel());
            return voteData;
        }).collect(Collectors.toList());
    }
}
