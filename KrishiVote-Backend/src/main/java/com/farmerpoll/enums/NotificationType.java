package com.farmerpoll.enums;

public enum NotificationType {
    POLL_CREATED("Poll Created", "A new poll has been created", "📊", "#2196F3"),
    POLL_STARTED("Poll Started", "A poll has started and is accepting votes", "🗳️", "#4CAF50"),
    POLL_ENDING_SOON("Poll Ending Soon", "A poll will end soon", "⏰", "#FF9800"),
    POLL_ENDED("Poll Ended", "A poll has ended", "🏁", "#9E9E9E"),
    POLL_RESULTS("Poll Results", "Poll results are available", "📈", "#9C27B0"),

    VOTE_CAST("Vote Cast", "Your vote has been recorded", "✅", "#4CAF50"),
    VOTE_CHANGED("Vote Changed", "Your vote has been updated", "🔄", "#2196F3"),

    FARMER_VERIFIED("Farmer Verified", "Your farmer account has been verified", "✅", "#4CAF50"),
    FARMER_REJECTED("Farmer Rejected", "Your farmer verification was rejected", "❌", "#F44336"),

    ACCOUNT_CREATED("Account Created", "Welcome to the platform", "🎉", "#4CAF50"),
    ACCOUNT_VERIFIED("Account Verified", "Your account has been verified", "✅", "#4CAF50"),
    PASSWORD_CHANGED("Password Changed", "Your password has been changed", "🔐", "#FF9800"),

    SYSTEM_MAINTENANCE("System Maintenance", "System maintenance notification", "🔧", "#607D8B"),
    SYSTEM_UPDATE("System Update", "System has been updated", "🆙", "#2196F3"),

    CROP_RECOMMENDATION("Crop Recommendation", "New crop recommendation available", "🌱", "#8BC34A"),
    WEATHER_ALERT("Weather Alert", "Important weather update", "🌤️", "#FF5722"),
    MARKET_UPDATE("Market Update", "Market price update", "💰", "#FFC107"),

    REMINDER("Reminder", "General reminder notification", "🔔", "#9E9E9E"),
    INFO("Information", "General information", "ℹ️", "#2196F3"),
    WARNING("Warning", "Warning notification", "⚠️", "#FF9800"),
    ERROR("Error", "Error notification", "🚨", "#F44336"),
    SUCCESS("Success", "Success notification", "🎉", "#4CAF50");

    private final String displayName;
    private final String description;
    private final String emoji;
    private final String color;

    NotificationType(String displayName, String description, String emoji, String color) {
        this.displayName = displayName;
        this.description = description;
        this.emoji = emoji;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getColor() {
        return color;
    }

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public boolean isPollRelated() {
        return this.name().startsWith("POLL_");
    }

    public boolean isVoteRelated() {
        return this.name().startsWith("VOTE_");
    }

    public boolean isAccountRelated() {
        return this.name().startsWith("ACCOUNT_") || this.name().startsWith("FARMER_");
    }

    public boolean isSystemRelated() {
        return this.name().startsWith("SYSTEM_");
    }

    public boolean isUrgent() {
        return this == ERROR || this == WARNING || this == WEATHER_ALERT;
    }

    public static NotificationType fromString(String type) {
        for (NotificationType t : NotificationType.values()) {
            if (t.name().equalsIgnoreCase(type)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown notification type: " + type);
    }
}
