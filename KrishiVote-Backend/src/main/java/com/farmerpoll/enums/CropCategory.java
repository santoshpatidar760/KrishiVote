package com.farmerpoll.enums;

public enum CropCategory {
    CEREALS("Cereals", "Grain crops like rice, wheat, corn", "🌾"),
    PULSES("Pulses", "Legume crops like beans, lentils", "🫘"),
    VEGETABLES("Vegetables", "Vegetable crops for consumption", "🥬"),
    FRUITS("Fruits", "Fruit bearing crops and orchards", "🍎"),
    SPICES("Spices", "Spice and seasoning crops", "🌶️"),
    CASH_CROPS("Cash Crops", "Commercial crops like cotton, sugarcane", "💰"),
    OILSEEDS("Oilseeds", "Oil producing crops like sunflower, mustard", "🌻"),
    FIBER_CROPS("Fiber Crops", "Crops for fiber like cotton, jute", "🧵"),
    FODDER_CROPS("Fodder Crops", "Animal feed crops", "🌱"),
    MEDICINAL_PLANTS("Medicinal Plants", "Plants with medicinal properties", "🌿"),
    AROMATIC_PLANTS("Aromatic Plants", "Plants for essential oils and fragrances", "🌸"),
    ORNAMENTAL_PLANTS("Ornamental Plants", "Decorative and landscaping plants", "🌺"),
    TUBER_CROPS("Tuber Crops", "Root and tuber crops like potato, sweet potato", "🥔"),
    PLANTATION_CROPS("Plantation Crops", "Large scale commercial crops like tea, coffee", "☕"),
    AQUATIC_CROPS("Aquatic Crops", "Water-based crops like water chestnuts", "💧"),
    OTHER("Other", "Other crop categories", "📦");

    private final String displayName;
    private final String description;
    private final String emoji;

    CropCategory(String displayName, String description, String emoji) {
        this.displayName = displayName;
        this.description = description;
        this.emoji = emoji;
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

    public String getDisplayNameWithEmoji() {
        return emoji + " " + displayName;
    }

    public boolean isCommercial() {
        return this == CASH_CROPS || this == PLANTATION_CROPS || this == FIBER_CROPS;
    }

    public boolean isConsumable() {
        return this == CEREALS || this == PULSES || this == VEGETABLES ||
                this == FRUITS || this == SPICES || this == TUBER_CROPS;
    }

    public boolean isIndustrial() {
        return this == OILSEEDS || this == FIBER_CROPS || this == MEDICINAL_PLANTS ||
                this == AROMATIC_PLANTS;
    }

    public static CropCategory fromString(String category) {
        for (CropCategory c : CropCategory.values()) {
            if (c.name().equalsIgnoreCase(category)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Unknown crop category: " + category);
    }
}
