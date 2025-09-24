package com.farmerpoll.enums;

public enum WaterRequirement {
    VERY_LOW("Very Low", "Requires minimal water (100-200mm annually)", 150, "🏜️"),
    LOW("Low", "Requires low water (200-400mm annually)", 300, "🌵"),
    MODERATE("Moderate", "Requires moderate water (400-800mm annually)", 600, "💧"),
    HIGH("High", "Requires high water (800-1200mm annually)", 1000, "💦"),
    VERY_HIGH("Very High", "Requires very high water (1200mm+ annually)", 1500, "🌊");

    private final String displayName;
    private final String description;
    private final int averageAnnualMm;
    private final String emoji;

    WaterRequirement(String displayName, String description, int averageAnnualMm, String emoji) {
        this.displayName = displayName;
        this.description = description;
        this.averageAnnualMm = averageAnnualMm;
        this.emoji = emoji;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getAverageAnnualMm() {
        return averageAnnualMm;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public boolean isSuitableForAridRegions() {
        return this == VERY_LOW || this == LOW;
    }

    public boolean requiresIrrigation() {
        return this == HIGH || this == VERY_HIGH;
    }

    public boolean isRainfedSuitable() {
        return this == VERY_LOW || this == LOW || this == MODERATE;
    }

    public static WaterRequirement getByAnnualRainfall(int rainfallMm) {
        if (rainfallMm < 200) return VERY_LOW;
        if (rainfallMm < 400) return LOW;
        if (rainfallMm < 800) return MODERATE;
        if (rainfallMm < 1200) return HIGH;
        return VERY_HIGH;
    }

    public static WaterRequirement fromString(String requirement) {
        for (WaterRequirement w : WaterRequirement.values()) {
            if (w.name().equalsIgnoreCase(requirement)) {
                return w;
            }
        }
        throw new IllegalArgumentException("Unknown water requirement: " + requirement);
    }
}
