package com.farmerpoll.enums;

public enum VoteWeight {
    NORMAL("Normal", "Standard vote weight for verified farmers", 1.0, "👤"),
    EXPERT("Expert", "Enhanced weight for agricultural experts", 2.0, "🧑‍🌾"),
    EXPERIENCED("Experienced", "Higher weight for experienced farmers", 1.5, "⭐"),
    LOCAL_EXPERT("Local Expert", "Regional farming expert weight", 1.8, "🏘️"),
    ACADEMIC("Academic", "Academic/Research expert weight", 2.2, "🎓"),
    GOVERNMENT("Government", "Government agricultural officer weight", 2.5, "🏛️");

    private final String displayName;
    private final String description;
    private final double weightValue;
    private final String emoji;

    VoteWeight(String displayName, String description, double weightValue, String emoji) {
        this.displayName = displayName;
        this.description = description;
        this.weightValue = weightValue;
        this.emoji = emoji;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public double getWeightValue() {
        return weightValue;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public boolean isEnhanced() {
        return weightValue > 1.0;
    }

    public boolean isHighAuthority() {
        return this == ACADEMIC || this == GOVERNMENT;
    }

    public static VoteWeight getByExperience(int yearsOfExperience) {
        if (yearsOfExperience >= 20) return EXPERT;
        if (yearsOfExperience >= 10) return EXPERIENCED;
        return NORMAL;
    }

    public static VoteWeight fromString(String weight) {
        for (VoteWeight w : VoteWeight.values()) {
            if (w.name().equalsIgnoreCase(weight)) {
                return w;
            }
        }
        throw new IllegalArgumentException("Unknown vote weight: " + weight);
    }
}
