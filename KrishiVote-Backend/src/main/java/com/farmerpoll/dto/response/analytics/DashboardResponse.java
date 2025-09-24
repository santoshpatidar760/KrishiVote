package com.farmerpoll.dto.response.analytics;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class DashboardResponse {

    private OverviewStats overview;
    private List<RecentActivity> recentActivities;
    private List<TrendingItem> trendingPolls;
    private List<TrendingItem> trendingCrops;
    private Map<String, Object> charts;
    private List<Notification> urgentNotifications;
    private UserEngagement userEngagement;
    private SystemHealth systemHealth;
    private LocalDateTime lastUpdated;

    // Inner class for overview statistics
    public static class OverviewStats {
        private Long totalUsers;
        private Long totalFarmers;
        private Long totalPolls;
        private Long totalVotes;
        private Long activePolls;
        private Long todayVotes;
        private Double engagementRate;
        private Double growthRate;

        // Constructors
        public OverviewStats() {}

        // Getters and Setters
        public Long getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(Long totalUsers) {
            this.totalUsers = totalUsers;
        }

        public Long getTotalFarmers() {
            return totalFarmers;
        }

        public void setTotalFarmers(Long totalFarmers) {
            this.totalFarmers = totalFarmers;
        }

        public Long getTotalPolls() {
            return totalPolls;
        }

        public void setTotalPolls(Long totalPolls) {
            this.totalPolls = totalPolls;
        }

        public Long getTotalVotes() {
            return totalVotes;
        }

        public void setTotalVotes(Long totalVotes) {
            this.totalVotes = totalVotes;
        }

        public Long getActivePolls() {
            return activePolls;
        }

        public void setActivePolls(Long activePolls) {
            this.activePolls = activePolls;
        }

        public Long getTodayVotes() {
            return todayVotes;
        }

        public void setTodayVotes(Long todayVotes) {
            this.todayVotes = todayVotes;
        }

        public Double getEngagementRate() {
            return engagementRate;
        }

        public void setEngagementRate(Double engagementRate) {
            this.engagementRate = engagementRate;
        }

        public Double getGrowthRate() {
            return growthRate;
        }

        public void setGrowthRate(Double growthRate) {
            this.growthRate = growthRate;
        }
    }

    // Inner class for recent activities
    public static class RecentActivity {
        private String type;
        private String title;
        private String description;
        private String actorName;
        private String actorAvatar;
        private LocalDateTime timestamp;
        private String actionUrl;

        // Constructors
        public RecentActivity() {}

        // Getters and Setters
        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getActorName() {
            return actorName;
        }

        public void setActorName(String actorName) {
            this.actorName = actorName;
        }

        public String getActorAvatar() {
            return actorAvatar;
        }

        public void setActorAvatar(String actorAvatar) {
            this.actorAvatar = actorAvatar;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public String getActionUrl() {
            return actionUrl;
        }

        public void setActionUrl(String actionUrl) {
            this.actionUrl = actionUrl;
        }
    }

    // Inner class for trending items
    public static class TrendingItem {
        private Long id;
        private String title;
        private String type;
        private Long votes;
        private Double trendScore;
        private String imageUrl;

        // Constructors
        public TrendingItem() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Long getVotes() {
            return votes;
        }

        public void setVotes(Long votes) {
            this.votes = votes;
        }

        public Double getTrendScore() {
            return trendScore;
        }

        public void setTrendScore(Double trendScore) {
            this.trendScore = trendScore;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
    }

    // Inner class for notifications
    public static class Notification {
        private Long id;
        private String title;
        private String message;
        private String priority;
        private String actionUrl;

        // Constructors
        public Notification() {}

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getPriority() {
            return priority;
        }

        public void setPriority(String priority) {
            this.priority = priority;
        }

        public String getActionUrl() {
            return actionUrl;
        }

        public void setActionUrl(String actionUrl) {
            this.actionUrl = actionUrl;
        }
    }

    // Inner class for user engagement
    public static class UserEngagement {
        private Double dailyActiveUsers;
        private Double weeklyActiveUsers;
        private Double monthlyActiveUsers;
        private Double averageSessionDuration;
        private Double bounceRate;

        // Constructors
        public UserEngagement() {}

        // Getters and Setters
        public Double getDailyActiveUsers() {
            return dailyActiveUsers;
        }

        public void setDailyActiveUsers(Double dailyActiveUsers) {
            this.dailyActiveUsers = dailyActiveUsers;
        }

        public Double getWeeklyActiveUsers() {
            return weeklyActiveUsers;
        }

        public void setWeeklyActiveUsers(Double weeklyActiveUsers) {
            this.weeklyActiveUsers = weeklyActiveUsers;
        }

        public Double getMonthlyActiveUsers() {
            return monthlyActiveUsers;
        }

        public void setMonthlyActiveUsers(Double monthlyActiveUsers) {
            this.monthlyActiveUsers = monthlyActiveUsers;
        }

        public Double getAverageSessionDuration() {
            return averageSessionDuration;
        }

        public void setAverageSessionDuration(Double averageSessionDuration) {
            this.averageSessionDuration = averageSessionDuration;
        }

        public Double getBounceRate() {
            return bounceRate;
        }

        public void setBounceRate(Double bounceRate) {
            this.bounceRate = bounceRate;
        }
    }

    // Inner class for system health
    public static class SystemHealth {
        private String status;
        private Double cpuUsage;
        private Double memoryUsage;
        private Double diskUsage;
        private Integer activeConnections;
        private Double responseTime;

        // Constructors
        public SystemHealth() {}

        // Getters and Setters
        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public Double getCpuUsage() {
            return cpuUsage;
        }

        public void setCpuUsage(Double cpuUsage) {
            this.cpuUsage = cpuUsage;
        }

        public Double getMemoryUsage() {
            return memoryUsage;
        }

        public void setMemoryUsage(Double memoryUsage) {
            this.memoryUsage = memoryUsage;
        }

        public Double getDiskUsage() {
            return diskUsage;
        }

        public void setDiskUsage(Double diskUsage) {
            this.diskUsage = diskUsage;
        }

        public Integer getActiveConnections() {
            return activeConnections;
        }

        public void setActiveConnections(Integer activeConnections) {
            this.activeConnections = activeConnections;
        }

        public Double getResponseTime() {
            return responseTime;
        }

        public void setResponseTime(Double responseTime) {
            this.responseTime = responseTime;
        }
    }

    // Constructors
    public DashboardResponse() {
        this.lastUpdated = LocalDateTime.now();
    }

    // Getters and Setters
    public OverviewStats getOverview() {
        return overview;
    }

    public void setOverview(OverviewStats overview) {
        this.overview = overview;
    }

    public List<RecentActivity> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<RecentActivity> recentActivities) {
        this.recentActivities = recentActivities;
    }

    public List<TrendingItem> getTrendingPolls() {
        return trendingPolls;
    }

    public void setTrendingPolls(List<TrendingItem> trendingPolls) {
        this.trendingPolls = trendingPolls;
    }

    public List<TrendingItem> getTrendingCrops() {
        return trendingCrops;
    }

    public void setTrendingCrops(List<TrendingItem> trendingCrops) {
        this.trendingCrops = trendingCrops;
    }

    public Map<String, Object> getCharts() {
        return charts;
    }

    public void setCharts(Map<String, Object> charts) {
        this.charts = charts;
    }

    public List<Notification> getUrgentNotifications() {
        return urgentNotifications;
    }

    public void setUrgentNotifications(List<Notification> urgentNotifications) {
        this.urgentNotifications = urgentNotifications;
    }

    public UserEngagement getUserEngagement() {
        return userEngagement;
    }

    public void setUserEngagement(UserEngagement userEngagement) {
        this.userEngagement = userEngagement;
    }

    public SystemHealth getSystemHealth() {
        return systemHealth;
    }

    public void setSystemHealth(SystemHealth systemHealth) {
        this.systemHealth = systemHealth;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
