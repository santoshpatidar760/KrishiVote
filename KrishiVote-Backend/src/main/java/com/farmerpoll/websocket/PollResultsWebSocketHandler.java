package com.farmerpoll.websocket;

import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.enums.PollStatus;
import com.farmerpoll.service.interfaces.PollService;
import com.farmerpoll.service.interfaces.VotingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PollResultsWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(PollResultsWebSocketHandler.class);

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    @Autowired
    private PollService pollService;

    @Autowired
    private VotingService votingService;

    @Autowired
    private WebSocketEventListener webSocketEventListener;

    // Cache for poll subscribers count
    private final Map<Long, Integer> pollSubscribersCount = new ConcurrentHashMap<>();

    /**
     * Send real-time poll results update
     */
    public void sendPollResultsUpdate(Long pollId) {
        try {
            // Get poll details
            var poll = pollService.getPollById(pollId);
            if (poll == null) {
                logger.warn("Poll not found for ID: {}", pollId);
                return;
            }

            // Create results payload
            Map<String, Object> resultsUpdate = createPollResultsPayload(poll);

            // Send to poll results subscribers
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/results", resultsUpdate);

            logger.debug("Sent poll results update for poll {}: {} votes", pollId, poll.getTotalVotes());

        } catch (Exception e) {
            logger.error("Error sending poll results update for poll {}: {}", pollId, e.getMessage(), e);
        }
    }

    /**
     * Send live vote update when a new vote is cast
     */
    public void sendLiveVoteUpdate(Long pollId, Long optionId, String voterName, boolean isAnonymous) {
        try {
            Map<String, Object> voteUpdate = new HashMap<>();
            voteUpdate.put("pollId", pollId);
            voteUpdate.put("optionId", optionId);
            voteUpdate.put("voterName", isAnonymous ? "Anonymous" : voterName);
            voteUpdate.put("isAnonymous", isAnonymous);
            voteUpdate.put("timestamp", LocalDateTime.now());
            voteUpdate.put("type", "NEW_VOTE");

            // Send to poll live updates
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/live", voteUpdate);

            // Also update the results
            sendPollResultsUpdate(pollId);

            logger.debug("Sent live vote update for poll {} option {}", pollId, optionId);

        } catch (Exception e) {
            logger.error("Error sending live vote update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send vote change notification
     */
    public void sendVoteChangeUpdate(Long pollId, Long oldOptionId, Long newOptionId, String voterName, boolean isAnonymous) {
        try {
            Map<String, Object> voteChangeUpdate = new HashMap<>();
            voteChangeUpdate.put("pollId", pollId);
            voteChangeUpdate.put("oldOptionId", oldOptionId);
            voteChangeUpdate.put("newOptionId", newOptionId);
            voteChangeUpdate.put("voterName", isAnonymous ? "Anonymous" : voterName);
            voteChangeUpdate.put("isAnonymous", isAnonymous);
            voteChangeUpdate.put("timestamp", LocalDateTime.now());
            voteChangeUpdate.put("type", "VOTE_CHANGED");

            // Send to poll live updates
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/live", voteChangeUpdate);

            // Also update the results
            sendPollResultsUpdate(pollId);

            logger.debug("Sent vote change update for poll {} from option {} to {}", pollId, oldOptionId, newOptionId);

        } catch (Exception e) {
            logger.error("Error sending vote change update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send poll status change notification
     */
    public void sendPollStatusUpdate(Long pollId, PollStatus oldStatus, PollStatus newStatus) {
        try {
            Map<String, Object> statusUpdate = new HashMap<>();
            statusUpdate.put("pollId", pollId);
            statusUpdate.put("oldStatus", oldStatus.name());
            statusUpdate.put("newStatus", newStatus.name());
            statusUpdate.put("timestamp", LocalDateTime.now());
            statusUpdate.put("type", "STATUS_CHANGED");

            // Send to poll subscribers
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/status", statusUpdate);

            // Send to general poll updates
            messagingTemplate.convertAndSend("/topic/polls/updates", statusUpdate);

            logger.info("Sent poll status update for poll {}: {} -> {}", pollId, oldStatus, newStatus);

            // If poll is closed, send final results
            if (newStatus == PollStatus.CLOSED) {
                sendFinalPollResults(pollId);
            }

        } catch (Exception e) {
            logger.error("Error sending poll status update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send final poll results when poll closes
     */
    public void sendFinalPollResults(Long pollId) {
        try {
            var poll = pollService.getPollById(pollId);
            if (poll == null) {
                return;
            }

            Map<String, Object> finalResults = createPollResultsPayload(poll);
            finalResults.put("type", "FINAL_RESULTS");
            finalResults.put("isFinal", true);

            // Send to poll results subscribers
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/final-results", finalResults);

            // Send to general polls topic
            messagingTemplate.convertAndSend("/topic/polls/closed", finalResults);

            logger.info("Sent final poll results for poll {}: {} total votes", pollId, poll.getTotalVotes());

        } catch (Exception e) {
            logger.error("Error sending final poll results: {}", e.getMessage(), e);
        }
    }

    /**
     * Send poll participation statistics
     */
    public void sendPollParticipationUpdate(Long pollId, int participantCount, int targetParticipants) {
        try {
            Map<String, Object> participationUpdate = new HashMap<>();
            participationUpdate.put("pollId", pollId);
            participationUpdate.put("participantCount", participantCount);
            participationUpdate.put("targetParticipants", targetParticipants);
            participationUpdate.put("participationRate", calculateParticipationRate(participantCount, targetParticipants));
            participationUpdate.put("timestamp", LocalDateTime.now());
            participationUpdate.put("type", "PARTICIPATION_UPDATE");

            // Send to poll statistics subscribers
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/participation", participationUpdate);

            logger.debug("Sent participation update for poll {}: {}/{} participants",
                    pollId, participantCount, targetParticipants);

        } catch (Exception e) {
            logger.error("Error sending participation update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send trending polls update
     */
    public void sendTrendingPollsUpdate() {
        try {
            List<Object> trendingPolls = pollService.getTrendingPolls(10);

            Map<String, Object> trendingUpdate = new HashMap<>();
            trendingUpdate.put("polls", trendingPolls);
            trendingUpdate.put("timestamp", LocalDateTime.now());
            trendingUpdate.put("type", "TRENDING_POLLS");

            // Send to trending polls topic
            messagingTemplate.convertAndSend("/topic/polls/trending", trendingUpdate);

            logger.debug("Sent trending polls update with {} polls", trendingPolls.size());

        } catch (Exception e) {
            logger.error("Error sending trending polls update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send poll analytics update
     */
    public void sendPollAnalyticsUpdate(Long pollId) {
        try {
            Object analytics = pollService.getPollAnalytics(pollId);

            Map<String, Object> analyticsUpdate = new HashMap<>();
            analyticsUpdate.put("pollId", pollId);
            analyticsUpdate.put("analytics", analytics);
            analyticsUpdate.put("timestamp", LocalDateTime.now());
            analyticsUpdate.put("type", "ANALYTICS_UPDATE");

            // Send to poll analytics subscribers
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/analytics", analyticsUpdate);

            logger.debug("Sent analytics update for poll {}", pollId);

        } catch (Exception e) {
            logger.error("Error sending poll analytics update: {}", e.getMessage(), e);
        }
    }

    /**
     * Send user joined poll notification
     */
    public void sendUserJoinedPoll(Long pollId, Long userId, String username) {
        try {
            Map<String, Object> userJoined = new HashMap<>();
            userJoined.put("pollId", pollId);
            userJoined.put("userId", userId);
            userJoined.put("username", username);
            userJoined.put("timestamp", LocalDateTime.now());
            userJoined.put("type", "USER_JOINED");

            // Send to poll users topic
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/users", userJoined);

            // Update subscribers count
            pollSubscribersCount.merge(pollId, 1, Integer::sum);

            logger.debug("User {} joined poll {}", username, pollId);

        } catch (Exception e) {
            logger.error("Error sending user joined notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Send user left poll notification
     */
    public void sendUserLeftPoll(Long pollId, Long userId, String username) {
        try {
            Map<String, Object> userLeft = new HashMap<>();
            userLeft.put("pollId", pollId);
            userLeft.put("userId", userId);
            userLeft.put("username", username);
            userLeft.put("timestamp", LocalDateTime.now());
            userLeft.put("type", "USER_LEFT");

            // Send to poll users topic
            messagingTemplate.convertAndSend("/topic/polls/" + pollId + "/users", userLeft);

            // Update subscribers count
            pollSubscribersCount.merge(pollId, -1, (oldVal, delta) -> Math.max(0, oldVal + delta));

            logger.debug("User {} left poll {}", username, pollId);

        } catch (Exception e) {
            logger.error("Error sending user left notification: {}", e.getMessage(), e);
        }
    }

    /**
     * Scheduled task to send periodic poll updates
     */
    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Async("websocketExecutor")
    public CompletableFuture<Void> sendPeriodicPollUpdates() {
        return CompletableFuture.runAsync(() -> {
            try {
                // Get all active polls
                var activePolls = pollService.getActivePolls(org.springframework.data.domain.PageRequest.of(0, 100));

                for (var poll : activePolls.getData()) {
                    // Send updates only if there are subscribers
                    if (pollSubscribersCount.getOrDefault(poll.getId(), 0) > 0) {
                        sendPollResultsUpdate(poll.getId());
                    }
                }

                // Update trending polls every 30 seconds
                sendTrendingPollsUpdate();

            } catch (Exception e) {
                logger.error("Error in periodic poll updates: {}", e.getMessage(), e);
            }
        });
    }

    /**
     * Create poll results payload
     */
    private Map<String, Object> createPollResultsPayload(Object pollData) {
        Map<String, Object> results = new HashMap<>();

        try {
            // This would be implemented based on your actual poll data structure
            // For now, creating a basic structure

            results.put("timestamp", LocalDateTime.now());
            results.put("type", "RESULTS_UPDATE");

            // Add poll data
            if (pollData instanceof Map) {
                results.putAll((Map<String, Object>) pollData);
            }

            // Add real-time statistics
            results.put("liveViewers", webSocketEventListener.getActiveConnectionsCount());
            results.put("lastUpdated", LocalDateTime.now());

        } catch (Exception e) {
            logger.error("Error creating poll results payload: {}", e.getMessage(), e);
        }

        return results;
    }

    /**
     * Calculate participation rate
     */
    private double calculateParticipationRate(int participantCount, int targetParticipants) {
        if (targetParticipants <= 0) {
            return 0.0;
        }
        return (participantCount * 100.0) / targetParticipants;
    }

    /**
     * Get poll subscribers count
     */
    public int getPollSubscribersCount(Long pollId) {
        return pollSubscribersCount.getOrDefault(pollId, 0);
    }

    /**
     * Clear poll subscribers count
     */
    public void clearPollSubscribersCount(Long pollId) {
        pollSubscribersCount.remove(pollId);
    }

    /**
     * Get all active poll subscriptions
     */
    public Map<Long, Integer> getAllPollSubscriptions() {
        return new HashMap<>(pollSubscribersCount);
    }
}
