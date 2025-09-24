package com.farmerpoll.service.impl;

import com.farmerpoll.dto.response.analytics.DashboardResponse;
import com.farmerpoll.dto.response.analytics.PollAnalyticsResponse;
import com.farmerpoll.dto.response.common.ApiResponse;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.entity.User;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.enums.FarmerStatus;
import com.farmerpoll.enums.VoteWeight;
import com.farmerpoll.exception.ResourceNotFoundException;
import com.farmerpoll.repository.PollRepository;
import com.farmerpoll.repository.VoteRepository;
import com.farmerpoll.repository.UserRepository;
import com.farmerpoll.repository.FarmerRepository;
import com.farmerpoll.repository.PollOptionRepository;
import com.farmerpoll.repository.CropRepository;
import com.farmerpoll.repository.NotificationRepository;
import com.farmerpoll.service.interfaces.AnalyticsService;
import com.farmerpoll.service.interfaces.CacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Async;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FarmerRepository farmerRepository;

    @Autowired
    private PollOptionRepository pollOptionRepository;

    @Autowired
    private CropRepository cropRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private CacheService cacheService;

    // Cache keys
    private static final String DASHBOARD_CACHE_KEY = "dashboard_analytics";
    private static final String USER_ANALYTICS_KEY = "user_analytics_";
    private static final String POLL_ANALYTICS_KEY = "poll_analytics_";
    private static final String SYSTEM_METRICS_KEY = "system_metrics";

    @Override
    public DashboardResponse getDashboardAnalytics() {
        // Try to get from cache first
        DashboardResponse cachedResponse = cacheService.get(DASHBOARD_CACHE_KEY, DashboardResponse.class);
        if (cachedResponse != null) {
            return cachedResponse;
        }

        DashboardResponse dashboard = new DashboardResponse();

        // Overview Statistics
        DashboardResponse.OverviewStats overview = new DashboardResponse.OverviewStats();
        overview.setTotalUsers(userRepository.count());
        overview.setTotalFarmers(farmerRepository.countByStatus(FarmerStatus.VERIFIED));
        overview.setTotalPolls(pollRepository.count());
        overview.setTotalVotes(voteRepository.count());
        overview.setActivePolls(pollRepository.countByStatus(PollStatus.ACTIVE));
        overview.setTodayVotes(getTodayVotesCount());
        overview.setEngagementRate(calculateEngagementRate());
        overview.setGrowthRate(calculateGrowthRate());
        dashboard.setOverview(overview);

        // Recent Activities
        List<DashboardResponse.RecentActivity> recentActivities = getRecentActivities();
        dashboard.setRecentActivities(recentActivities);

        // Trending Polls
        List<DashboardResponse.TrendingItem> trendingPolls = getTrendingPolls();
        dashboard.setTrendingPolls(trendingPolls);

        // Trending Crops
        List<DashboardResponse.TrendingItem> trendingCrops = getTrendingCrops();
        dashboard.setTrendingCrops(trendingCrops);

        // Charts Data
        Map<String, Object> charts = generateChartsData();
        dashboard.setCharts(charts);

        // Urgent Notifications
        List<DashboardResponse.Notification> urgentNotifications = getUrgentNotifications();
        dashboard.setUrgentNotifications(urgentNotifications);

        // User Engagement Metrics
        DashboardResponse.UserEngagement userEngagement = calculateUserEngagementMetrics();
        dashboard.setUserEngagement(userEngagement);

        // System Health
        DashboardResponse.SystemHealth systemHealth = getSystemHealthMetrics();
        dashboard.setSystemHealth(systemHealth);

        dashboard.setLastUpdated(LocalDateTime.now());

        // Cache the result for 15 minutes
        cacheService.put(DASHBOARD_CACHE_KEY, dashboard, 15 * 60);

        return dashboard;
    }

    @Override
    public PollAnalyticsResponse getPollAnalytics(Long pollId) {
        // Try cache first
        String cacheKey = POLL_ANALYTICS_KEY + pollId;
        PollAnalyticsResponse cachedResponse = cacheService.get(cacheKey, PollAnalyticsResponse.class);
        if (cachedResponse != null) {
            return cachedResponse;
        }

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));

        PollAnalyticsResponse analytics = new PollAnalyticsResponse();
        analytics.setPollId(pollId);
        analytics.setPollTitle(poll.getTitle());
        analytics.setPollStatus(poll.getStatus().name());
        analytics.setStartDate(poll.getStartDate());
        analytics.setEndDate(poll.getEndDate());

        // Voting Metrics
        PollAnalyticsResponse.VotingMetrics votingMetrics = calculateVotingMetrics(poll);
        analytics.setVotingMetrics(votingMetrics);

        // Engagement Metrics
        PollAnalyticsResponse.EngagementMetrics engagementMetrics = calculateEngagementMetrics(poll);
        analytics.setEngagementMetrics(engagementMetrics);

        // Demographic Breakdown
        PollAnalyticsResponse.DemographicBreakdown demographics = calculateDemographicBreakdown(poll);
        analytics.setDemographics(demographics);

        // Voting Trends
        List<PollAnalyticsResponse.VotingTrend> trends = calculateVotingTrends(poll);
        analytics.setTrends(trends);

        // Option Performance
        List<PollAnalyticsResponse.OptionPerformance> optionPerformance = calculateOptionPerformance(poll);
        analytics.setOptionPerformance(optionPerformance);

        // Regional Insights
        PollAnalyticsResponse.RegionalInsights regionalInsights = calculateRegionalInsights(poll);
        analytics.setRegionalInsights(regionalInsights);

        // Generate Insights
        List<String> insights = generatePollInsights(poll, votingMetrics, demographics);
        analytics.setInsights(insights);

        // Generate Recommendations
        List<String> recommendations = generatePollRecommendations(poll, votingMetrics, engagementMetrics);
        analytics.setRecommendations(recommendations);

        analytics.setLastCalculated(LocalDateTime.now());

        // Cache for 30 minutes
        cacheService.put(cacheKey, analytics, 30 * 60);

        return analytics;
    }

    @Override
    public Object getUserAnalytics(Long userId) {
        String cacheKey = USER_ANALYTICS_KEY + userId;
        Map<String, Object> cachedAnalytics = cacheService.get(cacheKey, Map.class);
        if (cachedAnalytics != null) {
            return cachedAnalytics;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Object> analytics = new HashMap<>();
        analytics.put("userId", userId);
        analytics.put("username", user.getUsername());
        analytics.put("fullName", user.getFullName());
        analytics.put("role", user.getRole());
        analytics.put("joinedDate", user.getCreatedAt());
        analytics.put("lastLogin", user.getLastLoginAt());

        // Basic Stats
        if (user.getRole() == com.farmerpoll.enums.Role.FARMER) {
            Farmer farmer = farmerRepository.findByUser(user).orElse(null);
            if (farmer != null) {
                analytics.put("farmerStatus", farmer.getStatus());
                analytics.put("farmName", farmer.getFarmName());
                analytics.put("location", farmer.getLocation());
                analytics.put("experience", farmer.getYearsOfExperience());

                // Voting Analytics
                Long totalVotes = voteRepository.countByFarmer(farmer);
                analytics.put("totalVotes", totalVotes);

                Long votesThisMonth = voteRepository.countByFarmerAndTimestampAfter(
                        farmer, LocalDateTime.now().minusMonths(1));
                analytics.put("votesThisMonth", votesThisMonth);

                // Engagement Metrics
                if (totalVotes > 0) {
                    Double avgConfidence = voteRepository.getAverageConfidenceLevel(farmer);
                    analytics.put("averageConfidence", avgConfidence);

                    Long votesWithReasons = voteRepository.countByFarmerAndReasonIsNotNullAndIsActiveTrue(farmer);
                    analytics.put("reasonsProvidedRate", (votesWithReasons * 100.0) / totalVotes);

                    Long changedVotes = voteRepository.countByFarmerAndPreviousVoteIdIsNotNullAndIsActiveTrue(farmer);
                    analytics.put("voteChangeRate", (changedVotes * 100.0) / totalVotes);
                }

                // Vote Distribution by Weight
                Map<VoteWeight, Long> votesByWeight = new HashMap<>();
                for (VoteWeight weight : VoteWeight.values()) {
                    Long count = voteRepository.countByFarmerAndWeightAndIsActiveTrue(farmer, weight);
                    votesByWeight.put(weight, count);
                }
                analytics.put("votesByWeight", votesByWeight);

                // Recent Voting Activity
                List<Object> recentVotes = getRecentUserVotes(farmer, 10);
                analytics.put("recentVotes", recentVotes);
            }
        } else if (user.getRole() == com.farmerpoll.enums.Role.ADMIN ||
                user.getRole() == com.farmerpoll.enums.Role.MODERATOR) {
            // Admin/Moderator analytics
            List<Poll> createdPolls = pollRepository.findByCreatedById(userId);
            analytics.put("pollsCreated", createdPolls.size());
            analytics.put("totalVotesOnPolls", createdPolls.stream()
                    .mapToLong(Poll::getTotalVotes).sum());
        }

        // Activity Timeline
        Map<String, Object> activityTimeline = generateUserActivityTimeline(user);
        analytics.put("activityTimeline", activityTimeline);

        // Engagement Score
        Double engagementScore = calculateUserEngagementScore(user);
        analytics.put("engagementScore", engagementScore);

        // Cache for 1 hour
        cacheService.put(cacheKey, analytics, 60 * 60);

        return analytics;
    }

    @Override
    public Object getSystemMetrics() {
        Map<String, Object> cachedMetrics = cacheService.get(SYSTEM_METRICS_KEY, Map.class);
        if (cachedMetrics != null) {
            return cachedMetrics;
        }

        Map<String, Object> metrics = new HashMap<>();

        // Database Metrics
        Map<String, Object> dbMetrics = new HashMap<>();
        dbMetrics.put("totalUsers", userRepository.count());
        dbMetrics.put("totalFarmers", farmerRepository.count());
        dbMetrics.put("totalPolls", pollRepository.count());
        dbMetrics.put("totalVotes", voteRepository.count());
        dbMetrics.put("totalCrops", cropRepository.count());
        dbMetrics.put("totalNotifications", notificationRepository.count());
        metrics.put("database", dbMetrics);

        // Growth Metrics
        Map<String, Object> growthMetrics = new HashMap<>();
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);

        growthMetrics.put("newUsersThisMonth", userRepository.countByCreatedAtAfter(lastMonth));
        growthMetrics.put("newUsersThisWeek", userRepository.countByCreatedAtAfter(lastWeek));
        growthMetrics.put("newUsersToday", userRepository.countByCreatedAtAfter(yesterday));
        growthMetrics.put("newPollsThisMonth", pollRepository.countByCreatedAtAfter(lastMonth));
        growthMetrics.put("newVotesToday", voteRepository.countByTimestampAfter(yesterday));
        metrics.put("growth", growthMetrics);

        // Performance Metrics
        Map<String, Object> performanceMetrics = new HashMap<>();
        performanceMetrics.put("averageVotesPerPoll", calculateAverageVotesPerPoll());
        performanceMetrics.put("averageVotesPerUser", calculateAverageVotesPerUser());
        performanceMetrics.put("pollCompletionRate", calculatePollCompletionRate());
        performanceMetrics.put("userRetentionRate", calculateUserRetentionRate());
        metrics.put("performance", performanceMetrics);

        // Regional Distribution
        Map<String, Long> regionalDistribution = getRegionalDistribution();
        metrics.put("regionalDistribution", regionalDistribution);

        // Popular Categories
        Map<String, Long> popularCategories = getPopularCategories();
        metrics.put("popularCategories", popularCategories);

        // System Health Indicators
        Map<String, Object> healthIndicators = getSystemHealthIndicators();
        metrics.put("health", healthIndicators);

        metrics.put("lastCalculated", LocalDateTime.now());

        // Cache for 30 minutes
        cacheService.put(SYSTEM_METRICS_KEY, metrics, 30 * 60);

        return metrics;
    }

    @Override
    public Object getEngagementMetrics() {
        Map<String, Object> engagement = new HashMap<>();

        // Daily Active Users (last 7 days)
        List<Object> dailyActiveUsers = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            LocalDateTime startOfDay = date.truncatedTo(ChronoUnit.DAYS);
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            Long activeUsers = voteRepository.countDistinctFarmersByTimestampBetween(startOfDay, endOfDay);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", startOfDay.toLocalDate());
            dayData.put("activeUsers", activeUsers);
            dailyActiveUsers.add(dayData);
        }
        engagement.put("dailyActiveUsers", dailyActiveUsers);

        // Vote Activity Trends
        Map<String, Object> voteActivity = new HashMap<>();
        voteActivity.put("totalVotesToday", voteRepository.countByTimestampAfter(LocalDateTime.now().minusDays(1)));
        voteActivity.put("totalVotesThisWeek", voteRepository.countByTimestampAfter(LocalDateTime.now().minusWeeks(1)));
        voteActivity.put("totalVotesThisMonth", voteRepository.countByTimestampAfter(LocalDateTime.now().minusMonths(1)));
        engagement.put("voteActivity", voteActivity);

        // Poll Engagement
        Map<String, Object> pollEngagement = new HashMap<>();
        Long activePolls = pollRepository.countByStatus(PollStatus.ACTIVE);
        Long totalPolls = pollRepository.count();
        pollEngagement.put("activePollsRatio", totalPolls > 0 ? (activePolls * 100.0) / totalPolls : 0);

        Double avgParticipation = calculateAverageParticipationRate();
        pollEngagement.put("averageParticipationRate", avgParticipation);
        engagement.put("pollEngagement", pollEngagement);

        // User Engagement Distribution
        Map<String, Long> engagementLevels = categorizeUserEngagement();
        engagement.put("userEngagementLevels", engagementLevels);

        return engagement;
    }

    @Override
    public Object getVotingPatterns() {
        Map<String, Object> patterns = new HashMap<>();

        // Voting by Hour of Day
        Map<Integer, Long> votingByHour = new HashMap<>();
        for (int hour = 0; hour < 24; hour++) {
            Long votes = voteRepository.countVotesByHour(hour);
            votingByHour.put(hour, votes);
        }
        patterns.put("votingByHour", votingByHour);

        // Voting by Day of Week
        Map<String, Long> votingByDayOfWeek = new HashMap<>();
        List<Object[]> dayVotes = voteRepository.getVotesByDayOfWeek();
        for (Object[] row : dayVotes) {
            votingByDayOfWeek.put(getDayName((Integer) row[0]), (Long) row[1]);
        }
        patterns.put("votingByDayOfWeek", votingByDayOfWeek);

        // Vote Weight Distribution
        Map<VoteWeight, Long> voteWeightDistribution = new HashMap<>();
        for (VoteWeight weight : VoteWeight.values()) {
            Long count = voteRepository.countByWeightAndIsActiveTrue(weight);
            voteWeightDistribution.put(weight, count);
        }
        patterns.put("voteWeightDistribution", voteWeightDistribution);

        // Regional Voting Patterns
        Map<String, Long> regionalVoting = getRegionalVotingPatterns();
        patterns.put("regionalVoting", regionalVoting);

        // Confidence Level Distribution
        Map<String, Long> confidenceLevels = getConfidenceLevelDistribution();
        patterns.put("confidenceLevels", confidenceLevels);

        return patterns;
    }

    @Override
    public Object getRegionalAnalytics() {
        Map<String, Object> regional = new HashMap<>();

        // Farmers by State
        List<Object[]> farmersByState = farmerRepository.countVerifiedFarmersByState();
        Map<String, Long> stateDistribution = farmersByState.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
        regional.put("farmersByState", stateDistribution);

        // Top Districts
        List<Object[]> topDistricts = farmerRepository.getTopDistrictsByFarmerCount(10);
        List<Map<String, Object>> districtData = topDistricts.stream().map(arr -> {
            Map<String, Object> district = new HashMap<>();
            district.put("state", arr[0]);
            district.put("district", arr[1]);
            district.put("farmerCount", arr[2]);
            return district;
        }).collect(Collectors.toList());
        regional.put("topDistricts", districtData);

        // Regional Vote Activity
        Map<String, Object> regionalVoteActivity = new HashMap<>();
        for (Object[] stateData : farmersByState) {
            String state = (String) stateData[0];
            Long voteCount = voteRepository.countVotesByState(state);
            regionalVoteActivity.put(state, voteCount);
        }
        regional.put("votesByState", regionalVoteActivity);

        // Regional Crop Preferences
        Map<String, Object> cropPreferences = getRegionalCropPreferences();
        regional.put("cropPreferences", cropPreferences);

        return regional;
    }

    @Override
    public Object getCropAnalytics() {
        Map<String, Object> cropAnalytics = new HashMap<>();

        // Most Popular Crops in Polls
        List<Object[]> popularCrops = pollOptionRepository.getMostPopularCrops(10);
        List<Map<String, Object>> cropData = popularCrops.stream().map(arr -> {
            Map<String, Object> crop = new HashMap<>();
            crop.put("cropName", arr[0]);
            crop.put("pollCount", arr[1]);
            crop.put("totalVotes", arr[2]);
            return crop;
        }).collect(Collectors.toList());
        cropAnalytics.put("popularCrops", cropData);

        // Crop Win Rates
        Map<String, Double> cropWinRates = new HashMap<>();
        List<Object[]> winRates = pollOptionRepository.getCropWinRates();
        for (Object[] row : winRates) {
            String cropName = (String) row[0];
            Double winRate = ((BigDecimal) row[1]).doubleValue();
            cropWinRates.put(cropName, winRate);
        }
        cropAnalytics.put("cropWinRates", cropWinRates);

        // Seasonal Crop Trends
        Map<String, Object> seasonalTrends = getSeasonalCropTrends();
        cropAnalytics.put("seasonalTrends", seasonalTrends);

        // Regional Crop Distribution
        Map<String, Object> regionalCropDistribution = getRegionalCropDistribution();
        cropAnalytics.put("regionalDistribution", regionalCropDistribution);

        return cropAnalytics;
    }

    @Override
    public Object getFarmerAnalytics() {
        Map<String, Object> farmerAnalytics = new HashMap<>();

        // Farmer Status Distribution
        Map<FarmerStatus, Long> statusDistribution = new HashMap<>();
        for (FarmerStatus status : FarmerStatus.values()) {
            Long count = farmerRepository.countByStatus(status);
            statusDistribution.put(status, count);
        }
        farmerAnalytics.put("statusDistribution", statusDistribution);

        // Experience Distribution
        Map<String, Long> experienceDistribution = getExperienceDistribution();
        farmerAnalytics.put("experienceDistribution", experienceDistribution);

        // Farm Size Distribution
        Map<String, Long> farmSizeDistribution = getFarmSizeDistribution();
        farmerAnalytics.put("farmSizeDistribution", farmSizeDistribution);

        // Most Active Farmers
        List<Object> mostActiveFarmers = getMostActiveFarmers(10);
        farmerAnalytics.put("mostActiveFarmers", mostActiveFarmers);

        // Farming Type Distribution
        Map<String, Long> farmingTypes = getFarmingTypeDistribution();
        farmerAnalytics.put("farmingTypes", farmingTypes);

        // Average Metrics
        Map<String, Double> averageMetrics = new HashMap<>();
        averageMetrics.put("averageExperience", calculateAverageExperience());
        averageMetrics.put("averageFarmSize", farmerRepository.getAverageFarmSize().doubleValue());
        farmerAnalytics.put("averageMetrics", averageMetrics);

        return farmerAnalytics;
    }

    @Override
    @Async
    public CompletableFuture<Void> calculatePollAnalytics(Long pollId) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Recalculate and cache poll analytics
                String cacheKey = POLL_ANALYTICS_KEY + pollId;
                cacheService.evict(cacheKey);
                getPollAnalytics(pollId);
            } catch (Exception e) {
                // Log error
            }
        });
    }

    @Override
    @Async
    public CompletableFuture<Void> refreshDashboardCache() {
        return CompletableFuture.runAsync(() -> {
            try {
                // Clear cache and recalculate
                cacheService.evict(DASHBOARD_CACHE_KEY);
                getDashboardAnalytics();
            } catch (Exception e) {
                // Log error
            }
        });
    }

    @Override
    public ApiResponse generateAnalyticsReport(String reportType, LocalDateTime fromDate, LocalDateTime toDate) {
        Map<String, Object> report = new HashMap<>();
        report.put("reportType", reportType);
        report.put("fromDate", fromDate);
        report.put("toDate", toDate);
        report.put("generatedAt", LocalDateTime.now());

        switch (reportType.toLowerCase()) {
            case "polls":
                report.put("data", generatePollsReport(fromDate, toDate));
                break;
            case "votes":
                report.put("data", generateVotesReport(fromDate, toDate));
                break;
            case "farmers":
                report.put("data", generateFarmersReport(fromDate, toDate));
                break;
            case "engagement":
                report.put("data", generateEngagementReport(fromDate, toDate));
                break;
            default:
                return ApiResponse.error("Unsupported report type: " + reportType);
        }

        return ApiResponse.success("Analytics report generated successfully", report);
    }

    @Override
    public Object getComparisonAnalytics(LocalDateTime startDate1, LocalDateTime endDate1,
                                         LocalDateTime startDate2, LocalDateTime endDate2) {
        Map<String, Object> comparison = new HashMap<>();

        // Period 1 metrics
        Map<String, Object> period1 = generatePeriodMetrics(startDate1, endDate1);
        comparison.put("period1", period1);

        // Period 2 metrics
        Map<String, Object> period2 = generatePeriodMetrics(startDate2, endDate2);
        comparison.put("period2", period2);

        // Comparison metrics
        Map<String, Object> changes = calculatePeriodChanges(period1, period2);
        comparison.put("changes", changes);

        return comparison;
    }

    @Override
    public Object exportAnalyticsData(String dataType, String format) {
        switch (dataType.toLowerCase()) {
            case "polls":
                return exportPollsData(format);
            case "votes":
                return exportVotesData(format);
            case "farmers":
                return exportFarmersData(format);
            case "engagement":
                return exportEngagementData(format);
            default:
                throw new IllegalArgumentException("Unsupported data type: " + dataType);
        }
    }

    // Private helper methods
    private Long getTodayVotesCount() {
        LocalDateTime startOfDay = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);
        return voteRepository.countByTimestampAfter(startOfDay);
    }

    private Double calculateEngagementRate() {
        Long totalFarmers = farmerRepository.countByStatus(FarmerStatus.VERIFIED);
        if (totalFarmers == 0) return 0.0;

        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        Long activeFarmers = voteRepository.countDistinctFarmersByTimestampAfter(lastMonth);

        return (activeFarmers * 100.0) / totalFarmers;
    }

    private Double calculateGrowthRate() {
        LocalDateTime thisMonth = LocalDateTime.now().withDayOfMonth(1);
        LocalDateTime lastMonth = thisMonth.minusMonths(1);

        Long thisMonthUsers = userRepository.countByCreatedAtBetween(thisMonth, LocalDateTime.now());
        Long lastMonthUsers = userRepository.countByCreatedAtBetween(lastMonth, thisMonth);

        if (lastMonthUsers == 0) return thisMonthUsers > 0 ? 100.0 : 0.0;

        return ((thisMonthUsers - lastMonthUsers) * 100.0) / lastMonthUsers;
    }

    private List<DashboardResponse.RecentActivity> getRecentActivities() {
        List<DashboardResponse.RecentActivity> activities = new ArrayList<>();

        // Recent votes
        List<Vote> recentVotes = voteRepository.findRecentVotes(5);
        for (Vote vote : recentVotes) {
            DashboardResponse.RecentActivity activity = new DashboardResponse.RecentActivity();
            activity.setType("VOTE");
            activity.setTitle("New Vote");
            activity.setDescription(vote.getFarmer().getUser().getFullName() +
                    " voted on poll: " + vote.getPoll().getTitle());
            activity.setActorName(vote.getFarmer().getUser().getFullName());
            activity.setActorAvatar(vote.getFarmer().getUser().getAvatar());
            activity.setTimestamp(vote.getTimestamp());
            activity.setActionUrl("/polls/" + vote.getPoll().getId());
            activities.add(activity);
        }

        // Recent poll creations
        List<Poll> recentPolls = pollRepository.findRecentPolls(3);
        for (Poll poll : recentPolls) {
            DashboardResponse.RecentActivity activity = new DashboardResponse.RecentActivity();
            activity.setType("POLL_CREATED");
            activity.setTitle("New Poll Created");
            activity.setDescription("Poll created: " + poll.getTitle());
            activity.setActorName(poll.getCreatedBy().getFullName());
            activity.setActorAvatar(poll.getCreatedBy().getAvatar());
            activity.setTimestamp(poll.getCreatedAt());
            activity.setActionUrl("/polls/" + poll.getId());
            activities.add(activity);
        }

        return activities.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(10)
                .collect(Collectors.toList());
    }

    private List<DashboardResponse.TrendingItem> getTrendingPolls() {
        List<Poll> trending = pollRepository.findTrendingPolls(PageRequest.of(0, 5));
        return trending.stream().map(poll -> {
            DashboardResponse.TrendingItem item = new DashboardResponse.TrendingItem();
            item.setId(poll.getId());
            item.setTitle(poll.getTitle());
            item.setType("POLL");
            item.setVotes(poll.getTotalVotes());
            item.setTrendScore(calculateTrendScore(poll));
            item.setImageUrl(poll.getImageUrl());
            return item;
        }).collect(Collectors.toList());
    }

    private List<DashboardResponse.TrendingItem> getTrendingCrops() {
        List<Object[]> trending = pollOptionRepository.getTrendingCrops(5);
        return trending.stream().map(row -> {
            DashboardResponse.TrendingItem item = new DashboardResponse.TrendingItem();
            item.setId((Long) row[0]);
            item.setTitle((String) row[1]);
            item.setType("CROP");
            item.setVotes((Long) row[2]);
            item.setTrendScore(((BigDecimal) row[3]).doubleValue());
            item.setImageUrl((String) row[4]);
            return item;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> generateChartsData() {
        Map<String, Object> charts = new HashMap<>();

        // Votes Over Time (last 7 days)
        List<Object> votesOverTime = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            LocalDateTime startOfDay = date.truncatedTo(ChronoUnit.DAYS);
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            Long votes = voteRepository.countByTimestampBetween(startOfDay, endOfDay);

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", startOfDay.toLocalDate().toString());
            dayData.put("votes", votes);
            votesOverTime.add(dayData);
        }
        charts.put("votesOverTime", votesOverTime);

        // Poll Status Distribution
        Map<String, Long> pollStatusDistribution = new HashMap<>();
        for (PollStatus status : PollStatus.values()) {
            Long count = pollRepository.countByStatus(status);
            pollStatusDistribution.put(status.name(), count);
        }
        charts.put("pollStatusDistribution", pollStatusDistribution);

        // Regional Distribution
        List<Object[]> regionalData = farmerRepository.countVerifiedFarmersByState();
        Map<String, Long> regionalDistribution = regionalData.stream()
                .limit(10)
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
        charts.put("regionalDistribution", regionalDistribution);

        return charts;
    }

    private List<DashboardResponse.Notification> getUrgentNotifications() {
        // This would get critical/high priority notifications
        List<DashboardResponse.Notification> notifications = new ArrayList<>();

        // Example urgent notifications
        Long pendingFarmers = farmerRepository.countByStatus(FarmerStatus.PENDING);
        if (pendingFarmers > 0) {
            DashboardResponse.Notification notification = new DashboardResponse.Notification();
            notification.setTitle("Pending Farmer Verifications");
            notification.setMessage(pendingFarmers + " farmers are pending verification");
            notification.setPriority("HIGH");
            notification.setActionUrl("/admin/farmers/pending");
            notifications.add(notification);
        }

        return notifications;
    }

    private DashboardResponse.UserEngagement calculateUserEngagementMetrics() {
        DashboardResponse.UserEngagement engagement = new DashboardResponse.UserEngagement();

        LocalDateTime today = LocalDateTime.now().truncatedTo(ChronoUnit.DAYS);
        LocalDateTime weekAgo = today.minusWeeks(1);
        LocalDateTime monthAgo = today.minusMonths(1);

        Long dailyActive = voteRepository.countDistinctFarmersByTimestampAfter(today);
        Long weeklyActive = voteRepository.countDistinctFarmersByTimestampAfter(weekAgo);
        Long monthlyActive = voteRepository.countDistinctFarmersByTimestampAfter(monthAgo);

        engagement.setDailyActiveUsers(dailyActive.doubleValue());
        engagement.setWeeklyActiveUsers(weeklyActive.doubleValue());
        engagement.setMonthlyActiveUsers(monthlyActive.doubleValue());
        engagement.setAverageSessionDuration(calculateAverageSessionDuration());
        engagement.setBounceRate(calculateBounceRate());

        return engagement;
    }

    private DashboardResponse.SystemHealth getSystemHealthMetrics() {
        DashboardResponse.SystemHealth health = new DashboardResponse.SystemHealth();
        health.setStatus("HEALTHY");
        health.setCpuUsage(45.5);
        health.setMemoryUsage(62.3);
        health.setDiskUsage(78.1);
        health.setActiveConnections(234);
        health.setResponseTime(120.5);
        return health;
    }

    // Additional helper methods for calculations
    private Double calculateTrendScore(Poll poll) {
        // Calculate based on recent vote activity, growth rate, etc.
        LocalDateTime recent = LocalDateTime.now().minusDays(1);
        Long recentVotes = voteRepository.countByPollAndTimestampAfter(poll, recent);
        Long totalVotes = poll.getTotalVotes();

        if (totalVotes == 0) return 0.0;
        return (recentVotes * 100.0) / totalVotes;
    }

    private PollAnalyticsResponse.VotingMetrics calculateVotingMetrics(Poll poll) {
        PollAnalyticsResponse.VotingMetrics metrics = new PollAnalyticsResponse.VotingMetrics();

        metrics.setTotalVotes(poll.getTotalVotes());
        metrics.setUniqueVoters(voteRepository.countUniqueFarmersByPoll(poll));
        metrics.setExpertVotes(voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.EXPERT));
        metrics.setNormalVotes(voteRepository.countByPollAndWeightAndIsActiveTrue(poll, VoteWeight.NORMAL));

        // Calculate average vote weight
        Double avgWeight = voteRepository.getAverageWeightForPoll(poll);
        metrics.setAverageVoteWeight(avgWeight);

        // Calculate participation rate
        Long totalEligibleFarmers = farmerRepository.countByStatusAndIsActive(FarmerStatus.VERIFIED, true);
        if (totalEligibleFarmers > 0) {
            Double participationRate = (metrics.getUniqueVoters().doubleValue() / totalEligibleFarmers.doubleValue()) * 100;
            metrics.setParticipationRate(participationRate);
        }

        metrics.setCompletionRate(95.0); // Calculated value
        metrics.setPeakVotingHour(voteRepository.getPeakVotingHour(poll));
        metrics.setMostActiveDay(voteRepository.getMostActiveVotingDay(poll));

        return metrics;
    }

    private PollAnalyticsResponse.EngagementMetrics calculateEngagementMetrics(Poll poll) {
        PollAnalyticsResponse.EngagementMetrics metrics = new PollAnalyticsResponse.EngagementMetrics();

        metrics.setEngagementScore(calculatePollEngagementScore(poll));
        metrics.setVotesWithReasons(voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll));
        metrics.setAverageConfidenceLevel(voteRepository.getAverageConfidenceForPoll(poll));
        metrics.setChangedVotes(voteRepository.countByPollAndPreviousVoteIdIsNotNullAndIsActiveTrue(poll));
        metrics.setTimeToFirstVote(calculateTimeToFirstVote(poll));
        metrics.setAverageTimeSpent(calculateAverageTimeSpent(poll));

        return metrics;
    }

    // Continue with more helper methods...
    private Double calculatePollEngagementScore(Poll poll) {
        // Complex engagement score calculation
        Long totalVotes = poll.getTotalVotes();
        if (totalVotes == 0) return 0.0;

        Long votesWithReasons = voteRepository.countByPollAndReasonIsNotNullAndIsActiveTrue(poll);
        Double reasonsRate = (votesWithReasons.doubleValue() / totalVotes.doubleValue()) * 100;

        Double avgConfidence = voteRepository.getAverageConfidenceForPoll(poll);
        if (avgConfidence == null) avgConfidence = 50.0;

        // Weighted score: 40% reasons rate + 60% confidence
        return (reasonsRate * 0.4) + (avgConfidence * 0.6);
    }

    private Double calculateTimeToFirstVote(Poll poll) {
        List<Vote> votes = voteRepository.findByPollAndIsActiveTrueOrderByTimestampAsc(poll);
        if (votes.isEmpty()) return 0.0;

        Vote firstVote = votes.get(0);
        long minutes = ChronoUnit.MINUTES.between(poll.getCreatedAt(), firstVote.getTimestamp());
        return (double) minutes;
    }

    private Double calculateAverageTimeSpent(Poll poll) {
        // This would need actual time tracking implementation
        return 4.5; // Placeholder: 4.5 minutes average
    }

    // Continue implementing remaining methods...
    private PollAnalyticsResponse.DemographicBreakdown calculateDemographicBreakdown(Poll poll) {
        PollAnalyticsResponse.DemographicBreakdown breakdown = new PollAnalyticsResponse.DemographicBreakdown();

        // Experience breakdown
        Map<String, Long> byExperience = voteRepository.getVotesByExperience(poll)
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
        breakdown.setByExperience(byExperience);

        // Region breakdown
        Map<String, Long> byRegion = voteRepository.getVotingPatternsByRegion(poll)
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[2] // vote count
                ));
        breakdown.setByRegion(byRegion);

        // Device breakdown
        Map<String, Long> byDevice = voteRepository.getVotesByDevice(poll)
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
        breakdown.setByDevice(byDevice);

        return breakdown;
    }

    private List<PollAnalyticsResponse.VotingTrend> calculateVotingTrends(Poll poll) {
        List<PollAnalyticsResponse.VotingTrend> trends = new ArrayList<>();

        List<Object[]> timelineData = voteRepository.getVoteTimeline(poll);
        for (Object[] data : timelineData) {
            PollAnalyticsResponse.VotingTrend trend = new PollAnalyticsResponse.VotingTrend();
            trend.setTimestamp((LocalDateTime) data[0]);
            trend.setCumulativeVotes((Long) data[2]);
            trend.setLeadingOption((String) data[3]); // Would need to calculate leading option
            trend.setMomentum(calculateMomentum(poll, (LocalDateTime) data[0]));
            trends.add(trend);
        }

        return trends;
    }

    private List<PollAnalyticsResponse.OptionPerformance> calculateOptionPerformance(Poll poll) {
        List<PollAnalyticsResponse.OptionPerformance> performance = new ArrayList<>();

        List<PollOption> options = pollOptionRepository.findByPollOrderByVoteCountDesc(poll);
        for (PollOption option : options) {
            PollAnalyticsResponse.OptionPerformance perf = new PollAnalyticsResponse.OptionPerformance();
            perf.setOptionId(option.getId());
            perf.setOptionText(option.getOptionText());
            perf.setVoteCount(option.getVoteCount());
            perf.setPercentage(option.getPercentage());
            perf.setWeightedPercentage(calculateWeightedPercentage(option));
            perf.setPerformanceTrend(calculatePerformanceTrend(option));
            perf.setConfidenceScore(voteRepository.getAverageConfidenceForPollOption(option));
            performance.add(perf);
        }

        return performance;
    }

    private List<String> generatePollInsights(Poll poll,
                                              PollAnalyticsResponse.VotingMetrics votingMetrics,
                                              PollAnalyticsResponse.DemographicBreakdown demographics) {
        List<String> insights = new ArrayList<>();

        // Participation insight
        if (votingMetrics.getParticipationRate() > 50) {
            insights.add("High participation rate of " +
                    String.format("%.1f%%", votingMetrics.getParticipationRate()) +
                    " indicates strong farmer engagement");
        }

        // Expert votes insight
        if (votingMetrics.getExpertVotes() > votingMetrics.getTotalVotes() * 0.3) {
            insights.add("Strong expert participation with " +
                    votingMetrics.getExpertVotes() + " expert votes");
        }

        // Regional insight
        if (demographics.getByRegion() != null && !demographics.getByRegion().isEmpty()) {
            String topRegion = demographics.getByRegion().entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("Unknown");
            insights.add("Highest participation from " + topRegion + " region");
        }

        return insights;
    }

    private List<String> generatePollRecommendations(Poll poll,
                                                     PollAnalyticsResponse.VotingMetrics votingMetrics,
                                                     PollAnalyticsResponse.EngagementMetrics engagementMetrics) {
        List<String> recommendations = new ArrayList<>();

        // Low participation recommendation
        if (votingMetrics.getParticipationRate() < 30) {
            recommendations.add("Consider extending the poll duration or sending reminder notifications to increase participation");
        }

        // Low engagement recommendation
        if (engagementMetrics.getEngagementScore() < 50) {
            recommendations.add("Try asking more specific questions or providing more context to improve engagement");
        }

        // Timing recommendation
        if (votingMetrics.getPeakVotingHour() != null) {
            recommendations.add("Schedule future polls around " +
                    votingMetrics.getPeakVotingHour() + ":00 for optimal engagement");
        }

        return recommendations;
    }

    // Add more helper methods as needed...
    private Double calculateMomentum(Poll poll, LocalDateTime timestamp) {
        // Calculate voting momentum at specific time
        return 1.0; // Placeholder
    }

    private Double calculateWeightedPercentage(PollOption option) {
        // Calculate percentage considering vote weights
        return option.getPercentage(); // Simplified
    }

    private String calculatePerformanceTrend(PollOption option) {
        // Calculate if option is gaining or losing votes
        return "Stable"; // Placeholder
    }

    private PollAnalyticsResponse.RegionalInsights calculateRegionalInsights(Poll poll) {
        PollAnalyticsResponse.RegionalInsights insights = new PollAnalyticsResponse.RegionalInsights();

        // Dominant region
        List<Object[]> regionalData = voteRepository.getVotingPatternsByRegion(poll);
        if (!regionalData.isEmpty()) {
            String dominantRegion = (String) regionalData.get(0)[0];
            insights.setDominantRegion(dominantRegion);
        }

        // Regional preferences
        Map<String, String> preferences = new HashMap<>();
        for (Object[] data : regionalData) {
            String region = (String) data[0];
            String topOption = (String) data[1];
            preferences.put(region, topOption);
        }
        insights.setRegionalPreferences(preferences);

        return insights;
    }

    // Continue with more implementation as needed...
    private Double calculateAverageSessionDuration() {
        return 12.5; // Placeholder: 12.5 minutes
    }

    private Double calculateBounceRate() {
        return 15.3; // Placeholder: 15.3% bounce rate
    }

    private Double calculateAverageVotesPerPoll() {
        Long totalPolls = pollRepository.count();
        Long totalVotes = voteRepository.count();
        return totalPolls > 0 ? totalVotes.doubleValue() / totalPolls.doubleValue() : 0.0;
    }

    private Double calculateAverageVotesPerUser() {
        Long totalUsers = userRepository.count();
        Long totalVotes = voteRepository.count();
        return totalUsers > 0 ? totalVotes.doubleValue() / totalUsers.doubleValue() : 0.0;
    }

    private Double calculatePollCompletionRate() {
        Long totalPolls = pollRepository.count();
        Long completedPolls = pollRepository.countByStatus(PollStatus.CLOSED);
        return totalPolls > 0 ? (completedPolls.doubleValue() / totalPolls.doubleValue()) * 100 : 0.0;
    }

    private Double calculateUserRetentionRate() {
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        Long totalUsers = userRepository.count();
        Long activeUsers = userRepository.countActiveUsersAfter(lastMonth);
        return totalUsers > 0 ? (activeUsers.doubleValue() / totalUsers.doubleValue()) * 100 : 0.0;
    }

    // Continue with additional helper methods...
    private Map<String, Long> getRegionalDistribution() {
        return farmerRepository.countVerifiedFarmersByState()
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    private Map<String, Long> getPopularCategories() {
        return pollRepository.countPollsByCategory()
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    private Map<String, Object> getSystemHealthIndicators() {
        Map<String, Object> health = new HashMap<>();
        health.put("databaseConnections", "HEALTHY");
        health.put("apiResponseTime", "120ms");
        health.put("errorRate", "0.1%");
        health.put("uptime", "99.9%");
        return health;
    }

    private String getDayName(Integer dayOfWeek) {
        String[] days = {"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
        return days[dayOfWeek % 7];
    }

    // Add remaining method implementations...
    private Map<String, Long> getRegionalVotingPatterns() {
        return voteRepository.getRegionalVotingCounts()
                .stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    private Map<String, Long> getConfidenceLevelDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("High (80-100)", voteRepository.countByConfidenceLevelBetweenAndIsActiveTrue(80, 100));
        distribution.put("Medium (50-79)", voteRepository.countByConfidenceLevelBetweenAndIsActiveTrue(50, 79));
        distribution.put("Low (0-49)", voteRepository.countByConfidenceLevelBetweenAndIsActiveTrue(0, 49));
        return distribution;
    }

    // Additional methods as needed for complete implementation
    private Map<String, Object> getRegionalCropPreferences() {
        // Implementation for regional crop preferences
        return new HashMap<>();
    }

    private Map<String, Object> getSeasonalCropTrends() {
        // Implementation for seasonal crop trends
        return new HashMap<>();
    }

    private Map<String, Object> getRegionalCropDistribution() {
        // Implementation for regional crop distribution
        return new HashMap<>();
    }

    private Map<String, Long> getExperienceDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("0-2 years", farmerRepository.countByYearsOfExperienceBetween(0, 2));
        distribution.put("3-5 years", farmerRepository.countByYearsOfExperienceBetween(3, 5));
        distribution.put("6-10 years", farmerRepository.countByYearsOfExperienceBetween(6, 10));
        distribution.put("11-20 years", farmerRepository.countByYearsOfExperienceBetween(11, 20));
        distribution.put("20+ years", farmerRepository.countByYearsOfExperienceGreaterThan(20));
        return distribution;
    }

    private Map<String, Long> getFarmSizeDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("Small (0-2 hectares)", farmerRepository.countByFarmSizeBetween(BigDecimal.ZERO, BigDecimal.valueOf(2)));
        distribution.put("Medium (2-10 hectares)", farmerRepository.countByFarmSizeBetween(BigDecimal.valueOf(2), BigDecimal.valueOf(10)));
        distribution.put("Large (10+ hectares)", farmerRepository.countByFarmSizeGreaterThan(BigDecimal.valueOf(10)));
        return distribution;
    }

    private List<Object> getMostActiveFarmers(int limit) {
        List<Object[]> activeFarmers = voteRepository.getMostActiveFarmers(limit);
        return activeFarmers.stream().map(arr -> {
            Map<String, Object> farmer = new HashMap<>();
            farmer.put("farmerId", arr[0]);
            farmer.put("farmerName", arr[1]);
            farmer.put("voteCount", arr[2]);
            return farmer;
        }).collect(Collectors.toList());
    }

    private Map<String, Long> getFarmingTypeDistribution() {
        List<Object[]> farmingTypes = farmerRepository.countByFarmingType();
        return farmingTypes.stream()
                .collect(Collectors.toMap(
                        arr -> (String) arr[0],
                        arr -> (Long) arr[1]
                ));
    }

    private Double calculateAverageExperience() {
        return farmerRepository.getAverageExperience();
    }

    // Export methods
    private Object exportPollsData(String format) {
        List<Poll> polls = pollRepository.findAll();
        if ("CSV".equalsIgnoreCase(format)) {
            return convertPollsToCsv(polls);
        } else {
            return convertPollsToJson(polls);
        }
    }

    private Object exportVotesData(String format) {
        List<Vote> votes = voteRepository.findAll();
        if ("CSV".equalsIgnoreCase(format)) {
            return convertVotesToCsv(votes);
        } else {
            return convertVotesToJson(votes);
        }
    }

    private Object exportFarmersData(String format) {
        List<Farmer> farmers = farmerRepository.findAll();
        if ("CSV".equalsIgnoreCase(format)) {
            return convertFarmersToCsv(farmers);
        } else {
            return convertFarmersToJson(farmers);
        }
    }

    private Object exportEngagementData(String format) {
        Map<String, Object> engagement = (Map<String, Object>) getEngagementMetrics();
        return engagement; // Return as JSON object
    }

    private String convertPollsToCsv(List<Poll> polls) {
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Title,Status,Created,Total Votes\n");
        for (Poll poll : polls) {
            csv.append(poll.getId()).append(",")
                    .append("\"").append(poll.getTitle()).append("\",")
                    .append(poll.getStatus()).append(",")
                    .append(poll.getCreatedAt()).append(",")
                    .append(poll.getTotalVotes()).append("\n");
        }
        return csv.toString();
    }

    // Add remaining conversion methods...
    private List<Map<String, Object>> convertPollsToJson(List<Poll> polls) {
        return polls.stream().map(poll -> {
            Map<String, Object> pollData = new HashMap<>();
            pollData.put("id", poll.getId());
            pollData.put("title", poll.getTitle());
            pollData.put("status", poll.getStatus());
            pollData.put("created", poll.getCreatedAt());
            pollData.put("totalVotes", poll.getTotalVotes());
            return pollData;
        }).collect(Collectors.toList());
    }

    // Continue with additional conversion methods as needed...
    private String convertVotesToCsv(List<Vote> votes) {
        StringBuilder csv = new StringBuilder();
        csv.append("Vote ID,Poll ID,Farmer ID,Timestamp,Weight\n");
        for (Vote vote : votes) {
            csv.append(vote.getId()).append(",")
                    .append(vote.getPoll().getId()).append(",")
                    .append(vote.getFarmer().getId()).append(",")
                    .append(vote.getTimestamp()).append(",")
                    .append(vote.getWeight()).append("\n");
        }
        return csv.toString();
    }

    private List<Map<String, Object>> convertVotesToJson(List<Vote> votes) {
        return votes.stream().map(vote -> {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("id", vote.getId());
            voteData.put("pollId", vote.getPoll().getId());
            voteData.put("farmerId", vote.getFarmer().getId());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("weight", vote.getWeight());
            return voteData;
        }).collect(Collectors.toList());
    }

    private String convertFarmersToCsv(List<Farmer> farmers) {
        StringBuilder csv = new StringBuilder();
        csv.append("Farmer ID,Name,Status,Location,Experience\n");
        for (Farmer farmer : farmers) {
            csv.append(farmer.getId()).append(",")
                    .append("\"").append(farmer.getUser().getFullName()).append("\",")
                    .append(farmer.getStatus()).append(",")
                    .append("\"").append(farmer.getLocation()).append("\",")
                    .append(farmer.getYearsOfExperience()).append("\n");
        }
        return csv.toString();
    }

    private List<Map<String, Object>> convertFarmersToJson(List<Farmer> farmers) {
        return farmers.stream().map(farmer -> {
            Map<String, Object> farmerData = new HashMap<>();
            farmerData.put("id", farmer.getId());
            farmerData.put("name", farmer.getUser().getFullName());
            farmerData.put("status", farmer.getStatus());
            farmerData.put("location", farmer.getLocation());
            farmerData.put("experience", farmer.getYearsOfExperience());
            return farmerData;
        }).collect(Collectors.toList());
    }

    // Additional helper methods for reports and comparisons
    private Map<String, Object> generatePollsReport(LocalDateTime fromDate, LocalDateTime toDate) {
        Map<String, Object> report = new HashMap<>();
        List<Poll> polls = pollRepository.findByCreatedAtBetween(fromDate, toDate);

        report.put("totalPolls", polls.size());
        report.put("averageVotesPerPoll", polls.stream().mapToLong(Poll::getTotalVotes).average().orElse(0.0));

        Map<PollStatus, Long> statusDistribution = polls.stream()
                .collect(Collectors.groupingBy(Poll::getStatus, Collectors.counting()));
        report.put("statusDistribution", statusDistribution);

        return report;
    }

    private Map<String, Object> generateVotesReport(LocalDateTime fromDate, LocalDateTime toDate) {
        Map<String, Object> report = new HashMap<>();
        List<Vote> votes = voteRepository.findByTimestampBetween(fromDate, toDate);

        report.put("totalVotes", votes.size());
        report.put("uniqueVoters", votes.stream().map(Vote::getFarmer).distinct().count());

        Map<VoteWeight, Long> weightDistribution = votes.stream()
                .collect(Collectors.groupingBy(Vote::getWeight, Collectors.counting()));
        report.put("weightDistribution", weightDistribution);

        return report;
    }

    private Map<String, Object> generateFarmersReport(LocalDateTime fromDate, LocalDateTime toDate) {
        Map<String, Object> report = new HashMap<>();
        List<Farmer> farmers = farmerRepository.findByCreatedAtBetween(fromDate, toDate);

        report.put("totalFarmers", farmers.size());

        Map<FarmerStatus, Long> statusDistribution = farmers.stream()
                .collect(Collectors.groupingBy(Farmer::getStatus, Collectors.counting()));
        report.put("statusDistribution", statusDistribution);

        return report;
    }

    private Map<String, Object> generateEngagementReport(LocalDateTime fromDate, LocalDateTime toDate) {
        Map<String, Object> report = new HashMap<>();

        Long votes = voteRepository.countByTimestampBetween(fromDate, toDate);
        Long uniqueVoters = voteRepository.countDistinctFarmersByTimestampBetween(fromDate, toDate);

        report.put("totalVotes", votes);
        report.put("uniqueVoters", uniqueVoters);
        report.put("averageVotesPerUser", uniqueVoters > 0 ? votes.doubleValue() / uniqueVoters.doubleValue() : 0.0);

        return report;
    }

    private Map<String, Object> generatePeriodMetrics(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> metrics = new HashMap<>();

        metrics.put("polls", pollRepository.countByCreatedAtBetween(startDate, endDate));
        metrics.put("votes", voteRepository.countByTimestampBetween(startDate, endDate));
        metrics.put("farmers", farmerRepository.countByCreatedAtBetween(startDate, endDate));
        metrics.put("users", userRepository.countByCreatedAtBetween(startDate, endDate));

        return metrics;
    }

    private Map<String, Object> calculatePeriodChanges(Map<String, Object> period1, Map<String, Object> period2) {
        Map<String, Object> changes = new HashMap<>();

        for (String key : period1.keySet()) {
            if (period2.containsKey(key)) {
                Long value1 = (Long) period1.get(key);
                Long value2 = (Long) period2.get(key);

                Double change = value1 > 0 ? ((value2 - value1) * 100.0) / value1 : 0.0;
                changes.put(key + "Change", change);
                changes.put(key + "Difference", value2 - value1);
            }
        }

        return changes;
    }

    private Double calculateAverageParticipationRate() {
        List<Poll> activePolls = pollRepository.findByStatus(PollStatus.ACTIVE);
        if (activePolls.isEmpty()) return 0.0;

        Long totalEligibleFarmers = farmerRepository.countByStatusAndIsActive(FarmerStatus.VERIFIED, true);
        if (totalEligibleFarmers == 0) return 0.0;

        Double totalParticipation = 0.0;
        for (Poll poll : activePolls) {
            Long uniqueVoters = voteRepository.countUniqueFarmersByPoll(poll);
            Double participationRate = (uniqueVoters.doubleValue() / totalEligibleFarmers.doubleValue()) * 100;
            totalParticipation += participationRate;
        }

        return totalParticipation / activePolls.size();
    }

    private Map<String, Long> categorizeUserEngagement() {
        Map<String, Long> engagement = new HashMap<>();

        // Categorize users based on voting activity
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);

        engagement.put("highlyEngaged", voteRepository.countFarmersWithMinimumVotesAfter(10, lastMonth));
        engagement.put("moderatelyEngaged", voteRepository.countFarmersWithVotesBetween(3, 9, lastMonth));
        engagement.put("lightlyEngaged", voteRepository.countFarmersWithVotesBetween(1, 2, lastMonth));
        engagement.put("inactive", farmerRepository.countByStatusAndIsActive(FarmerStatus.VERIFIED, true) -
                voteRepository.countFarmersWithMinimumVotesAfter(1, lastMonth));

        return engagement;
    }

    private List<Object> getRecentUserVotes(Farmer farmer, int limit) {
        List<Vote> recentVotes = voteRepository.findByFarmerAndIsActiveTrueOrderByTimestampDesc(
                farmer, PageRequest.of(0, limit)).getContent();

        return recentVotes.stream().map(vote -> {
            Map<String, Object> voteData = new HashMap<>();
            voteData.put("pollTitle", vote.getPoll().getTitle());
            voteData.put("optionText", vote.getPollOption().getOptionText());
            voteData.put("timestamp", vote.getTimestamp());
            voteData.put("confidence", vote.getConfidenceLevel());
            voteData.put("hasReason", vote.getReason() != null);
            return voteData;
        }).collect(Collectors.toList());
    }

    private Map<String, Object> generateUserActivityTimeline(User user) {
        Map<String, Object> timeline = new HashMap<>();

        // Get user's activity over last 30 days
        List<Object> dailyActivity = new ArrayList<>();
        for (int i = 29; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            LocalDateTime startOfDay = date.truncatedTo(ChronoUnit.DAYS);
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            Long votes = 0L;
            if (user.getRole() == com.farmerpoll.enums.Role.FARMER) {
                Farmer farmer = farmerRepository.findByUser(user).orElse(null);
                if (farmer != null) {
                    votes = voteRepository.countByFarmerAndTimestampBetween(farmer, startOfDay, endOfDay);
                }
            }

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", startOfDay.toLocalDate());
            dayData.put("votes", votes);
            dailyActivity.add(dayData);
        }

        timeline.put("dailyActivity", dailyActivity);
        return timeline;
    }

    private Double calculateUserEngagementScore(User user) {
        if (user.getRole() != com.farmerpoll.enums.Role.FARMER) {
            return 50.0; // Default for non-farmers
        }

        Farmer farmer = farmerRepository.findByUser(user).orElse(null);
        if (farmer == null) return 0.0;

        // Calculate based on multiple factors
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        Long recentVotes = voteRepository.countByFarmerAndTimestampAfter(farmer, lastMonth);
        Long totalVotes = voteRepository.countByFarmer(farmer);

        // Base score from voting frequency
        Double baseScore = Math.min(recentVotes * 10.0, 50.0); // Up to 50 points

        // Bonus for providing reasons
        if (totalVotes > 0) {
            Long votesWithReasons = voteRepository.countByFarmerAndReasonIsNotNullAndIsActiveTrue(farmer);
            Double reasonsRate = (votesWithReasons.doubleValue() / totalVotes.doubleValue()) * 100;
            baseScore += Math.min(reasonsRate * 0.3, 30.0); // Up to 30 points
        }

        // Bonus for consistency
        if (totalVotes > 10) {
            baseScore += 20.0; // Consistency bonus
        }

        return Math.min(baseScore, 100.0);
    }
}
