package com.farmerpoll.service.interfaces;

import com.farmerpoll.dto.response.analytics.DashboardResponse;
import com.farmerpoll.dto.response.analytics.PollAnalyticsResponse;
import com.farmerpoll.dto.response.analytics.CropTrendsResponse;
import com.farmerpoll.dto.response.analytics.RegionalAnalyticsResponse;
import com.farmerpoll.dto.response.analytics.UserActivityResponse;
import com.farmerpoll.dto.response.common.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AnalyticsService {

    /**
     * Get dashboard analytics
     */
    DashboardResponse getDashboardAnalytics();

    /**
     * Get user-specific dashboard
     */
    DashboardResponse getUserDashboard(Long userId);

    /**
     * Get farmer-specific dashboard
     */
    DashboardResponse getFarmerDashboard(Long farmerId);

    /**
     * Get admin dashboard
     */
    DashboardResponse getAdminDashboard();

    /**
     * Get poll analytics
     */
    PollAnalyticsResponse getPollAnalytics(Long pollId);

    /**
     * Get poll performance metrics
     */
    Object getPollPerformanceMetrics(Long pollId);

    /**
     * Get poll engagement analytics
     */
    Object getPollEngagementAnalytics(Long pollId);

    /**
     * Get crop trends
     */
    CropTrendsResponse getCropTrends(LocalDate startDate, LocalDate endDate);

    /**
     * Get crop popularity trends
     */
    Object getCropPopularityTrends(Integer months);

    /**
     * Get seasonal crop analysis
     */
    Object getSeasonalCropAnalysis();

    /**
     * Get regional analytics
     */
    RegionalAnalyticsResponse getRegionalAnalytics(String region);

    /**
     * Get state-wise analytics
     */
    Map<String, Object> getStateWiseAnalytics();

    /**
     * Get district-wise analytics
     */
    Map<String, Object> getDistrictWiseAnalytics(String state);

    /**
     * Get user activity analytics
     */
    UserActivityResponse getUserActivityAnalytics(LocalDate startDate, LocalDate endDate);

    /**
     * Get voting patterns
     */
    Object getVotingPatterns(LocalDate startDate, LocalDate endDate);

    /**
     * Get farmer engagement metrics
     */
    Object getFarmerEngagementMetrics();

    /**
     * Get poll participation rates
     */
    Object getPollParticipationRates();

    /**
     * Get platform usage statistics
     */
    Object getPlatformUsageStatistics();

    /**
     * Get growth metrics
     */
    Object getGrowthMetrics(LocalDate startDate, LocalDate endDate);

    /**
     * Get user retention metrics
     */
    Object getUserRetentionMetrics();

    /**
     * Get poll effectiveness metrics
     */
    Object getPollEffectivenessMetrics();

    /**
     * Get real-time analytics
     */
    Object getRealTimeAnalytics();

    /**
     * Get time series data
     */
    Object getTimeSeriesData(String metric, LocalDate startDate, LocalDate endDate, String granularity);

    /**
     * Get comparative analysis
     */
    Object getComparativeAnalysis(LocalDate period1Start, LocalDate period1End, LocalDate period2Start, LocalDate period2End);

    /**
     * Get predictive analytics
     */
    Object getPredictiveAnalytics(String metric, Integer futureDays);

    /**
     * Generate analytics report
     */
    Object generateAnalyticsReport(String reportType, LocalDate startDate, LocalDate endDate);

    /**
     * Export analytics data
     */
    Object exportAnalyticsData(String dataType, LocalDate startDate, LocalDate endDate, String format);

    /**
     * Schedule analytics calculation
     */
    void scheduleAnalyticsCalculation(Long pollId);

    /**
     * Calculate poll analytics
     */
    void calculatePollAnalytics(Long pollId);

    /**
     * Calculate regional analytics
     */
    void calculateRegionalAnalytics(String region, LocalDate date);

    /**
     * Update analytics cache
     */
    void updateAnalyticsCache(String cacheKey);

    /**
     * Get cached analytics
     */
    Object getCachedAnalytics(String cacheKey);

    /**
     * Get analytics insights
     */
    List<String> getAnalyticsInsights(String analyticsType);

    /**
     * Get analytics recommendations
     */
    List<String> getAnalyticsRecommendations(Long userId);

    /**
     * Track user event
     */
    void trackUserEvent(Long userId, String eventType, Map<String, Object> eventData);

    /**
     * Get event analytics
     */
    Object getEventAnalytics(String eventType, LocalDate startDate, LocalDate endDate);

    /**
     * Get conversion metrics
     */
    Object getConversionMetrics();

    /**
     * Get A/B test results
     */
    Object getABTestResults(String testName);
}
