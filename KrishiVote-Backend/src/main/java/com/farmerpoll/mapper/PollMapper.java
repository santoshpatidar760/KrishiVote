package com.farmerpoll.mapper;

import com.farmerpoll.dto.request.poll.CreatePollRequest;
import com.farmerpoll.dto.request.poll.UpdatePollRequest;
import com.farmerpoll.dto.response.poll.PollResponse;
import com.farmerpoll.dto.response.poll.PollListResponse;
import com.farmerpoll.dto.response.poll.PollOptionResponse;
import com.farmerpoll.entity.Poll;
import com.farmerpoll.entity.PollOption;
import com.farmerpoll.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class PollMapper {

    @Autowired
    private UserMapper userMapper;

    /**
     * Convert Poll entity to PollResponse DTO
     */
    public PollResponse toPollResponse(Poll poll) {
        if (poll == null) {
            return null;
        }

        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setTitle(poll.getTitle());
        response.setDescription(poll.getDescription());
        response.setImageUrl(poll.getImageUrl());
        response.setCategory(poll.getCategory());
        response.setRegion(poll.getRegion());
        response.setTargetAudience(poll.getTargetAudience());
        response.setStatus(poll.getStatus());
        response.setIsFeatured(poll.getIsFeatured());
        response.setAllowMultipleOptions(poll.getAllowMultipleOptions());
        response.setAllowCustomOptions(poll.getAllowCustomOptions());
        response.setRequireReasoning(poll.getRequireReasoning());
        response.setAnonymousVoting(poll.getAnonymousVoting());
        response.setStartDate(poll.getStartDate());
        response.setEndDate(poll.getEndDate());
        response.setTotalVotes(poll.getTotalVotes());
        response.setCreatedBy(userMapper.toUserResponse(poll.getCreatedBy()));
        response.setCreatedAt(poll.getCreatedAt());
        response.setUpdatedAt(poll.getUpdatedAt());

        // Convert poll options
        if (poll.getOptions() != null) {
            List<PollOptionResponse> options = poll.getOptions().stream()
                    .map(this::toPollOptionResponse)
                    .collect(Collectors.toList());
            response.setOptions(options);
        }

        return response;
    }

    /**
     * Convert Poll entity to PollListResponse DTO
     */
    public PollListResponse toPollListResponse(Poll poll) {
        if (poll == null) {
            return null;
        }

        PollListResponse response = new PollListResponse();
        response.setId(poll.getId());
        response.setTitle(poll.getTitle());
        response.setDescription(poll.getDescription());
        response.setImageUrl(poll.getImageUrl());
        response.setCategory(poll.getCategory());
        response.setRegion(poll.getRegion());
        response.setStatus(poll.getStatus());
        response.setIsFeatured(poll.getIsFeatured());
        response.setStartDate(poll.getStartDate());
        response.setEndDate(poll.getEndDate());
        response.setTotalVotes(poll.getTotalVotes());
        response.setCreatedBy(poll.getCreatedBy().getFullName());
        response.setCreatedAt(poll.getCreatedAt());

        return response;
    }

    /**
     * Convert PollOption entity to PollOptionResponse DTO
     */
    public PollOptionResponse toPollOptionResponse(PollOption option) {
        if (option == null) {
            return null;
        }

        PollOptionResponse response = new PollOptionResponse();
        response.setId(option.getId());
        response.setPollId(option.getPoll().getId());
        response.setOptionText(option.getOptionText());
        response.setDescription(option.getDescription());
        response.setImageUrl(option.getImageUrl());
        response.setDisplayOrder(option.getDisplayOrder());
        response.setVoteCount(option.getVoteCount());
        response.setIsActive(option.getIsActive());
        response.setCreatedAt(option.getCreatedAt());
        response.setUpdatedAt(option.getUpdatedAt());

        return response;
    }

    /**
     * Convert CreatePollRequest to Poll entity
     */
    public Poll toPoll(CreatePollRequest request, User createdBy) {
        if (request == null || createdBy == null) {
            return null;
        }

        Poll poll = new Poll();
        poll.setTitle(request.getTitle());
        poll.setDescription(request.getDescription());
        poll.setCategory(request.getCategory());
        poll.setRegion(request.getRegion());
        poll.setTargetAudience(request.getTargetAudience());
        poll.setStatus(com.farmerpoll.enums.PollStatus.DRAFT);
        poll.setIsFeatured(false);
        poll.setAllowMultipleOptions(request.getAllowMultipleOptions() != null ? request.getAllowMultipleOptions() : false);
        poll.setAllowCustomOptions(request.getAllowCustomOptions() != null ? request.getAllowCustomOptions() : false);
        poll.setRequireReasoning(request.getRequireReasoning() != null ? request.getRequireReasoning() : false);
        poll.setAnonymousVoting(request.getAnonymousVoting() != null ? request.getAnonymousVoting() : false);
        poll.setStartDate(request.getStartDate());
        poll.setEndDate(request.getEndDate());
        poll.setTotalVotes(0);
        poll.setCreatedBy(createdBy);

        return poll;
    }

    /**
     * Update Poll entity from UpdatePollRequest
     */
    public void updatePollFromRequest(Poll poll, UpdatePollRequest request) {
        if (poll == null || request == null) {
            return;
        }

        if (request.getTitle() != null) {
            poll.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            poll.setDescription(request.getDescription());
        }
        if (request.getCategory() != null) {
            poll.setCategory(request.getCategory());
        }
        if (request.getRegion() != null) {
            poll.setRegion(request.getRegion());
        }
        if (request.getTargetAudience() != null) {
            poll.setTargetAudience(request.getTargetAudience());
        }
        if (request.getAllowMultipleOptions() != null) {
            poll.setAllowMultipleOptions(request.getAllowMultipleOptions());
        }
        if (request.getAllowCustomOptions() != null) {
            poll.setAllowCustomOptions(request.getAllowCustomOptions());
        }
        if (request.getRequireReasoning() != null) {
            poll.setRequireReasoning(request.getRequireReasoning());
        }
        if (request.getAnonymousVoting() != null) {
            poll.setAnonymousVoting(request.getAnonymousVoting());
        }
        if (request.getStartDate() != null) {
            poll.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            poll.setEndDate(request.getEndDate());
        }
    }

    /**
     * Convert list of Poll entities to list of PollResponse DTOs
     */
    public List<PollResponse> toPollResponseList(List<Poll> polls) {
        if (polls == null) {
            return null;
        }

        return polls.stream()
                .map(this::toPollResponse)
                .collect(Collectors.toList());
    }

    /**
     * Convert list of Poll entities to list of PollListResponse DTOs
     */
    public List<PollListResponse> toPollListResponseList(List<Poll> polls) {
        if (polls == null) {
            return null;
        }

        return polls.stream()
                .map(this::toPollListResponse)
                .collect(Collectors.toList());
    }
}
