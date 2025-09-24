package com.farmerpoll.enums;

public enum PollStatus {
    DRAFT("Draft", "Poll is being created and not yet published"),
    ACTIVE("Active", "Poll is live and accepting votes"),
    PAUSED("Paused", "Poll is temporarily paused"),
    CLOSED("Closed", "Poll has ended and no longer accepting votes"),
    CANCELLED("Cancelled", "Poll was cancelled before completion"),
    ARCHIVED("Archived", "Poll results are archived"),
    UNDER_REVIEW("Under Review", "Poll is under moderation review");

    private final String displayName;
    private final String description;

    PollStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isVotingAllowed() {
        return this == ACTIVE;
    }

    public boolean isEditable() {
        return this == DRAFT || this == UNDER_REVIEW;
    }

    public boolean isFinalized() {
        return this == CLOSED || this == CANCELLED || this == ARCHIVED;
    }

    public boolean canBeActivated() {
        return this == DRAFT || this == PAUSED || this == UNDER_REVIEW;
    }

    public static PollStatus fromString(String status) {
        for (PollStatus s : PollStatus.values()) {
            if (s.name().equalsIgnoreCase(status)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown poll status: " + status);
    }
}
