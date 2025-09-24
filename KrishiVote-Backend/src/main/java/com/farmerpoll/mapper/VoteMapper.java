package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.poll.VoteRequest;
import com.farmerpoll.dto.response.poll.VoteResponse;
import com.farmerpoll.entity.Vote;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.Farmer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VoteMapper {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PollMapper pollMapper;

    /**
     * Convert Vote entity to VoteResponse DTO
     */
    public VoteResponse toVoteResponse(Vote vote) {
        if (vote == null) {
            return null;
        }

        VoteResponse response = new VoteResponse();
        response.setId(vote.getId());
        response.setPollId(vote.getPoll().getId());
        response.setPollTitle(vote.getPoll().getTitle());
        response.setPollOptionId(vote.getPollOption().getId());
        response.setSelectedOption(vote.getPollOption().getOptionText());
        response.setFarmerId(vote.getFarmer().getId());
        response.setFarmerName(vote.getFarmer().getUser().getFullName());
        response.setWeight(vote.getWeight());
        response.setConfidenceLevel(vote.getConfidenceLevel());
        response.setReason(vote.getReason());
        response.setIsAnonymous(vote.getIsAnonymous());
        response.setIpAddress(vote.getIpAddress());
        response.setLocation(vote.getLocation());
        response.setDeviceType(vote.getDeviceType());
        response.setIsActive(vote.getIsActive());
        response.setTimestamp(vote.getTimestamp());

        return response;
    }

    /**
     * Convert VoteRequest to Vote entity
     */
    public Vote toVote(VoteRequest request, Poll poll, PollOption pollOption, Farmer farmer) {
        if (request == null || poll == null || pollOption == null || farmer == null) {
            return null;
        }

        Vote vote = new Vote();
        vote.setPoll(poll);
        vote.setPollOption(pollOption);
        vote.setFarmer(farmer);
        vote.setWeight(request.getWeight() != null ? request.getWeight() : java.math.BigDecimal.ONE);
        vote.setConfidenceLevel(request.getConfidenceLevel() != null ?
                request.getConfidenceLevel() : com.farmerpoll.enums.ConfidenceLevel.MEDIUM);
        vote.setReason(request.getReason());
        vote.setIsAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false);
        vote.setIpAddress(request.getLocation());
        vote.setLocation(request.getLocation());
        vote.setDeviceType(request.getDeviceType());
        vote.setIsActive(true);

        return vote;
    }

    /**
     * Update Vote entity from VoteRequest
     */
    public void updateVoteFromRequest(Vote vote, VoteRequest request, PollOption newPollOption) {
        if (vote == null || request == null) {
            return;
        }

        if (newPollOption != null) {
            vote.setPollOption(newPollOption);
        }
        if (request.getWeight() != null) {
            vote.setWeight(request.getWeight());
        }
        if (request.getConfidenceLevel() != null) {
            vote.setConfidenceLevel(request.getConfidenceLevel());
        }
        if (request.getReason() != null) {
            vote.setReason(request.getReason());
        }
        if (request.getIsAnonymous() != null) {
            vote.setIsAnonymous(request.getIsAnonymous());
        }
    }

    /**
     * Convert list of Vote entities to list of VoteResponse DTOs
     */
    public List<VoteResponse> toVoteResponseList(List<Vote> votes) {
        if (votes == null) {
            return null;
        }

        return votes.stream()
                .map(this::toVoteResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert Vote entity to Anonymous VoteResponse (without farmer details)
     */
    public VoteResponse toAnonymousVoteResponse(Vote vote) {
        if (vote == null) {
            return null;
        }

        VoteResponse response = new VoteResponse();
        response.setId(vote.getId());
        response.setPollId(vote.getPoll().getId());
        response.setPollTitle(vote.getPoll().getTitle());
        response.setPollOptionId(vote.getPollOption().getId());
        response.setSelectedOption(vote.getPollOption().getOptionText());
        response.setWeight(vote.getWeight());
        response.setConfidenceLevel(vote.getConfidenceLevel());
        response.setReason(vote.getReason());
        response.setIsAnonymous(true);
        response.setLocation(vote.getLocation());
        response.setDeviceType(vote.getDeviceType());
        response.setIsActive(vote.getIsActive());
        response.setTimestamp(vote.getTimestamp());

        // Hide farmer details for anonymous votes
        response.setFarmerId(null);
        response.setFarmerName("Anonymous");

        return response;
    }
}
