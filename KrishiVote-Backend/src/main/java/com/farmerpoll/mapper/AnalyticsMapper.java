package com.farmerpoll.mapper;

import com.farmerpoll.dto.response.analytics.DashboardResponse;
import com.farmerpoll.dto.response.analytics.PollAnalyticsResponse;
import com.farmerpoll.dto.response.analytics.UserActivityResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
public class AnalyticsMapper {

    /**
     * Create dashboard response from various statistics
     */
    public DashboardResponse createDashboardResponse(
            long totalUsers, long totalFarmers, long totalPolls, long totalVotes,
            long activePolls, long verifiedFarmers, long pendingFarmers,
            Map<String, Object> additionalMetrics) {

        DashboardResponse response = new DashboardResponse();
        response.setTotalUsers(totalUsers);
        response.setTotalFarmers(totalFarmers);
        response.setTotalPolls(totalPolls);
        response.setTotalVotes(totalVotes);
        response.setActivePolls(activePolls);
        response.setVerifiedFarmers(verifiedFarmers);
        response.setPendingFarmers(pendingFarmers);
        response.setGeneratedAt(LocalDateTime.now());

        if (additionalMetrics != null) {
            response.setAdditionalMetrics(additionalMetrics);
        }

        return response;
    }

    /**
     * Create poll analytics response
     */
    public PollAnalyticsResponse createPollAnalyticsResponse(Long pollId, String pollTitle,
                                                             long totalVotes, Map<String, Long> voteDistribution,
                                                             Map<String, Object> additionalData) {

        PollAnalyticsResponse response = new PollAnalyticsResponse();
        response.setPollId(pollId);
        response.setPollTitle(pollTitle);
        response.setTotalVotes(totalVotes);
        response.setVoteDistribution(voteDistribution);
        response.setGeneratedAt(LocalDateTime.now());

        if (additionalData != null) {
            response.setAdditionalData(additionalData);
        }

        return response;
    }

    /**
     * Create user activity response
     */
    public UserActivityResponse createUserActivityResponse(Long userId, String activityType,
                                                           String description, LocalDateTime timestamp, Map<String, Object> metadata) {

        UserActivityResponse response = new UserActivityResponse();
        response.setUserId(userId);
        response.setActivityType(activityType);
        response.setDescription(description);
        response.setTimestamp(timestamp);
        response.setMetadata(metadata);

        return response;
    }

    /**
     * Create regional analytics response
     */
    public Map<String, Object> createRegionalAnalyticsResponse(String region,
                                                               long totalFarmers, long totalPolls, long totalVotes,
                                                               List<Map<String, Object>> topCrops) {

        Map<String, Object> response = new HashMap<>();
        response.put("region", region);
        response.put("totalFarmers", totalFarmers);
        response.put("totalPolls", totalPolls);
        response.put("totalVotes", totalVotes);
        response.put("topCrops", topCrops);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Create crop trends response
     */
    public Map<String, Object> createCropTrendsResponse(String cropName,
                                                        Map<String, Long> monthlyVotes, Map<String, Double> popularityTrend,
                                                        List<String> regions) {

        Map<String, Object> response = new HashMap<>();
        response.put("cropName", cropName);
        response.put("monthlyVotes", monthlyVotes);
        response.put("popularityTrend", popularityTrend);
        response.put("regions", regions);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Create voting statistics response
     */
    public Map<String, Object> createVotingStatisticsResponse(Long pollId,
                                                              Map<String, Long> votesByOption, Map<String, Long> votesByRegion,
                                                              Map<String, Double> confidenceLevels, Map<String, Long> voteTimeline) {

        Map<String, Object> response = new HashMap<>();
        response.put("pollId", pollId);
        response.put("votesByOption", votesByOption);
        response.put("votesByRegion", votesByRegion);
        response.put("confidenceLevels", confidenceLevels);
        response.put("voteTimeline", voteTimeline);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Create engagement metrics response
     */
    public Map<String, Object> createEngagementMetricsResponse(
            double averageVotesPerPoll, double farmerParticipationRate,
            Map<String, Long> dailyActiveUsers, Map<String, Long> pollViews) {

        Map<String, Object> response = new HashMap<>();
        response.put("averageVotesPerPoll", averageVotesPerPoll);
        response.put("farmerParticipationRate", farmerParticipationRate);
        response.put("dailyActiveUsers", dailyActiveUsers);
        response.put("pollViews", pollViews);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Create performance metrics response
     */
    public Map<String, Object> createPerformanceMetricsResponse(
            long totalApiCalls, double averageResponseTime,
            Map<String, Long> errorRates, Map<String, Object> systemHealth) {

        Map<String, Object> response = new HashMap<>();
        response.put("totalApiCalls", totalApiCalls);
        response.put("averageResponseTime", averageResponseTime);
        response.put("errorRates", errorRates);
        response.put("systemHealth", systemHealth);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Create growth metrics response
     */
    public Map<String, Object> createGrowthMetricsResponse(
            Map<String, Long> userGrowth, Map<String, Long> pollGrowth,
            Map<String, Long> voteGrowth, double growthRate) {

        Map<String, Object> response = new HashMap<>();
        response.put("userGrowth", userGrowth);
        response.put("pollGrowth", pollGrowth);
        response.put("voteGrowth", voteGrowth);
        response.put("growthRate", growthRate);
        response.put("generatedAt", LocalDateTime.now());

        return response;
    }

    /**
     * Convert raw database results to analytics map
     */
    public Map<String, Object> convertToAnalyticsMap(List<Object[]> results,
                                                     String[] columnNames) {

        Map<String, Object> analyticsMap = new HashMap<>();

        for (Object[] result : results) {
            for (int i = 0; i < columnNames.length && i < result.length; i++) {
                analyticsMap.put(columnNames[i], result[i]);
            }
        }

        analyticsMap.put("generatedAt", LocalDateTime.now());

        return analyticsMap;
    }
}
