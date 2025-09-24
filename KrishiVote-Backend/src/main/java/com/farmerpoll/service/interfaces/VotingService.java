package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.request.poll.VoteRequest;
import com.farmerpoll.dto.response.poll.VoteResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.enums.VoteWeight;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface VotingService {

    /**
     * Cast a vote on a poll
     */
    VoteResponse castVote(Long farmerId, VoteRequest request);

    /**
     * Change existing vote
     */
    VoteResponse changeVote(Long farmerId, Long pollId, VoteRequest request);

    /**
     * Remove vote (if allowed)
     */
    ApiResponse removeVote(Long farmerId, Long pollId);

    /**
     * Get vote by ID
     */
    VoteResponse getVoteById(Long voteId);

    /**
     * Get farmer's vote for a poll
     */
    VoteResponse getFarmerVoteForPoll(Long farmerId, Long pollId);

    /**
     * Check if farmer has voted on poll
     */
    boolean hasFarmerVotedOnPoll(Long farmerId, Long pollId);

    /**
     * Get all votes for a poll
     */
    PagedResponse<VoteResponse> getVotesForPoll(Long pollId, Pageable pageable);

    /**
     * Get all votes by farmer
     */
    PagedResponse<VoteResponse> getVotesByFarmer(Long farmerId, Pageable pageable);

    /**
     * Get votes by poll option
     */
    PagedResponse<VoteResponse> getVotesByPollOption(Long pollOptionId, Pageable pageable);

    /**
     * Get votes by weight
     */
    PagedResponse<VoteResponse> getVotesByWeight(VoteWeight weight, Pageable pageable);

    /**
     * Get recent votes
     */
    List<VoteResponse> getRecentVotes(Integer limit);

    /**
     * Get votes in time range
     */
    PagedResponse<VoteResponse> getVotesInTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * Get votes by location
     */
    PagedResponse<VoteResponse> getVotesByLocation(String location, Pageable pageable);

    /**
     * Get anonymous votes
     */
    PagedResponse<VoteResponse> getAnonymousVotes(Pageable pageable);

    /**
     * Get votes with reasons
     */
    PagedResponse<VoteResponse> getVotesWithReasons(Long pollId, Pageable pageable);

    /**
     * Get expert votes
     */
    PagedResponse<VoteResponse> getExpertVotes(Long pollId, Pageable pageable);

    /**
     * Get changed votes
     */
    PagedResponse<VoteResponse> getChangedVotes(Pageable pageable);

    /**
     * Validate vote request
     */
    boolean validateVoteRequest(Long farmerId, VoteRequest request);

    /**
     * Calculate vote weight
     */
    VoteWeight calculateVoteWeight(Long farmerId);

    /**
     * Get vote statistics for poll
     */
    Object getVoteStatisticsForPoll(Long pollId);

    /**
     * Get vote distribution for poll
     */
    Object getVoteDistributionForPoll(Long pollId);

    /**
     * Get weighted vote distribution
     */
    Object getWeightedVoteDistribution(Long pollId);

    /**
     * Get vote timeline for poll
     */
    Object getVoteTimelineForPoll(Long pollId);

    /**
     * Get voting patterns by region
     */
    Object getVotingPatternsByRegion(Long pollId);

    /**
     * Get farmer voting history
     */
    Object getFarmerVotingHistory(Long farmerId);

    /**
     * Get vote confidence analysis
     */
    Object getVoteConfidenceAnalysis(Long pollId);

    /**
     * Bulk validate votes
     */
    ApiResponse bulkValidateVotes(List<Long> voteIds);

    /**
     * Get vote insights
     */
    Object getVoteInsights(Long pollId);

    /**
     * Get vote demographics
     */
    Object getVoteDemographics(Long pollId);

    /**
     * Get vote engagement metrics
     */
    Object getVoteEngagementMetrics(Long pollId);

    /**
     * Mark vote as verified
     */
    ApiResponse markVoteAsVerified(Long voteId);

    /**
     * Flag suspicious vote
     */
    ApiResponse flagSuspiciousVote(Long voteId, String reason);

    /**
     * Get flagged votes
     */
    PagedResponse<VoteResponse> getFlaggedVotes(Pageable pageable);

    /**
     * Get vote entity for internal use
     */
    Vote getVoteEntity(Long voteId);

    /**
     * Export votes data
     */
    Object exportVotesData(Long pollId, String format);

    /**
     * Get vote summary
     */
    Object getVoteSummary(Long pollId);
}
