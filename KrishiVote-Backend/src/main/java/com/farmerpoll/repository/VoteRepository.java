package com.farmerpoll.repository;

import com.farmerpoll.entity.Farmer;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.enums.VoteWeight;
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
public interface VoteRepository extends JpaRepository<Vote, Long>, JpaSpecificationExecutor<Vote> {

    // Basic finder methods
    List<Vote> findByPoll(Poll poll);

    List<Vote> findByPollId(Long pollId);

    List<Vote> findByFarmer(Farmer farmer);

    List<Vote> findByFarmerId(Long farmerId);

    Optional<Vote> findByPollAndFarmer(Poll poll, Farmer farmer);

    Optional<Vote> findByPollIdAndFarmerId(Long pollId, Long farmerId);

    boolean existsByPollAndFarmer(Poll poll, Farmer farmer);

    boolean existsByPollIdAndFarmerId(Long pollId, Long farmerId);

    // Poll option queries
    List<Vote> findByPollOption(PollOption pollOption);

    List<Vote> findByPollOptionId(Long pollOptionId);

    long countByPollOption(PollOption pollOption);

    long countByPollOptionId(Long pollOptionId);

    // Active votes
    List<Vote> findByIsActiveTrue();

    List<Vote> findByPollAndIsActiveTrue(Poll poll);

    List<Vote> findByFarmerAndIsActiveTrue(Farmer farmer);

    long countByPollAndIsActiveTrue(Poll poll);

    // Anonymous votes
    List<Vote> findByIsAnonymousTrue();

    List<Vote> findByIsAnonymousFalse();

    long countByPollAndIsAnonymousTrue(Poll poll);

    // Vote weight queries
    List<Vote> findByWeight(VoteWeight weight);

    List<Vote> findByPollAndWeight(Poll poll, VoteWeight weight);

    long countByWeight(VoteWeight weight);

    long countByPollAndWeight(Poll poll, VoteWeight weight);

    List<Vote> findByWeightValueGreaterThan(Double minWeight);

    // Time-based queries
    List<Vote> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<Vote> findByTimestampAfter(LocalDateTime afterTime);

    List<Vote> findByPollAndTimestampBetween(Poll poll, LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT v FROM Vote v WHERE v.timestamp >= :fromDate ORDER BY v.timestamp DESC")
    List<Vote> findRecentVotes(@Param("fromDate") LocalDateTime fromDate);

    // Location-based queries
    List<Vote> findByLocation(String location);

    @Query("SELECT v FROM Vote v WHERE LOWER(v.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<Vote> findByLocationContaining(@Param("location") String location);

    // Device/IP queries
    List<Vote> findByIpAddress(String ipAddress);

    List<Vote> findByDeviceType(String deviceType);

    long countByDeviceType(String deviceType);

    // Changed votes
    List<Vote> findByPreviousVoteIdIsNotNull();

    List<Vote> findByChangedAtIsNotNull();

    List<Vote> findByFarmerAndChangedAtIsNotNull(Farmer farmer);

    // Confidence level queries
    List<Vote> findByConfidenceLevelGreaterThan(Integer minConfidence);

    List<Vote> findByConfidenceLevelBetween(Integer minConfidence, Integer maxConfidence);

    @Query("SELECT AVG(v.confidenceLevel) FROM Vote v WHERE v.poll = :poll AND v.confidenceLevel IS NOT NULL")
    Double getAverageConfidenceLevelForPoll(@Param("poll") Poll poll);

    // Statistics queries
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.poll = :poll")
    long countByPoll(@Param("poll") Poll poll);

    @Query("SELECT COUNT(DISTINCT v.farmer) FROM Vote v WHERE v.poll = :poll")
    long countUniqueFarmersByPoll(@Param("poll") Poll poll);

    @Query("SELECT COUNT(v) FROM Vote v WHERE v.farmer = :farmer")
    long countByFarmer(@Param("farmer") Farmer farmer);

    @Query("SELECT COUNT(v) FROM Vote v WHERE v.timestamp >= :fromDate")
    long countVotesFromDate(@Param("fromDate") LocalDateTime fromDate);

    @Query("SELECT v.weight, COUNT(v) FROM Vote v GROUP BY v.weight")
    List<Object[]> countVotesByWeight();

    @Query("SELECT v.deviceType, COUNT(v) FROM Vote v WHERE v.deviceType IS NOT NULL GROUP BY v.deviceType")
    List<Object[]> countVotesByDeviceType();

    // Weighted vote calculations
    @Query("SELECT SUM(v.weightValue) FROM Vote v WHERE v.poll = :poll AND v.isActive = true")
    Double getTotalWeightedVotesForPoll(@Param("poll") Poll poll);

    @Query("SELECT SUM(v.weightValue) FROM Vote v WHERE v.pollOption = :pollOption AND v.isActive = true")
    Double getTotalWeightedVotesForOption(@Param("pollOption") PollOption pollOption);

    @Query("SELECT AVG(v.weightValue) FROM Vote v WHERE v.poll = :poll AND v.isActive = true")
    Double getAverageVoteWeightForPoll(@Param("poll") Poll poll);

    // Update queries
    @Modifying
    @Query("UPDATE Vote v SET v.isActive = :isActive WHERE v.id = :voteId")
    int updateActiveStatus(@Param("voteId") Long voteId, @Param("isActive") Boolean isActive);

    @Modifying
    @Query("UPDATE Vote v SET v.pollOption = :newOption, v.reason = :reason, v.changedAt = :changedAt WHERE v.id = :voteId")
    int changeVote(@Param("voteId") Long voteId, @Param("newOption") PollOption newOption,
                   @Param("reason") String reason, @Param("changedAt") LocalDateTime changedAt);

    // Complex queries
    @Query("SELECT v FROM Vote v WHERE v.poll = :poll AND v.reason IS NOT NULL AND LENGTH(v.reason) > 10")
    List<Vote> findVotesWithDetailedReasons(@Param("poll") Poll poll);

    @Query("SELECT v.pollOption, COUNT(v) FROM Vote v WHERE v.poll = :poll AND v.isActive = true GROUP BY v.pollOption ORDER BY COUNT(v) DESC")
    List<Object[]> getVoteDistributionForPoll(@Param("poll") Poll poll);

    @Query("SELECT v.pollOption, SUM(v.weightValue) FROM Vote v WHERE v.poll = :poll AND v.isActive = true GROUP BY v.pollOption ORDER BY SUM(v.weightValue) DESC")
    List<Object[]> getWeightedVoteDistributionForPoll(@Param("poll") Poll poll);

    @Query("SELECT DATE(v.timestamp), COUNT(v) FROM Vote v WHERE v.poll = :poll GROUP BY DATE(v.timestamp) ORDER BY DATE(v.timestamp)")
    List<Object[]> getVoteTimelineForPoll(@Param("poll") Poll poll);

    @Query("SELECT v FROM Vote v WHERE v.farmer.id IN " +
            "(SELECT f.id FROM Farmer f WHERE f.yearsOfExperience >= :minExperience) AND v.poll = :poll")
    List<Vote> findExperiencedFarmerVotes(@Param("poll") Poll poll, @Param("minExperience") Integer minExperience);

    @Query("SELECT v FROM Vote v WHERE v.poll.id = :pollId AND v.farmer.location LIKE %:region% AND v.isActive = true")
    List<Vote> findRegionalVotes(@Param("pollId") Long pollId, @Param("region") String region);

    // Pagination queries
    Page<Vote> findByPoll(Poll poll, Pageable pageable);

    Page<Vote> findByFarmer(Farmer farmer, Pageable pageable);

    Page<Vote> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
}
