package com.farmerpoll.enums;

public enum NotificationPriority {
    LOW("Low", "Low priority notification", 1, "🟢"),
    NORMAL("Normal", "Normal priority notification", 2, "🟡"),
    HIGH("High", "High priority notification", 3, "🟠"),
    CRITICAL("Critical", "Critical priority notification", 4, "🔴");

    private final String displayName;
    private final String description;
    private final int level;
    private final String colorIndicator;

    NotificationPriority(String displayName, String description, int level, String colorIndicator) {
        this.displayName = displayName;
        this.description = description;
        this.level = level;
        this.colorIndicator = colorIndicator;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getLevel() {
        return level;
    }

    public String getColorIndicator() {
        return colorIndicator;
    }

    public String getDisplayNameWithIndicator() {
        return colorIndicator + " " + displayName;
    }

    public boolean requiresImmediateAttention() {
        return this == HIGH || this == CRITICAL;
    }

    public boolean shouldSendPushNotification() {
        return this == HIGH || this == CRITICAL;
    }

    public boolean shouldSendEmail() {
        return this == NORMAL || this == HIGH || this == CRITICAL;
    }

    public boolean shouldSendSms() {
        return this == CRITICAL;
    }

    public int getExpiryHours() {
        switch (this) {
            case CRITICAL: return 1;
            case HIGH: return 6;
            case NORMAL: return 24;
            case LOW: return 72;
            default: return 24;
        }
    }

    public static NotificationPriority fromLevel(int level) {
        for (NotificationPriority p : values()) {
            if (p.level == level) {
                return p;
            }
        }
        return NORMAL;
    }

    public static NotificationPriority fromString(String priority) {
        for (NotificationPriority p : NotificationPriority.values()) {
            if (p.name().equalsIgnoreCase(priority)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown notification priority: " + priority);
    }
}
