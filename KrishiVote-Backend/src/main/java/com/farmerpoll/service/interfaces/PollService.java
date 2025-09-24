package com.farmerpoll.service.interfaces;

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
import com.farmerpoll.enums.PollStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface PollService {

    /**
     * Create a new poll
     */
    PollResponse createPoll(Long createdBy, CreatePollRequest request);

    /**
     * Get poll by ID
     */
    PollResponse getPollById(Long pollId);

    /**
     * Get poll with results
     */
    PollResponse getPollWithResults(Long pollId);

    /**
     * Update poll information
     */
    PollResponse updatePoll(Long pollId, Long userId, UpdatePollRequest request);

    /**
     * Upload poll image
     */
    PollResponse uploadPollImage(Long pollId, MultipartFile imageFile);

    /**
     * Delete poll
     */
    ApiResponse deletePoll(Long pollId, Long userId);

    /**
     * Get all public polls
     */
    PagedResponse<PollResponse> getAllPublicPolls(Pageable pageable);

    /**
     * Get all polls (admin only)
     */
    PagedResponse<PollResponse> getAllPolls(Pageable pageable);

    /**
     * Get polls by status
     */
    PagedResponse<PollResponse> getPollsByStatus(PollStatus status, Pageable pageable);

    /**
     * Get polls by creator
     */
    PagedResponse<PollResponse> getPollsByCreator(Long creatorId, Pageable pageable);

    /**
     * Get active polls
     */
    PagedResponse<PollResponse> getActivePolls(Pageable pageable);

    /**
     * Get draft polls
     */
    PagedResponse<PollResponse> getDraftPolls(Long userId, Pageable pageable);

    /**
     * Get featured polls
     */
    List<PollResponse> getFeaturedPolls();

    /**
     * Get recent polls
     */
    List<PollResponse> getRecentPolls(Integer limit);

    /**
     * Get popular polls
     */
    List<PollResponse> getPopularPolls(Integer limit);

    /**
     * Search polls
     */
    PagedResponse<PollResponse> searchPolls(String searchTerm, Pageable pageable);

    /**
     * Filter polls
     */
    PagedResponse<PollResponse> filterPolls(PollFilterRequest filterRequest, Pageable pageable);

    /**
     * Get polls by region
     */
    PagedResponse<PollResponse> getPollsByRegion(String region, Pageable pageable);

    /**
     * Get polls by category
     */
    PagedResponse<PollResponse> getPollsByCategory(String category, Pageable pageable);

    /**
     * Activate poll
     */
    ApiResponse activatePoll(Long pollId, Long userId);

    /**
     * Pause poll
     */
    ApiResponse pausePoll(Long pollId, Long userId);

    /**
     * Close poll
     */
    ApiResponse closePoll(Long pollId, Long userId);

    /**
     * Cancel poll
     */
    ApiResponse cancelPoll(Long pollId, Long userId, String reason);

    /**
     * Archive poll
     */
    ApiResponse archivePoll(Long pollId, Long userId);

    /**
     * Mark poll as featured
     */
    ApiResponse markAsFeatured(Long pollId);

    /**
     * Remove from featured
     */
    ApiResponse removeFromFeatured(Long pollId);

    /**
     * Get poll results
     */
    PollResultResponse getPollResults(Long pollId);

    /**
     * Get poll results with filters
     */
    PollResultResponse getPollResultsWithFilters(Long pollId, String region, LocalDateTime fromDate, LocalDateTime toDate);

    /**
     * Get poll statistics
     */
    PollStatsResponse getPollStatistics();

    /**
     * Get user poll statistics
     */
    Object getUserPollStatistics(Long userId);

    /**
     * Get polls count by status
     */
    Object getPollsCountByStatus();

    /**
     * Get polls ending soon
     */
    List<PollResponse> getPollsEndingSoon(Integer days);

    /**
     * Auto-close expired polls
     */
    ApiResponse autoCloseExpiredPolls();

    /**
     * Send poll notifications
     */
    ApiResponse sendPollNotifications(Long pollId, String notificationType);

    /**
     * Update poll priority
     */
    ApiResponse updatePollPriority(Long pollId, Integer priorityScore);

    /**
     * Duplicate poll
     */
    PollResponse duplicatePoll(Long pollId, Long userId);

    /**
     * Get trending polls
     */
    List<PollResponse> getTrendingPolls();

    /**
     * Get polls for farmer
     */
    PagedResponse<PollResponse> getPollsForFarmer(Long farmerId, Pageable pageable);

    /**
     * Get polls not voted by farmer
     */
    PagedResponse<PollResponse> getPollsNotVotedByFarmer(Long farmerId, Pageable pageable);

    /**
     * Validate poll can be voted
     */
    boolean canVoteOnPoll(Long pollId, Long farmerId);

    /**
     * Get poll entity for internal use
     */
    Poll getPollEntity(Long pollId);

    /**
     * Bulk update poll status
     */
    ApiResponse bulkUpdatePollStatus(List<Long> pollIds, PollStatus status);

    /**
     * Get poll analytics
     */
    Object getPollAnalytics(Long pollId);

    /**
     * Get poll engagement metrics
     */
    Object getPollEngagementMetrics(Long pollId);

    /**
     * Schedule poll activation
     */
    ApiResponse schedulePollActivation(Long pollId, LocalDateTime scheduledTime);

    /**
     * Get scheduled polls
     */
    List<PollResponse> getScheduledPolls();

    /**
     * Extend poll duration
     */
    ApiResponse extendPollDuration(Long pollId, LocalDateTime newEndDate);
}
