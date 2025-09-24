package com.farmerpoll.controller;

import com.farmerpoll.dto.response.analytics.DashboardResponse;
import com.farmerpoll.dto.response.analytics.AnalyticsResponse;
import com.farmerpoll.dto.response.analytics.ReportResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.service.interfaces.AnalyticsService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@Validated
@CrossOrigin(origins = "*", maxAge = 3600)
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * Get dashboard analytics
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getDashboardAnalytics() {

        DashboardResponse dashboard = analyticsService.getDashboardAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Dashboard analytics retrieved successfully", dashboard));
    }

    /**
     * Get comprehensive analytics
     */
    @GetMapping("/overview")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getAnalyticsOverview() {

        AnalyticsResponse analytics = analyticsService.getComprehensiveAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Analytics overview retrieved successfully", analytics));
    }

    /**
     * Get user analytics
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getUserAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        Object userAnalytics = analyticsService.getUserAnalytics(fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success("User analytics retrieved successfully", userAnalytics));
    }

    /**
     * Get poll analytics
     */
    @GetMapping("/polls")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getPollAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        Object pollAnalytics = analyticsService.getPollAnalytics(fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success("Poll analytics retrieved successfully", pollAnalytics));
    }

    /**
     * Get voting analytics
     */
    @GetMapping("/voting")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getVotingAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        Object votingAnalytics = analyticsService.getVotingAnalytics(fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success("Voting analytics retrieved successfully", votingAnalytics));
    }

    /**
     * Get farmer analytics
     */
    @GetMapping("/farmers")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getFarmerAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        Object farmerAnalytics = analyticsService.getFarmerAnalytics(fromDate, toDate);

        return ResponseEntity.ok(ApiResponse.success("Farmer analytics retrieved successfully", farmerAnalytics));
    }

    /**
     * Get engagement metrics
     */
    @GetMapping("/engagement")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getEngagementMetrics() {

        Object engagement = analyticsService.getEngagementMetrics();

        return ResponseEntity.ok(ApiResponse.success("Engagement metrics retrieved successfully", engagement));
    }

    /**
     * Get voting patterns
     */
    @GetMapping("/voting-patterns")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getVotingPatterns(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {

        Object patterns = analyticsService.getVotingPatterns();

        return ResponseEntity.ok(ApiResponse.success("Voting patterns retrieved successfully", patterns));
    }

    /**
     * Get regional analytics
     */
    @GetMapping("/regional")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getRegionalAnalytics(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district) {

        Object regionalAnalytics = analyticsService.getRegionalAnalytics(state, district);

        return ResponseEntity.ok(ApiResponse.success("Regional analytics retrieved successfully", regionalAnalytics));
    }

    /**
     * Get crop analytics
     */
    @GetMapping("/crops")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getCropAnalytics() {

        Object cropAnalytics = analyticsService.getCropAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Crop analytics retrieved successfully", cropAnalytics));
    }

    /**
     * Get performance metrics
     */
    @GetMapping("/performance")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getPerformanceMetrics() {

        Object performance = analyticsService.getPerformanceMetrics();

        return ResponseEntity.ok(ApiResponse.success("Performance metrics retrieved successfully", performance));
    }

    /**
     * Get system metrics
     */
    @GetMapping("/system")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getSystemMetrics() {

        Object systemMetrics = analyticsService.getSystemMetrics();

        return ResponseEntity.ok(ApiResponse.success("System metrics retrieved successfully", systemMetrics));
    }

    /**
     * Get activity trends
     */
    @GetMapping("/trends")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getActivityTrends(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days,
            @RequestParam(defaultValue = "daily") String granularity) {

        Object trends = analyticsService.getActivityTrends(days, granularity);

        return ResponseEntity.ok(ApiResponse.success("Activity trends retrieved successfully", trends));
    }

    /**
     * Get growth metrics
     */
    @GetMapping("/growth")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getGrowthMetrics() {

        Object growth = analyticsService.getGrowthMetrics();

        return ResponseEntity.ok(ApiResponse.success("Growth metrics retrieved successfully", growth));
    }

    /**
     * Get conversion metrics
     */
    @GetMapping("/conversion")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getConversionMetrics() {

        Object conversion = analyticsService.getConversionMetrics();

        return ResponseEntity.ok(ApiResponse.success("Conversion metrics retrieved successfully", conversion));
    }

    /**
     * Get retention analysis
     */
    @GetMapping("/retention")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getRetentionAnalysis() {

        Object retention = analyticsService.getRetentionAnalysis();

        return ResponseEntity.ok(ApiResponse.success("Retention analysis retrieved successfully", retention));
    }

    /**
     * Get demographic analytics
     */
    @GetMapping("/demographics")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getDemographicAnalytics() {

        Object demographics = analyticsService.getDemographicAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Demographic analytics retrieved successfully", demographics));
    }

    /**
     * Get seasonal analytics
     */
    @GetMapping("/seasonal")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getSeasonalAnalytics(
            @RequestParam(required = false) String season,
            @RequestParam(required = false) Integer year) {

        Object seasonal = analyticsService.getSeasonalAnalytics(season, year);

        return ResponseEntity.ok(ApiResponse.success("Seasonal analytics retrieved successfully", seasonal));
    }

    /**
     * Get top performing polls
     */
    @GetMapping("/top-polls")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getTopPerformingPolls(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit,
            @RequestParam(defaultValue = "votes") String metric) {

        List<Object> topPolls = analyticsService.getTopPerformingPolls(limit, metric);

        return ResponseEntity.ok(ApiResponse.success("Top performing polls retrieved successfully", topPolls));
    }

    /**
     * Get top active users
     */
    @GetMapping("/top-users")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getTopActiveUsers(
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int limit) {

        List<Object> topUsers = analyticsService.getTopActiveUsers(limit);

        return ResponseEntity.ok(ApiResponse.success("Top active users retrieved successfully", topUsers));
    }

    /**
     * Get activity heatmap
     */
    @GetMapping("/heatmap")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getActivityHeatmap(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {

        Object heatmap = analyticsService.getActivityHeatmap(days);

        return ResponseEntity.ok(ApiResponse.success("Activity heatmap retrieved successfully", heatmap));
    }

    /**
     * Get real-time statistics
     */
    @GetMapping("/real-time")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getRealTimeStatistics() {

        Object realTime = analyticsService.getRealTimeStatistics();

        return ResponseEntity.ok(ApiResponse.success("Real-time statistics retrieved successfully", realTime));
    }

    // Report endpoints

    /**
     * Generate analytics report
     */
    @PostMapping("/reports/generate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> generateReport(
            @RequestParam @NotBlank String reportType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "pdf") String format) {

        ApiResponse response = analyticsService.generateAnalyticsReport(reportType, fromDate, toDate);

        return ResponseEntity.ok(response);
    }

    /**
     * Get available report types
     */
    @GetMapping("/reports/types")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getReportTypes() {

        List<String> reportTypes = analyticsService.getAvailableReportTypes();

        return ResponseEntity.ok(ApiResponse.success("Report types retrieved successfully", reportTypes));
    }

    /**
     * Get scheduled reports
     */
    @GetMapping("/reports/scheduled")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getScheduledReports() {

        List<Object> scheduledReports = analyticsService.getScheduledReports();

        return ResponseEntity.ok(ApiResponse.success("Scheduled reports retrieved successfully", scheduledReports));
    }

    /**
     * Schedule report generation
     */
    @PostMapping("/reports/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> scheduleReport(
            @RequestParam @NotBlank String reportType,
            @RequestParam @NotBlank String frequency,
            @RequestParam List<String> recipients,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = analyticsService.scheduleReport(reportType, frequency, recipients, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel scheduled report
     */
    @DeleteMapping("/reports/scheduled/{reportId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> cancelScheduledReport(@PathVariable Long reportId) {

        ApiResponse response = analyticsService.cancelScheduledReport(reportId);

        return ResponseEntity.ok(response);
    }

    // Export endpoints

    /**
     * Export analytics data
     */
    @GetMapping("/export/{dataType}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> exportAnalyticsData(
            @PathVariable @NotBlank String dataType,
            @RequestParam(defaultValue = "json") String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {

        Object data = analyticsService.exportAnalyticsData(dataType, format);

        return ResponseEntity.ok(ApiResponse.success("Analytics data exported successfully", data));
    }

    /**
     * Export dashboard data
     */
    @GetMapping("/export/dashboard")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> exportDashboardData(
            @RequestParam(defaultValue = "pdf") String format) {

        Object data = analyticsService.exportDashboardData(format);

        return ResponseEntity.ok(ApiResponse.success("Dashboard data exported successfully", data));
    }

    // Custom analytics endpoints

    /**
     * Get custom analytics
     */
    @PostMapping("/custom")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getCustomAnalytics(
            @RequestBody Map<String, Object> customQuery) {

        Object result = analyticsService.executeCustomAnalytics(customQuery);

        return ResponseEntity.ok(ApiResponse.success("Custom analytics executed successfully", result));
    }

    /**
     * Save custom analytics query
     */
    @PostMapping("/custom/save")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> saveCustomAnalytics(
            @RequestParam @NotBlank String name,
            @RequestBody Map<String, Object> query,
            @CurrentUser CustomUserPrincipal currentUser) {

        ApiResponse response = analyticsService.saveCustomAnalytics(name, query, currentUser.getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Get saved custom analytics
     */
    @GetMapping("/custom/saved")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getSavedCustomAnalytics() {

        List<Object> saved = analyticsService.getSavedCustomAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Saved custom analytics retrieved successfully", saved));
    }

    /**
     * Get analytics comparison
     */
    @GetMapping("/compare")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    public ResponseEntity<ApiResponse> getAnalyticsComparison(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime period1Start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime period1End,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime period2Start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime period2End,
            @RequestParam(defaultValue = "all") String metrics) {

        Object comparison = analyticsService.compareAnalyticsPeriods(
                period1Start, period1End, period2Start, period2End, metrics);

        return ResponseEntity.ok(ApiResponse.success("Analytics comparison retrieved successfully", comparison));
    }

    /**
     * Get predictive analytics
     */
    @GetMapping("/predictions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getPredictiveAnalytics(
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int forecastDays) {

        Object predictions = analyticsService.getPredictiveAnalytics(forecastDays);

        return ResponseEntity.ok(ApiResponse.success("Predictive analytics retrieved successfully", predictions));
    }

    /**
     * Get anomaly detection
     */
    @GetMapping("/anomalies")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAnomalyDetection(
            @RequestParam(defaultValue = "7") @Min(1) @Max(30) int days) {

        Object anomalies = analyticsService.detectAnomalies(days);

        return ResponseEntity.ok(ApiResponse.success("Anomaly detection completed successfully", anomalies));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse> healthCheck() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "AnalyticsService");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Service is healthy", health));
    }
}
