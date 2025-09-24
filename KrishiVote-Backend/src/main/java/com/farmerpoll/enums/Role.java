package com.farmerpoll.enums;

public enum Role {
    USER("User", "Regular platform user with basic access"),
    FARMER("Farmer", "Verified farmer with voting privileges"),
    ADMIN("Admin", "Administrator with full system access"),
    MODERATOR("Moderator", "Moderator with content management access"),
    EXPERT("Expert", "Agricultural expert with enhanced voting weight"),
    GUEST("Guest", "Guest user with limited access");

    private final String displayName;
    private final String description;

    Role(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean hasVotingRights() {
        return this == FARMER || this == EXPERT || this == ADMIN;
    }

    public boolean hasAdminRights() {
        return this == ADMIN || this == MODERATOR;
    }

    public boolean canCreatePolls() {
        return this == ADMIN || this == MODERATOR || this == EXPERT;
    }

    public boolean canModerateContent() {
        return this == ADMIN || this == MODERATOR;
    }

    public static Role fromString(String role) {
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(role)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + role);
    }
}
