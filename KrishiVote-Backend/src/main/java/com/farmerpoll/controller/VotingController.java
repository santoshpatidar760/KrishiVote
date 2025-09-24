package com.farmerpoll.controller;

import com.farmerpoll.dto.request.poll.VoteRequest;
import com.farmerpoll.dto.response.poll.VoteResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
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
import org.springframework.validation.annotation.Validated;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/voting")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class VotingController {

    @Autowired
    private VotingService votingService;

    /**
     * Cast vote on poll
     */
    @PostMapping("/vote")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> castVote(
            @Valid @RequestBody VoteRequest request,
            @CurrentUser CustomUserPrincipal currentUser,
            HttpServletRequest httpRequest) {

        // Set metadata
        request.setLocation(getClientIpAddress(httpRequest));
        request.setDeviceType(extractDeviceInfo(httpRequest));

        VoteResponse response = votingService.castVote(currentUser.getId(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Vote cast successfully", response));
    }

    /**
     * Change vote
     */
    @PutMapping("/vote/{pollId}")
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
     * Remove vote
     */
    @DeleteMapping("/vote/{pollId}")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> removeVote(
            @PathVariable Long pollId,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = votingService.removeVote(currentUser.getId(), pollId);

        return ResponseEntity.ok(response);
    }

    /**
     * Get my vote for poll
     */
    @GetMapping("/my-vote/{pollId}")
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
     * Check if voted
     */
    @GetMapping("/has-voted/{pollId}")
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
     * Get my voting history
     */
    @GetMapping("/my-votes")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getMyVotes(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @CurrentUser CustomUserPrincipal currentUser) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        PagedResponse<VoteResponse> response = votingService.getFarmerVotes(currentUser.getId(), pageable);

        return ResponseEntity.ok(ApiResponse.success("Voting history retrieved successfully", response));
    }

    /**
     * Get vote statistics for poll (Admin only)
     */
    @GetMapping("/statistics/{pollId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getVoteStatistics(@PathVariable Long pollId) {

        Object statistics = votingService.getVoteStatisticsForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Vote statistics retrieved successfully", statistics));
    }

    /**
     * Get vote distribution
     */
    @GetMapping("/distribution/{pollId}")
    public ResponseEntity<ApiResponse> getVoteDistribution(@PathVariable Long pollId) {

        Object distribution = votingService.getVoteDistributionForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Vote distribution retrieved successfully", distribution));
    }

    /**
     * Get weighted distribution
     */
    @GetMapping("/weighted-distribution/{pollId}")
    public ResponseEntity<ApiResponse> getWeightedDistribution(@PathVariable Long pollId) {

        Object distribution = votingService.getWeightedVoteDistribution(pollId);

        return ResponseEntity.ok(ApiResponse.success("Weighted distribution retrieved successfully", distribution));
    }

    /**
     * Get voting timeline
     */
    @GetMapping("/timeline/{pollId}")
    public ResponseEntity<ApiResponse> getVotingTimeline(@PathVariable Long pollId) {

        Object timeline = votingService.getVoteTimelineForPoll(pollId);

        return ResponseEntity.ok(ApiResponse.success("Voting timeline retrieved successfully", timeline));
    }

    /**
     * Get votes for poll (Admin only)
     */
    @GetMapping("/poll/{pollId}/votes")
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
     * Get voting trends
     */
    @GetMapping("/trends")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getVotingTrends() {

        Object trends = votingService.getVotingTrends();

        return ResponseEntity.ok(ApiResponse.success("Voting trends retrieved successfully", trends));
    }

    /**
     * Get my voting statistics
     */
    @GetMapping("/my-statistics")
    @PreAuthorize("hasRole('FARMER')")
    public ResponseEntity<ApiResponse> getMyVotingStatistics(@CurrentUser CustomUserPrincipal currentUser) {

        Object statistics = votingService.getFarmerVotingStatistics(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success("Personal voting statistics retrieved successfully", statistics));
    }

    /**
     * Validate vote (Admin only)
     */
    @PostMapping("/validate/{voteId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> validateVote(@PathVariable Long voteId) {

        ApiResponse response = votingService.validateVote(voteId);

        return ResponseEntity.ok(response);
    }

    /**
     * Flag suspicious vote (Admin only)
     */
    @PostMapping("/flag/{voteId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> flagVote(
            @PathVariable Long voteId,
            @RequestParam String reason) {

        ApiResponse response = votingService.flagSuspiciousVote(voteId, reason);

        return ResponseEntity.ok(response);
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
