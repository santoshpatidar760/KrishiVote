package com.farmerpoll.repository;

import com.farmerpoll.entity.Crop;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PollOptionRepository extends JpaRepository<PollOption, Long> {

    // Basic finder methods
    List<PollOption> findByPoll(Poll poll);

    List<PollOption> findByPollId(Long pollId);

    List<PollOption> findByPollOrderByDisplayOrderAsc(Poll poll);

    List<PollOption> findByPollIdOrderByDisplayOrderAsc(Long pollId);

    Optional<PollOption> findByPollAndDisplayOrder(Poll poll, Integer displayOrder);

    // Crop-based queries
    List<PollOption> findByCrop(Crop crop);

    List<PollOption> findByCropId(Long cropId);

    Optional<PollOption> findByPollAndCrop(Poll poll, Crop crop);

    boolean existsByPollAndCrop(Poll poll, Crop crop);

    // Active/Inactive queries
    List<PollOption> findByIsActiveTrue();

    List<PollOption> findByPollAndIsActiveTrue(Poll poll);

    List<PollOption> findByPollIdAndIsActiveTrue(Long pollId);

    // Vote count queries
    List<PollOption> findByVoteCountGreaterThan(Long minVotes);

    List<PollOption> findByPollAndVoteCountGreaterThan(Poll poll, Long minVotes);

    @Query("SELECT po FROM PollOption po WHERE po.poll = :poll ORDER BY po.voteCount DESC")
    List<PollOption> findByPollOrderByVoteCountDesc(@Param("poll") Poll poll);

    @Query("SELECT po FROM PollOption po WHERE po.poll.id = :pollId ORDER BY po.voteCount DESC")
    List<PollOption> findByPollIdOrderByVoteCountDesc(@Param("pollId") Long pollId);

    // Percentage queries
    List<PollOption> findByPercentageGreaterThan(Double minPercentage);

    @Query("SELECT po FROM PollOption po WHERE po.poll = :poll ORDER BY po.percentage DESC")
    List<PollOption> findByPollOrderByPercentageDesc(@Param("poll") Poll poll);

    // Search queries
    @Query("SELECT po FROM PollOption po WHERE " +
            "LOWER(po.optionText) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(po.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<PollOption> findBySearchTerm(@Param("searchTerm") String searchTerm);

    @Query("SELECT po FROM PollOption po WHERE po.poll = :poll AND " +
            "LOWER(po.optionText) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<PollOption> findByPollAndSearchTerm(@Param("poll") Poll poll, @Param("searchTerm") String searchTerm);

    // Statistics queries
    @Query("SELECT COUNT(po) FROM PollOption po WHERE po.poll = :poll")
    long countByPoll(@Param("poll") Poll poll);

    @Query("SELECT COUNT(po) FROM PollOption po WHERE po.poll.id = :pollId")
    long countByPollId(@Param("pollId") Long pollId);

    @Query("SELECT SUM(po.voteCount) FROM PollOption po WHERE po.poll = :poll")
    Long getTotalVotesForPoll(@Param("poll") Poll poll);

    @Query("SELECT MAX(po.voteCount) FROM PollOption po WHERE po.poll = :poll")
    Long getMaxVotesForPoll(@Param("poll") Poll poll);

    @Query("SELECT AVG(po.voteCount) FROM PollOption po WHERE po.poll = :poll")
    Double getAverageVotesForPoll(@Param("poll") Poll poll);

    // Winner/Leading option queries
    @Query("SELECT po FROM PollOption po WHERE po.poll = :poll AND po.voteCount = " +
            "(SELECT MAX(po2.voteCount) FROM PollOption po2 WHERE po2.poll = :poll)")
    List<PollOption> findWinningOptions(@Param("poll") Poll poll);

    @Query("SELECT po FROM PollOption po WHERE po.poll.id = :pollId AND po.voteCount = " +
            "(SELECT MAX(po2.voteCount) FROM PollOption po2 WHERE po2.poll.id = :pollId)")
    List<PollOption> findWinningOptionsByPollId(@Param("pollId") Long pollId);

    // Update queries
    @Modifying
    @Query("UPDATE PollOption po SET po.voteCount = po.voteCount + :increment WHERE po.id = :optionId")
    int incrementVoteCount(@Param("optionId") Long optionId, @Param("increment") Long increment);

    @Modifying
    @Query("UPDATE PollOption po SET po.voteCount = po.voteCount - :decrement WHERE po.id = :optionId AND po.voteCount >= :decrement")
    int decrementVoteCount(@Param("optionId") Long optionId, @Param("decrement") Long decrement);

    @Modifying
    @Query("UPDATE PollOption po SET po.percentage = :percentage WHERE po.id = :optionId")
    int updatePercentage(@Param("optionId") Long optionId, @Param("percentage") Double percentage);

    @Modifying
    @Query("UPDATE PollOption po SET po.isActive = :isActive WHERE po.id = :optionId")
    int updateActiveStatus(@Param("optionId") Long optionId, @Param("isActive") Boolean isActive);

    @Modifying
    @Query("UPDATE PollOption po SET po.displayOrder = :displayOrder WHERE po.id = :optionId")
    int updateDisplayOrder(@Param("optionId") Long optionId, @Param("displayOrder") Integer displayOrder);

    // Bulk operations
    @Modifying
    @Query("UPDATE PollOption po SET po.percentage = " +
            "(po.voteCount * 100.0 / :totalVotes) WHERE po.poll = :poll")
    int recalculatePercentagesForPoll(@Param("poll") Poll poll, @Param("totalVotes") Long totalVotes);

    @Modifying
    @Query("DELETE FROM PollOption po WHERE po.poll = :poll")
    int deleteAllByPoll(@Param("poll") Poll poll);

    // Complex queries
    @Query("SELECT po FROM PollOption po WHERE po.crop.id IN " +
            "(SELECT c.id FROM Crop c WHERE c.category = :category) AND po.poll = :poll")
    List<PollOption> findByCropCategoryAndPoll(@Param("category") com.farmerpoll.enums.CropCategory category, @Param("poll") Poll poll);

    @Query("SELECT po FROM PollOption po LEFT JOIN po.votes v GROUP BY po HAVING COUNT(v) >= :minVotes")
    List<PollOption> findOptionsWithMinimumVotes(@Param("minVotes") Long minVotes);

    @Query("SELECT po FROM PollOption po WHERE po.poll.status = 'ACTIVE' AND po.isActive = true ORDER BY po.voteCount DESC")
    List<PollOption> findTopPerformingOptionsInActivePolls();

    @Query("SELECT po.crop, COUNT(po) as optionCount FROM PollOption po GROUP BY po.crop ORDER BY optionCount DESC")
    List<Object[]> findMostPolledCrops();
}
