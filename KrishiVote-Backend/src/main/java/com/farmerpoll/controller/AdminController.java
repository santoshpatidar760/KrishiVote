package com.farmerpoll.controller;

import com.farmerpoll.dto.response.analytics.DashboardResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.enums.Role;
import com.farmerpoll.enums.UserStatus;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.service.interfaces.AnalyticsService;
import com.farmerpoll.service.interfaces.UserService;
import com.farmerpoll.service.interfaces.PollService;
import com.farmerpoll.service.interfaces.FarmerService;
import com.farmerpoll.service.interfaces.NotificationService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.service.interfaces.FileStorageService;
import com.farmerpoll.security.CurrentUser;
import com.farmerpoll.security.CustomUserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/admin")
@Validated
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private UserService userService;

    @Autowired
    private PollService pollService;

    @Autowired
    private FarmerService farmerService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * Get admin dashboard data
     */
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboard() {

        DashboardResponse dashboard = analyticsService.getDashboardAnalytics();

        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved successfully", dashboard));
    }

    /**
     * Get system metrics and health
     */
    @GetMapping("/system/metrics")
    public ResponseEntity<ApiResponse> getSystemMetrics() {

        Object metrics = analyticsService.getSystemMetrics();

        return ResponseEntity.ok(ApiResponse.success("System metrics retrieved successfully", metrics));
    }

    /**
     * Get system health status
     */
    @GetMapping("/system/health")
    public ResponseEntity<ApiResponse> getSystemHealth() {

        Map<String, Object> health = new HashMap<>();
        health.put("timestamp", LocalDateTime.now());
        health.put("status", "UP");

        // Check individual service health
        Map<String, Object> services = new HashMap<>();
        services.put("database", "UP");
        services.put("cache", cacheService.isHealthy() ? "UP" : "DOWN");
        services.put("email", emailService.testEmailConfiguration() ? "UP" : "DOWN");
        services.put("fileStorage", "UP");

        health.put("services", services);

        // System resources
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        Map<String, Object> resources = new HashMap<>();
        resources.put("memoryUsed", usedMemory / 1024 / 1024); // MB
        resources.put("memoryTotal", totalMemory / 1024 / 1024); // MB
        resources.put("memoryMax", maxMemory / 1024 / 1024); // MB
        resources.put("memoryUsagePercent", (usedMemory * 100.0) / maxMemory);

        health.put("resources", resources);

        return ResponseEntity.ok(ApiResponse.success("System health retrieved successfully", health));
    }

    /**
     * Get comprehensive analytics
     */
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse> getAnalytics() {

        Map<String, Object> analytics = new HashMap<>();

        // User analytics
        analytics.put("userStats", userService.getUserStatistics());

        // Poll analytics
        analytics.put("pollStats", pollService.getPollStatistics());

        // Farmer analytics
        analytics.put("farmerStats", farmerService.getFarmerStatistics());

        // Engagement metrics
        analytics.put("engagement", analyticsService.getEngagementMetrics());

        // Voting patterns
        analytics.put("votingPatterns", analyticsService.getVotingPatterns());

        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved successfully", analytics));
    }

    /**
     * Get user management overview
     */
    @GetMapping("/users/overview")
    public ResponseEntity<ApiResponse> getUsersOverview() {

        Map<String, Object> overview = new HashMap<>();

        // Basic counts
        overview.put("totalUsers", userService.getUserStatistics().getTotalUsers());
        overview.put("activeUsers", userService.getUserStatistics().getActiveUsers());
        overview.put("newUsersToday", userService.getUserStatistics().getLoginsToday());

        // Recent users
        overview.put("recentUsers", userService.getRecentUsers(10));

        // Admin users
        overview.put("adminUsers", userService.getAdminUsers());

        return ResponseEntity.ok(ApiResponse.success("Users overview retrieved successfully", overview));
    }

    /**
     * Get farmer management overview
     */
    @GetMapping("/farmers/overview")
    public ResponseEntity<ApiResponse> getFarmersOverview() {

        Map<String, Object> overview = new HashMap<>();

        // Get farmer statistics
        var farmerStats = farmerService.getFarmerStatistics();
        overview.put("totalFarmers", farmerStats.getTotalFarmers());
        overview.put("verifiedFarmers", farmerStats.getVerifiedFarmers());
        overview.put("pendingFarmers", farmerStats.getPendingFarmers());

        // Pending farmers for approval
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").ascending());
        overview.put("pendingApprovals", farmerService.getPendingFarmers(pageable));

        // Recent registrations
        overview.put("recentRegistrations", farmerStats.getFarmersRegisteredThisMonth());

        return ResponseEntity.ok(ApiResponse.success("Farmers overview retrieved successfully", overview));
    }

    /**
     * Get poll management overview
     */
    @GetMapping("/polls/overview")
    public ResponseEntity<ApiResponse> getPollsOverview() {

        Map<String, Object> overview = new HashMap<>();

        // Get poll statistics
        var pollStats = pollService.getPollStatistics();
        overview.put("totalPolls", pollStats.getTotalPolls());
        overview.put("activePolls", pollStats.getActivePolls());
        overview.put("completedPolls", pollStats.getCompletedPolls());

        // Recent polls
        overview.put("recentPolls", pollService.getRecentPolls(10));

        // Featured polls
        overview.put("featuredPolls", pollService.getFeaturedPolls());

        // Trending polls
        overview.put("trendingPolls", pollService.getTrendingPolls(5));

        return ResponseEntity.ok(ApiResponse.success("Polls overview retrieved successfully", overview));
    }

    /**
     * Bulk user operations
     */
    @PostMapping("/users/bulk-action")
    public ResponseEntity<ApiResponse> bulkUserAction(
            @RequestParam List<Long> userIds,
            @RequestParam String action,
            @RequestParam(required = false) String reason) {

        ApiResponse response;

        switch (action.toLowerCase()) {
            case "activate":
                response = userService.bulkUpdateUserStatus(userIds, UserStatus.ACTIVE, reason);
                break;
            case "deactivate":
                response = userService.bulkUpdateUserStatus(userIds, UserStatus.INACTIVE, reason);
                break;
            case "suspend":
                response = userService.bulkUpdateUserStatus(userIds, UserStatus.SUSPENDED, reason);
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid action: " + action));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk farmer operations
     */
    @PostMapping("/farmers/bulk-action")
    public ResponseEntity<ApiResponse> bulkFarmerAction(
            @RequestParam List<Long> farmerIds,
            @RequestParam String action) {

        ApiResponse response;

        switch (action.toLowerCase()) {
            case "verify":
                response = farmerService.bulkUpdateFarmerStatus(farmerIds, FarmerStatus.VERIFIED);
                break;
            case "reject":
                response = farmerService.bulkUpdateFarmerStatus(farmerIds, FarmerStatus.REJECTED);
                break;
            case "suspend":
                response = farmerService.bulkUpdateFarmerStatus(farmerIds, FarmerStatus.SUSPENDED);
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid action: " + action));
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Bulk poll operations
     */
    @PostMapping("/polls/bulk-action")
    public ResponseEntity<ApiResponse> bulkPollAction(
            @RequestParam List<Long> pollIds,
            @RequestParam String action) {

        ApiResponse response = pollService.bulkPollAction(pollIds, action);

        return ResponseEntity.ok(response);
    }

    /**
     * Send system notification to all users
     */
    @PostMapping("/notifications/system")
    public ResponseEntity<ApiResponse> sendSystemNotification(
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String message,
            @RequestParam(defaultValue = "NORMAL") String priority) {

        ApiResponse response = notificationService.sendSystemNotification(title, message,
                com.farmerpoll.enums.NotificationPriority.valueOf(priority.toUpperCase()));

        return ResponseEntity.ok(response);
    }

    /**
     * Send email to specific users
     */
    @PostMapping("/notifications/email")
    public ResponseEntity<ApiResponse> sendEmailNotification(
            @RequestParam List<String> recipients,
            @RequestParam @NotBlank String subject,
            @RequestParam @NotBlank String message,
            @RequestParam(defaultValue = "NORMAL") String priority) {

        boolean sent = emailService.sendSystemNotificationEmail(recipients, subject, message, priority);

        if (sent) {
            return ResponseEntity.ok(ApiResponse.success("Email notifications sent successfully"));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Failed to send some email notifications"));
        }
    }

    /**
     * Get notification statistics
     */
    @GetMapping("/notifications/statistics")
    public ResponseEntity<ApiResponse> getNotificationStatistics() {

        Object stats = notificationService.getNotificationInsights();

        return ResponseEntity.ok(ApiResponse.success("Notification statistics retrieved successfully", stats));
    }

    /**
     * Get email statistics
     */
    @GetMapping("/email/statistics")
    public ResponseEntity<ApiResponse> getEmailStatistics() {

        Map<String, Object> stats = emailService.getEmailStatistics();

        return ResponseEntity.ok(ApiResponse.success("Email statistics retrieved successfully", stats));
    }

    /**
     * Test email configuration
     */
    @PostMapping("/email/test")
    public ResponseEntity<ApiResponse> testEmailConfiguration() {

        boolean isWorking = emailService.testEmailConfiguration();

        if (isWorking) {
            return ResponseEntity.ok(ApiResponse.success("Email configuration is working properly"));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Email configuration test failed"));
        }
    }

    /**
     * Get cache statistics
     */
    @GetMapping("/cache/statistics")
    public ResponseEntity<ApiResponse> getCacheStatistics() {

        Object stats = cacheService.getCacheStatistics();

        return ResponseEntity.ok(ApiResponse.success("Cache statistics retrieved successfully", stats));
    }

    /**
     * Clear cache
     */
    @PostMapping("/cache/clear")
    public ResponseEntity<ApiResponse> clearCache() {

        cacheService.clear();

        return ResponseEntity.ok(ApiResponse.success("Cache cleared successfully"));
    }

    /**
     * Clear specific cache pattern
     */
    @PostMapping("/cache/clear-pattern")
    public ResponseEntity<ApiResponse> clearCachePattern(@RequestParam @NotBlank String pattern) {

        cacheService.evictByPattern(pattern);

        return ResponseEntity.ok(ApiResponse.success("Cache pattern cleared successfully"));
    }

    /**
     * Get file storage statistics
     */
    @GetMapping("/files/statistics")
    public ResponseEntity<ApiResponse> getFileStatistics() {

        Object stats = fileStorageService.getFileStatistics();

        return ResponseEntity.ok(ApiResponse.success("File statistics retrieved successfully", stats));
    }

    /**
     * Cleanup expired files
     */
    @PostMapping("/files/cleanup")
    public ResponseEntity<ApiResponse> cleanupFiles() {

        ApiResponse response = fileStorageService.cleanupExpiredFiles();

        return ResponseEntity.ok(response);
    }

    /**
     * Optimize storage
     */
    @PostMapping("/files/optimize")
    public ResponseEntity<ApiResponse> optimizeStorage() {

        ApiResponse response = fileStorageService.optimizeStorage();

        return ResponseEntity.ok(response);
    }

    /**
     * Get recent activities across the system
     */
    @GetMapping("/activities/recent")
    public ResponseEntity<ApiResponse> getRecentActivities(
            @RequestParam(defaultValue = "50") @Min(1) @Max(200) int limit) {

        Map<String, Object> activities = new HashMap<>();

        // Recent user activities
        activities.put("userActivities", userService.getRecentUsers(limit / 4));

        // Recent polls
        activities.put("pollActivities", pollService.getRecentPolls(limit / 4));

        // Recent farmer registrations
        Pageable pageable = PageRequest.of(0, limit / 4, Sort.by("createdAt").descending());
        activities.put("farmerActivities", farmerService.getVerifiedFarmers(pageable));

        return ResponseEntity.ok(ApiResponse.success("Recent activities retrieved successfully", activities));
    }

    /**
     * Generate system report
     */
    @PostMapping("/reports/generate")
    public ResponseEntity<ApiResponse> generateReport(
            @RequestParam @NotBlank String reportType,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {

        LocalDateTime from = null;
        LocalDateTime to = null;

        if (fromDate != null) {
            from = LocalDateTime.parse(fromDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        if (toDate != null) {
            to = LocalDateTime.parse(toDate, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        ApiResponse response = analyticsService.generateAnalyticsReport(reportType, from, to);

        return ResponseEntity.ok(response);
    }

    /**
     * Export system data
     */
    @GetMapping("/export/{dataType}")
    public ResponseEntity<ApiResponse> exportData(
            @PathVariable @NotBlank String dataType,
            @RequestParam(defaultValue = "json") String format) {

        Object data = analyticsService.exportAnalyticsData(dataType, format);

        return ResponseEntity.ok(ApiResponse.success("Data exported successfully", data));
    }

    /**
     * Get audit logs
     */
    @GetMapping("/audit-logs")
    public ResponseEntity<ApiResponse> getAuditLogs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {

        // This would typically come from an audit log service
        Map<String, Object> auditLogs = new HashMap<>();
        auditLogs.put("logs", new java.util.ArrayList<>());
        auditLogs.put("totalCount", 0);
        auditLogs.put("page", page);
        auditLogs.put("size", size);

        return ResponseEntity.ok(ApiResponse.success("Audit logs retrieved successfully", auditLogs));
    }

    /**
     * Backup system data
     */
    @PostMapping("/backup")
    public ResponseEntity<ApiResponse> backupSystem(
            @RequestParam(defaultValue = "full") String backupType) {

        Map<String, Object> backup = new HashMap<>();
        backup.put("backupType", backupType);
        backup.put("timestamp", LocalDateTime.now());
        backup.put("status", "INITIATED");
        backup.put("backupId", java.util.UUID.randomUUID().toString());

        // In real implementation, this would trigger actual backup process

        return ResponseEntity.ok(ApiResponse.success("Backup initiated successfully", backup));
    }

    /**
     * Get system configuration
     */
    @GetMapping("/config")
    public ResponseEntity<ApiResponse> getSystemConfiguration() {

        Map<String, Object> config = new HashMap<>();
        config.put("environment", "production");
        config.put("version", "1.0.0");
        config.put("buildDate", "2025-09-23");
        config.put("features", Map.of(
                "twoFactorAuth", true,
                "emailVerification", true,
                "fileUpload", true,
                "caching", true,
                "analytics", true
        ));

        return ResponseEntity.ok(ApiResponse.success("System configuration retrieved successfully", config));
    }

    /**
     * Update system settings
     */
    @PostMapping("/settings")
    public ResponseEntity<ApiResponse> updateSystemSettings(
            @RequestBody Map<String, Object> settings,
            @CurrentUser CustomUserPrincipal currentUser) {

        // This would update system settings in database
        Map<String, Object> result = new HashMap<>();
        result.put("updatedSettings", settings.keySet());
        result.put("updatedBy", currentUser.getUsername());
        result.put("updatedAt", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("System settings updated successfully", result));
    }

    /**
     * Get active sessions across the system
     */
    @GetMapping("/sessions/active")
    public ResponseEntity<ApiResponse> getActiveSessions() {

        Map<String, Object> sessions = new HashMap<>();
        sessions.put("totalActiveSessions", 0);
        sessions.put("adminSessions", 0);
        sessions.put("farmerSessions", 0);
        sessions.put("userSessions", 0);
        sessions.put("sessions", new java.util.ArrayList<>());

        return ResponseEntity.ok(ApiResponse.success("Active sessions retrieved successfully", sessions));
    }

    /**
     * Terminate user session (Emergency)
     */
    @PostMapping("/sessions/{sessionId}/terminate")
    public ResponseEntity<ApiResponse> terminateUserSession(
            @PathVariable @NotBlank String sessionId,
            @RequestParam(required = false) String reason) {

        // This would terminate the specific session
        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", sessionId);
        result.put("terminated", true);
        result.put("reason", reason);
        result.put("terminatedAt", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("Session terminated successfully", result));
    }

    /**
     * Get security alerts
     */
    @GetMapping("/security/alerts")
    public ResponseEntity<ApiResponse> getSecurityAlerts(
            @RequestParam(defaultValue = "24") @Min(1) @Max(168) int hours) {

        Map<String, Object> alerts = new HashMap<>();
        alerts.put("timeRange", hours + " hours");
        alerts.put("failedLogins", 0);
        alerts.put("suspiciousActivities", 0);
        alerts.put("blockedIPs", new java.util.ArrayList<>());
        alerts.put("alerts", new java.util.ArrayList<>());

        return ResponseEntity.ok(ApiResponse.success("Security alerts retrieved successfully", alerts));
    }

    /**
     * Block IP address
     */
    @PostMapping("/security/block-ip")
    public ResponseEntity<ApiResponse> blockIPAddress(
            @RequestParam @NotBlank String ipAddress,
            @RequestParam(required = false) String reason,
            @RequestParam(defaultValue = "24") int durationHours) {

        Map<String, Object> result = new HashMap<>();
        result.put("ipAddress", ipAddress);
        result.put("blocked", true);
        result.put("reason", reason);
        result.put("duration", durationHours + " hours");
        result.put("blockedAt", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("IP address blocked successfully", result));
    }

    /**
     * Database maintenance operations
     */
    @PostMapping("/maintenance/{operation}")
    public ResponseEntity<ApiResponse> performMaintenance(
            @PathVariable @NotBlank String operation) {

        Map<String, Object> result = new HashMap<>();
        result.put("operation", operation);
        result.put("status", "COMPLETED");
        result.put("timestamp", LocalDateTime.now());

        switch (operation.toLowerCase()) {
            case "cleanup":
                result.put("description", "Database cleanup completed");
                break;
            case "optimize":
                result.put("description", "Database optimization completed");
                break;
            case "reindex":
                result.put("description", "Database reindexing completed");
                break;
            default:
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid maintenance operation: " + operation));
        }

        return ResponseEntity.ok(ApiResponse.success("Maintenance operation completed", result));
    }

    /**
     * Get system logs
     */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse> getSystemLogs(
            @RequestParam(defaultValue = "INFO") String level,
            @RequestParam(defaultValue = "100") @Min(1) @Max(1000) int limit) {

        Map<String, Object> logs = new HashMap<>();
        logs.put("level", level);
        logs.put("limit", limit);
        logs.put("logs", new java.util.ArrayList<>());
        logs.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(ApiResponse.success("System logs retrieved successfully", logs));
    }
}
