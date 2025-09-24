package com.farmerpoll.controller;

import com.farmerpoll.dto.request.poll.CreatePollRequest;
import com.farmerpoll.dto.request.poll.UpdatePollRequest;
import com.farmerpoll.dto.request.poll.VoteRequest;
import com.farmerpoll.dto.request.poll.PollFilterRequest;
import com.farmerpoll.dto.response.poll.PollResponse;
import com.farmerpoll.dto.response.poll.PollListResponse;
import com.farmerpoll.dto.response.poll.VoteResponse;
import com.farmerpoll.dto.response.poll.PollResultResponse;
import com.farmerpoll.dto.response.poll.PollStatsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.service.interfaces.PollService;
import com.farmerpoll.service.interfaces.VotingService;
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

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/polls")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class PollController {

    @Autowired
    private PollService pollService;

    @Autowired
    private VotingService votingService;

    /**
     * Create a new poll
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> createPoll(
            @Valid @RequestBody CreatePollRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        PollResponse response = pollService.createPoll(currentUser.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Poll created successfully", response));
    }

    /**
     * Get poll by ID
     */
    @GetMapping("/{pollId}")
    public ResponseEntity<ApiResponse> getPollById(@PathVariable Long pollId) {

        PollResponse response = pollService.getPollById(pollId);

        return ResponseEntity.ok(ApiResponse.success("Poll retrieved successfully", response));
    }

    /**
     * Get poll with results
     */
    @GetMapping("/{pollId}/results")
    public ResponseEntity<ApiResponse> getPollWithResults(@PathVariable Long pollId) {

        PollResponse response = pollService.getPollWithResults(pollId);

        return ResponseEntity.ok(ApiResponse.success("Poll results retrieved successfully", response));
    }

    /**
     * Update poll
     */
    @PutMapping("/{pollId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR') or @pollService.isPollCreator(#pollId, authentication.name)")
    public ResponseEntity<ApiResponse> updatePoll(
            @PathVariable Long pollId,
            @Valid @RequestBody UpdatePollRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        PollResponse response = pollService.updatePoll(pollId, currentUser.getId(), request);

        return ResponseEntity.ok(ApiResponse.success("Poll updated successfully", response));
    }

    /**
     * Upload poll image
     */
    @PostMapping("/{pollId}/image")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR') or @pollService.isPollCreator(#pollId, authentication.name)")
    public ResponseEntity<ApiResponse> uploadPollImage(
            @PathVariable Long pollId,
            @RequestParam("image") MultipartFile imageFile) {

        PollResponse response = pollService.uploadPollImage(pollId, imageFile);

        return ResponseEntity.ok(ApiResponse.success("Poll image uploaded successfully", response));
    }

    /**
     * Get all active polls
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getActivePolls(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<PollListResponse> response = pollService.getActivePolls(pageable);

        return ResponseEntity.ok(ApiResponse.success("Active polls retrieved successfully", response));
    }

    /**
     * Get all polls (Admin only)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getAllPolls(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<PollListResponse> response = pollService.getAllPolls(pageable);

        return ResponseEntity.ok(ApiResponse.success("All polls retrieved successfully", response));
    }

    /**
     * Get polls by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPollsByStatus(
            @PathVariable PollStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<PollListResponse> response = pollService.getPollsByStatus(status, pageable);

        return ResponseEntity.ok(ApiResponse.success("Polls by status retrieved successfully", response));
    }

    /**
     * Get polls by category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse> getPollsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<PollListResponse> response = pollService.getPollsByCategory(category, pageable);

        return ResponseEntity.ok(ApiResponse.success("Polls by category retrieved successfully", response));
    }

    /**
     * Get polls by region
     */
    @GetMapping("/region/{region}")
    public ResponseEntity<ApiResponse> getPollsByRegion(
            @PathVariable String region,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        PagedResponse<PollListResponse> response = pollService.getPollsByRegion(region, pageable);

        return ResponseEntity.ok(ApiResponse.success("Polls by region retrieved successfully", response));
    }

    /**
     * Search polls
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchPolls(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("relevanceScore").descending());

        PagedResponse<PollListResponse> response = pollService.searchPolls(query, pageable);

        return ResponseEntity.ok(ApiResponse.success("Search results retrieved successfully", response));
    }

    /**
     * Filter polls with advanced criteria
     */
    @PostMapping("/filter")
    public ResponseEntity<ApiResponse> filterPolls(
            @Valid @RequestBody PollFilterRequest filterRequest,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PagedResponse<PollListResponse> response = pollService.filterPolls(filterRequest, pageable);

        return ResponseEntity.ok(ApiResponse.success("Filtered polls retrieved successfully", response));
    }

    /**
     * Get featured polls
     */
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse> getFeaturedPolls() {

        List<PollResponse> response = pollService.getFeaturedPolls();

        return ResponseEntity.ok(ApiResponse.success("Featured polls retrieved successfully", response));
    }

    /**
     * Get trending polls
     */
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse> getTrendingPolls(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<PollResponse> response = pollService.getTrendingPolls(limit);

        return ResponseEntity.ok(ApiResponse.success("Trending polls retrieved successfully", response));
    }

    /**
     * Get recent polls
     */
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse> getRecentPolls(
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<PollResponse> response = pollService.getRecentPolls(limit);

        return ResponseEntity.ok(ApiResponse.success("Recent polls retrieved successfully", response));
    }

    /**
     * Cast vote on poll
     */
    @PostMapping("/{pollId}/vote")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> castVote(
            @PathVariable Long pollId,
            @Valid @RequestBody VoteRequest request,
            @CurrentUser CustomUserPrincipal currentUser,
            HttpServletRequest httpRequest) {

        // Set poll ID and metadata
        request.setPollId(pollId);
        request.setLocation(getClientIpAddress(httpRequest));
        request.setDeviceType(extractDeviceInfo(httpRequest));

        VoteResponse response = votingService.castVote(currentUser.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vote cast successfully", response));
    }

    /**
     * Change vote on poll
     */
    @PutMapping("/{pollId}/vote")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> changeVote(
            @PathVariable Long pollId,
            @Valid @RequestBody VoteRequest request,
            @CurrentUser CustomUserPrincipal currentUser) {

        request.setPollId(pollId);

        VoteResponse response = votingService.changeVote(currentUser.getId(), pollId, request);

        return ResponseEntity.ok(ApiResponse.success("Vote changed successfully", response));
    }

    /**
     * Remove vote from poll
     */
    @DeleteMapping("/{pollId}/vote")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> removeVote(
            @PathVariable Long pollId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = votingService.removeVote(currentUser.getId(), pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get current user's vote for poll
     */
    @GetMapping("/{pollId}/my-vote")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getMyVote(
            @PathVariable Long pollId,
            @CurrentUser CustomUserPrincipal currentUser) {

        try {
            VoteResponse response = votingService.getFarmerVoteForPoll(currentUser.getId(), pollId);
            return ResponseEntity.ok(ApiResponse.success("Vote retrieved successfully", response));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.success("No vote found", null));
        }
    }

    /**
     * Check if user has voted on poll
     */
    @GetMapping("/{pollId}/has-voted")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> hasVoted(
            @PathVariable Long pollId,
            @CurrentUser CustomUserPrincipal currentUser) {

        boolean hasVoted = votingService.hasFarmerVotedOnPoll(currentUser.getId(), pollId);

        Map<String, Object> data = new HashMap<>();
        data.put("hasVoted", hasVoted);
        data.put("pollId", pollId);

        return ResponseEntity.ok(ApiResponse.success("Vote status checked", data));
    }

    /**
     * Get votes for poll (Admin only)
     */
    @GetMapping("/{pollId}/votes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPollVotes(
            @PathVariable Long pollId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());

        PagedResponse<VoteResponse> response = votingService.getVotesForPoll(pollId, pageable);

        return ResponseEntity.ok(ApiResponse.success("Poll votes retrieved successfully", response));
    }

    /**
     * Get live poll results
     */
    @GetMapping("/{pollId}/live-results")
    public ResponseEntity<ApiResponse> getLivePollResults(@PathVariable Long pollId) {

        Object response = pollService.getLivePollResults(pollId);

        return ResponseEntity.ok(ApiResponse.success("Live results retrieved successfully", response));
    }

    /**
     * Get poll statistics
     */
    @GetMapping("/{pollId}/statistics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPollStatistics(@PathVariable Long pollId) {

        Object response = votingService.getVoteStatisticsForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Poll statistics retrieved successfully", response));
    }

    /**
     * Get vote distribution for poll
     */
    @GetMapping("/{pollId}/distribution")
    public ResponseEntity<ApiResponse> getVoteDistribution(@PathVariable Long pollId) {

        Object response = votingService.getVoteDistributionForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Vote distribution retrieved successfully", response));
    }

    /**
     * Get weighted vote distribution
     */
    @GetMapping("/{pollId}/weighted-distribution")
    public ResponseEntity<ApiResponse> getWeightedVoteDistribution(@PathVariable Long pollId) {

        Object response = votingService.getWeightedVoteDistribution(pollId);

        return ResponseEntity.ok(ApiResponse.success("Weighted distribution retrieved successfully", response));
    }

    /**
     * Get voting timeline
     */
    @GetMapping("/{pollId}/timeline")
    public ResponseEntity<ApiResponse> getVotingTimeline(@PathVariable Long pollId) {

        Object response = votingService.getVoteTimelineForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Voting timeline retrieved successfully", response));
    }

    /**
     * Start poll (Admin only)
     */
    @PostMapping("/{pollId}/start")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> startPoll(@PathVariable Long pollId) {

        ApiResponse response = pollService.startPoll(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * End poll (Admin only)
     */
    @PostMapping("/{pollId}/end")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> endPoll(@PathVariable Long pollId) {

        ApiResponse response = pollService.endPoll(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Publish poll (Admin only)
     */
    @PostMapping("/{pollId}/publish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> publishPoll(@PathVariable Long pollId) {

        ApiResponse response = pollService.publishPoll(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Archive poll (Admin only)
     */
    @PostMapping("/{pollId}/archive")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> archivePoll(@PathVariable Long pollId) {

        ApiResponse response = pollService.archivePoll(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Mark poll as featured (Admin only)
     */
    @PostMapping("/{pollId}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> markAsFeatured(@PathVariable Long pollId) {

        ApiResponse response = pollService.markAsFeatured(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Remove poll from featured (Admin only)
     */
    @DeleteMapping("/{pollId}/featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> removeFromFeatured(@PathVariable Long pollId) {

        ApiResponse response = pollService.removeFromFeatured(pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get poll analytics (Admin only)
     */
    @GetMapping("/{pollId}/analytics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPollAnalytics(@PathVariable Long pollId) {

        Object response = pollService.getPollAnalytics(pollId);

        return ResponseEntity.ok(ApiResponse.success("Poll analytics retrieved successfully", response));
    }

    /**
     * Get overall poll statistics (Admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getPollStatistics() {

        PollStatsResponse response = pollService.getPollStatistics();

        return ResponseEntity.ok(ApiResponse.success("Poll statistics retrieved successfully", response));
    }

    /**
     * Export poll data (Admin only)
     */
    @GetMapping("/{pollId}/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> exportPollData(
            @PathVariable Long pollId,
            @RequestParam(defaultValue = "json") String format) {

        Object response = pollService.exportPollData(pollId, format);

        return ResponseEntity.ok(ApiResponse.success("Poll data exported successfully", response));
    }

    /**
     * Bulk operations on polls (Admin only)
     */
    @PostMapping("/bulk/{action}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> bulkPollAction(
            @PathVariable String action,
            @RequestParam List<Long> pollIds) {

        ApiResponse response = pollService.bulkPollAction(pollIds, action);

        return ResponseEntity.ok(response);
    }

    /**
     * Get poll recommendations for farmer
     */
    @GetMapping("/recommendations")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getPollRecommendations(
            @CurrentUser CustomUserPrincipal currentUser,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        List<PollResponse> response = pollService.getPollRecommendations(currentUser.getId(), limit);

        return ResponseEntity.ok(ApiResponse.success("Poll recommendations retrieved successfully", response));
    }

    // Helper methods
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
                "X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP",
                "WL-Proxy-Client-IP", "HTTP_CLIENT_IP", "HTTP_X_FORWARDED_FOR"
        };

        for (String headerName : headerNames) {
            String ip = request.getHeader(headerName);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }

        return request.getRemoteAddr();
    }

    private String extractDeviceInfo(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "Unknown";

        if (userAgent.contains("Mobile")) return "Mobile";
        if (userAgent.contains("Tablet")) return "Tablet";
        if (userAgent.contains("iPad")) return "iPad";
        if (userAgent.contains("iPhone")) return "iPhone";
        if (userAgent.contains("Android")) return "Android";

        return "Desktop";
    }
}
