package com.farmerpoll.repository;

import com.farmerpoll.entity.Analytics;
import com.farmerpoll.entity.Crop;
import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.Poll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalyticsRepository extends JpaRepository<Analytics, Long>, JpaSpecificationExecutor<Analytics> {

    // Basic finder methods
    List<Analytics> findByPoll(Poll poll);

    List<Analytics> findByPollId(Long pollId);

    Optional<Analytics> findByPollAndAnalyticsDate(Poll poll, LocalDate analyticsDate);

    Optional<Analytics> findByPollIdAndAnalyticsDate(Long pollId, LocalDate analyticsDate);

    List<Analytics> findByFarmer(Farmer farmer);

    List<Analytics> findByCrop(Crop crop);

    // Date-based queries
    List<Analytics> findByAnalyticsDate(LocalDate date);

    List<Analytics> findByAnalyticsDateBetween(LocalDate startDate, LocalDate endDate);

    List<Analytics> findByAnalyticsDateAfter(LocalDate afterDate);

    List<Analytics> findByAnalyticsDateBefore(LocalDate beforeDate);

    @Query("SELECT a FROM Analytics a WHERE a.analyticsDate >= :fromDate ORDER BY a.analyticsDate DESC")
    List<Analytics> findRecentAnalytics(@Param("fromDate") LocalDate fromDate);

    // Region-based queries
    List<Analytics> findByRegion(String region);

    List<Analytics> findByState(String state);

    List<Analytics> findByDistrict(String district);

    List<Analytics> findByRegionAndAnalyticsDate(String region, LocalDate date);

    List<Analytics> findByStateAndDistrict(String state, String district);

    @Query("SELECT DISTINCT a.region FROM Analytics a WHERE a.region IS NOT NULL ORDER BY a.region")
    List<String> findAllRegions();

    @Query("SELECT DISTINCT a.state FROM Analytics a WHERE a.state IS NOT NULL ORDER BY a.state")
    List<String> findAllStates();

    // Vote count queries
    List<Analytics> findByTotalVotesGreaterThan(Long minVotes);

    List<Analytics> findByTotalVotesBetween(Long minVotes, Long maxVotes);

    List<Analytics> findByUniqueVotersGreaterThan(Long minVoters);

    @Query("SELECT a FROM Analytics a ORDER BY a.totalVotes DESC")
    List<Analytics> findByTotalVotesDesc(Pageable pageable);

    // Top choices queries
    List<Analytics> findByTopChoiceId(Long topChoiceId);

    List<Analytics> findByTopChoiceName(String topChoiceName);

    @Query("SELECT a FROM Analytics a WHERE a.topChoicePercentage >= :minPercentage ORDER BY a.topChoicePercentage DESC")
    List<Analytics> findByTopChoicePercentageGreaterThan(@Param("minPercentage") Double minPercentage);

    // Engagement queries
    List<Analytics> findByEngagementScoreGreaterThan(Double minScore);

    List<Analytics> findByParticipationRateGreaterThan(Double minRate);

    List<Analytics> findByCompletionRateGreaterThan(Double minRate);

    @Query("SELECT a FROM Analytics a ORDER BY a.engagementScore DESC")
    List<Analytics> findByEngagementScoreDesc(Pageable pageable);

    // Final/Non-final queries
    List<Analytics> findByIsFinalTrue();

    List<Analytics> findByIsFinalFalse();

    List<Analytics> findByPollAndIsFinalTrue(Poll poll);

    // Calculation status queries
    List<Analytics> findByNextCalculationAtBefore(LocalDateTime beforeTime);

    @Query("SELECT a FROM Analytics a WHERE a.nextCalculationAt IS NOT NULL AND a.nextCalculationAt <= :now")
    List<Analytics> findAnalyticsNeedingRecalculation(@Param("now") LocalDateTime now);

    List<Analytics> findByLastCalculatedAtBefore(LocalDateTime beforeTime);

    // Version queries
    List<Analytics> findByVersion(Integer version);

    @Query("SELECT a FROM Analytics a WHERE a.poll = :poll ORDER BY a.version DESC")
    List<Analytics> findByPollOrderByVersionDesc(@Param("poll") Poll poll);

    @Query("SELECT a FROM Analytics a WHERE a.poll = :poll AND a.version = (SELECT MAX(a2.version) FROM Analytics a2 WHERE a2.poll = :poll)")
    Optional<Analytics> findLatestByPoll(@Param("poll") Poll poll);

    // Trend queries
    List<Analytics> findByTrendDirection(String trendDirection);

    List<Analytics> findByGrowthRateGreaterThan(Double minGrowthRate);

    List<Analytics> findByGrowthRateBetween(Double minRate, Double maxRate);

    // Statistics queries
    @Query("SELECT COUNT(a) FROM Analytics a WHERE a.poll = :poll")
    long countByPoll(@Param("poll") Poll poll);

    @Query("SELECT COUNT(a) FROM Analytics a WHERE a.analyticsDate = :date")
    long countByAnalyticsDate(@Param("date") LocalDate date);

    @Query("SELECT SUM(a.totalVotes) FROM Analytics a WHERE a.analyticsDate = :date")
    Long getTotalVotesForDate(@Param("date") LocalDate date);

    @Query("SELECT AVG(a.engagementScore) FROM Analytics a WHERE a.analyticsDate >= :fromDate")
    Double getAverageEngagementScore(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT AVG(a.participationRate) FROM Analytics a WHERE a.region = :region AND a.analyticsDate >= :fromDate")
    Double getAverageParticipationRateByRegion(@Param("region") String region, @Param("fromDate") LocalDate fromDate);

    // Aggregation queries
    @Query("SELECT a.region, COUNT(a) FROM Analytics a WHERE a.region IS NOT NULL GROUP BY a.region")
    List<Object[]> countAnalyticsByRegion();

    @Query("SELECT a.topChoiceName, COUNT(a) FROM Analytics a WHERE a.topChoiceName IS NOT NULL GROUP BY a.topChoiceName ORDER BY COUNT(a) DESC")
    List<Object[]> countTopChoiceFrequency();

    @Query("SELECT a.trendDirection, COUNT(a) FROM Analytics a WHERE a.trendDirection IS NOT NULL GROUP BY a.trendDirection")
    List<Object[]> countByTrendDirection();

    @Query("SELECT DATE(a.lastCalculatedAt), COUNT(a) FROM Analytics a GROUP BY DATE(a.lastCalculatedAt) ORDER BY DATE(a.lastCalculatedAt) DESC")
    List<Object[]> getCalculationTimeline();

    // Update queries
    @Modifying
    @Query("UPDATE Analytics a SET a.isFinal = true, a.lastCalculatedAt = :calculatedAt, a.nextCalculationAt = null WHERE a.id = :analyticsId")
    int markAsFinal(@Param("analyticsId") Long analyticsId, @Param("calculatedAt") LocalDateTime calculatedAt);

    @Modifying
    @Query("UPDATE Analytics a SET a.nextCalculationAt = :nextCalculation WHERE a.id = :analyticsId")
    int scheduleNextCalculation(@Param("analyticsId") Long analyticsId, @Param("nextCalculation") LocalDateTime nextCalculation);

    @Modifying
    @Query("UPDATE Analytics a SET a.engagementScore = :score WHERE a.id = :analyticsId")
    int updateEngagementScore(@Param("analyticsId") Long analyticsId, @Param("score") Double score);

    @Modifying
    @Query("UPDATE Analytics a SET a.insights = :insights, a.recommendations = :recommendations WHERE a.id = :analyticsId")
    int updateInsightsAndRecommendations(@Param("analyticsId") Long analyticsId,
                                         @Param("insights") String insights,
                                         @Param("recommendations") String recommendations);

    // Complex queries
    @Query("SELECT a FROM Analytics a WHERE a.poll.id IN :pollIds AND a.analyticsDate BETWEEN :startDate AND :endDate ORDER BY a.analyticsDate DESC")
    List<Analytics> findAnalyticsForPollsInDateRange(@Param("pollIds") List<Long> pollIds,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM Analytics a WHERE a.totalVotes > (SELECT AVG(a2.totalVotes) FROM Analytics a2 WHERE a2.region = a.region)")
    List<Analytics> findAboveAverageAnalyticsByRegion();

    @Query("SELECT a.region, AVG(a.engagementScore) FROM Analytics a WHERE a.analyticsDate >= :fromDate GROUP BY a.region ORDER BY AVG(a.engagementScore) DESC")
    List<Object[]> getEngagementScoreByRegion(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT a FROM Analytics a WHERE a.expertVotesCount > a.normalVotesCount AND a.analyticsDate >= :fromDate")
    List<Analytics> findExpertDominatedAnalytics(@Param("fromDate") LocalDate fromDate);

    @Query("SELECT a.poll.id, MAX(a.totalVotes), MAX(a.engagementScore) FROM Analytics a GROUP BY a.poll.id")
    List<Object[]> getPollPerformanceMetrics();

    // Time series queries
    @Query("SELECT a.analyticsDate, SUM(a.totalVotes) FROM Analytics a WHERE a.analyticsDate BETWEEN :startDate AND :endDate GROUP BY a.analyticsDate ORDER BY a.analyticsDate")
    List<Object[]> getVoteTimeSeries(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT a.analyticsDate, AVG(a.engagementScore) FROM Analytics a WHERE a.region = :region AND a.analyticsDate BETWEEN :startDate AND :endDate GROUP BY a.analyticsDate ORDER BY a.analyticsDate")
    List<Object[]> getEngagementTimeSeries(@Param("region") String region, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Comparative queries
    @Query("SELECT a1 FROM Analytics a1 WHERE a1.analyticsDate = :date1 AND EXISTS (SELECT a2 FROM Analytics a2 WHERE a2.poll = a1.poll AND a2.analyticsDate = :date2)")
    List<Analytics> findComparableAnalytics(@Param("date1") LocalDate date1, @Param("date2") LocalDate date2);

    // Pagination
    Page<Analytics> findByPoll(Poll poll, Pageable pageable);

    Page<Analytics> findByRegion(String region, Pageable pageable);

    Page<Analytics> findByAnalyticsDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);
}
