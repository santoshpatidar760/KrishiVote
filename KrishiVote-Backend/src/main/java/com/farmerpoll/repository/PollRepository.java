package com.farmerpoll.repository;

import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.User;
import com.farmerpoll.enums.PollStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PollRepository extends JpaRepository<Poll, Long>, JpaSpecificationExecutor<Poll> {

    // Basic finder methods
    List<Poll> findByCreatedBy(User createdBy);

    Page<Poll> findByCreatedBy(User createdBy, Pageable pageable);

    List<Poll> findByCreatedById(Long createdById);

    // Status-based queries
    List<Poll> findByStatus(PollStatus status);

    Page<Poll> findByStatus(PollStatus status, Pageable pageable);

    List<Poll> findByStatusIn(List<PollStatus> statuses);

    long countByStatus(PollStatus status);

    // Public/Private polls
    List<Poll> findByIsPublicTrue();

    List<Poll> findByIsPublicFalse();

    Page<Poll> findByIsPublic(Boolean isPublic, Pageable pageable);

    List<Poll> findByIsPublicTrueAndStatus(PollStatus status);

    // Featured polls
    List<Poll> findByIsFeaturedTrue();

    List<Poll> findByIsFeaturedTrueAndIsPublicTrueAndStatus(PollStatus status);

    // Date-based queries
    List<Poll> findByStartDateAfter(LocalDateTime startDate);

    List<Poll> findByEndDateBefore(LocalDateTime endDate);

    List<Poll> findByStartDateBeforeAndEndDateAfter(LocalDateTime currentTime1, LocalDateTime currentTime2);

    @Query("SELECT p FROM Poll p WHERE p.startDate <= :now AND p.endDate >= :now AND p.status = 'ACTIVE'")
    List<Poll> findActivePolls(@Param("now") LocalDateTime now);

    @Query("SELECT p FROM Poll p WHERE p.endDate < :now AND p.status = 'ACTIVE'")
    List<Poll> findExpiredActivePolls(@Param("now") LocalDateTime now);

    // Region-based queries
    List<Poll> findByRegion(String region);

    List<Poll> findByRegionAndStatus(String region, PollStatus status);

    @Query("SELECT p FROM Poll p WHERE LOWER(p.region) LIKE LOWER(CONCAT('%', :region, '%'))")
    List<Poll> findByRegionContaining(@Param("region") String region);

    // Category-based queries
    List<Poll> findByCategory(String category);

    List<Poll> findByCategoryAndStatus(String category, PollStatus status);

    // Vote count queries
    List<Poll> findByTotalVotesGreaterThan(Long minVotes);

    List<Poll> findByTotalVotesBetween(Long minVotes, Long maxVotes);

    @Query("SELECT p FROM Poll p WHERE p.totalVotes >= p.minimumVotesRequired")
    List<Poll> findPollsWithSufficientVotes();

    // Search queries
    @Query("SELECT p FROM Poll p WHERE " +
            "LOWER(p.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(p.question) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Poll> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    // Recent polls
    @Query("SELECT p FROM Poll p WHERE p.isPublic = true AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    List<Poll> findRecentPublicPolls(Pageable pageable);

    @Query("SELECT p FROM Poll p WHERE p.createdAt >= :fromDate ORDER BY p.createdAt DESC")
    List<Poll> findRecentPolls(@Param("fromDate") LocalDateTime fromDate);

    // Popular polls
    @Query("SELECT p FROM Poll p WHERE p.isPublic = true AND p.status IN ('ACTIVE', 'CLOSED') ORDER BY p.totalVotes DESC")
    List<Poll> findMostPopularPolls(Pageable pageable);

    @Query("SELECT p FROM Poll p WHERE p.priorityScore > :minScore ORDER BY p.priorityScore DESC")
    List<Poll> findHighPriorityPolls(@Param("minScore") Integer minScore);

    // Statistics queries
    @Query("SELECT COUNT(p) FROM Poll p WHERE p.createdAt >= :startDate")
    long countPollsCreatedFromDate(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT p.status, COUNT(p) FROM Poll p GROUP BY p.status")
    List<Object[]> countPollsByStatus();

    @Query("SELECT p.region, COUNT(p) FROM Poll p WHERE p.region IS NOT NULL GROUP BY p.region")
    List<Object[]> countPollsByRegion();

    @Query("SELECT p.category, COUNT(p) FROM Poll p WHERE p.category IS NOT NULL GROUP BY p.category")
    List<Object[]> countPollsByCategory();

    @Query("SELECT AVG(p.totalVotes) FROM Poll p WHERE p.status = 'CLOSED'")
    Double getAverageVotesPerPoll();

    @Query("SELECT SUM(p.totalVotes) FROM Poll p")
    Long getTotalVotesAcrossAllPolls();

    // Update queries
    @Modifying
    @Query("UPDATE Poll p SET p.status = :status WHERE p.id = :pollId")
    int updatePollStatus(@Param("pollId") Long pollId, @Param("status") PollStatus status);

    @Modifying
    @Query("UPDATE Poll p SET p.totalVotes = p.totalVotes + :increment WHERE p.id = :pollId")
    int incrementTotalVotes(@Param("pollId") Long pollId, @Param("increment") Long increment);

    @Modifying
    @Query("UPDATE Poll p SET p.notificationSent = true WHERE p.id = :pollId")
    int markNotificationSent(@Param("pollId") Long pollId);

    @Modifying
    @Query("UPDATE Poll p SET p.priorityScore = :score WHERE p.id = :pollId")
    int updatePriorityScore(@Param("pollId") Long pollId, @Param("score") Integer score);

    // Complex queries
    @Query("SELECT p FROM Poll p LEFT JOIN p.votes v GROUP BY p HAVING COUNT(v) >= :minVotes")
    List<Poll> findPollsWithMinimumVotes(@Param("minVotes") Long minVotes);

    @Query("SELECT p FROM Poll p WHERE p.id NOT IN (SELECT DISTINCT v.poll.id FROM Vote v WHERE v.farmer.id = :farmerId)")
    List<Poll> findPollsNotVotedByFarmer(@Param("farmerId") Long farmerId);

    @Query("SELECT p FROM Poll p WHERE p.createdBy.id = :userId AND p.status IN ('ACTIVE', 'CLOSED') ORDER BY p.totalVotes DESC")
    List<Poll> findUserPollsByPopularity(@Param("userId") Long userId);

    @Query("SELECT p FROM Poll p WHERE FUNCTION('DATEDIFF', p.endDate, CURRENT_TIMESTAMP) <= :days AND p.status = 'ACTIVE'")
    List<Poll> findPollsEndingSoon(@Param("days") Integer days);
}
