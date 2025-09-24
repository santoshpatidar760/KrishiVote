package com.farmerpoll.enums;

public enum FarmerStatus {
    PENDING("Pending", "Farmer registration is pending verification", false, "⏳"),
    UNDER_REVIEW("Under Review", "Documents are being reviewed by admin", false, "🔍"),
    VERIFIED("Verified", "Farmer is verified and can participate in voting", true, "✅"),
    REJECTED("Rejected", "Farmer verification was rejected", false, "❌"),
    SUSPENDED("Suspended", "Farmer account is temporarily suspended", false, "⚠️"),
    BANNED("Banned", "Farmer account is permanently banned", false, "🚫"),
    INACTIVE("Inactive", "Farmer account is inactive", false, "😴"),
    EXPERT("Expert", "Verified expert farmer with enhanced privileges", true, "🏆");

    private final String displayName;
    private final String description;
    private final boolean canVote;
    private final String emoji;

    FarmerStatus(String displayName, String description, boolean canVote, String emoji) {
        this.displayName = displayName;
        this.description = description;
        this.canVote = canVote;
        this.emoji = emoji;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean canVote() {
        return canVote;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public boolean isActive() {
        return this == VERIFIED || this == EXPERT;
    }

    public boolean requiresAction() {
        return this == PENDING || this == UNDER_REVIEW;
    }

    public boolean isFinal() {
        return this == VERIFIED || this == REJECTED || this == BANNED || this == EXPERT;
    }

    public boolean canBeReactivated() {
        return this == SUSPENDED || this == INACTIVE || this == REJECTED;
    }

    public boolean hasEnhancedPrivileges() {
        return this == EXPERT;
    }

    public static FarmerStatus fromString(String status) {
        for (FarmerStatus s : FarmerStatus.values()) {
            if (s.name().equalsIgnoreCase(status)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown farmer status: " + status);
    }
}
