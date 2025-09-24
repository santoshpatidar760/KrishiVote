package com.farmerpoll.enums;

import java.time.Month;
import java.util.Arrays;
import java.util.List;

public enum CropSeason {
    KHARIF("Kharif", "Monsoon crops grown from June to October",
            Arrays.asList(Month.JUNE, Month.JULY, Month.AUGUST, Month.SEPTEMBER, Month.OCTOBER)),
    RABI("Rabi", "Winter crops grown from November to April",
            Arrays.asList(Month.NOVEMBER, Month.DECEMBER, Month.JANUARY, Month.FEBRUARY, Month.MARCH, Month.APRIL)),
    ZAID("Zaid", "Summer crops grown from April to June",
            Arrays.asList(Month.APRIL, Month.MAY, Month.JUNE)),
    PERENNIAL("Perennial", "Year-round crops that don't depend on specific seasons",
            Arrays.asList(Month.values())),
    ALL_SEASON("All Season", "Crops that can be grown in multiple seasons",
            Arrays.asList(Month.values()));

    private final String displayName;
    private final String description;
    private final List<Month> months;

    CropSeason(String displayName, String description, List<Month> months) {
        this.displayName = displayName;
        this.description = description;
        this.months = months;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public List<Month> getMonths() {
        return months;
    }

    public boolean isValidForMonth(Month month) {
        return months.contains(month);
    }

    public boolean isCurrentSeason() {
        Month currentMonth = java.time.LocalDate.now().getMonth();
        return isValidForMonth(currentMonth);
    }

    public static CropSeason getCurrentSeason() {
        Month currentMonth = java.time.LocalDate.now().getMonth();

        for (CropSeason season : values()) {
            if (season != PERENNIAL && season != ALL_SEASON && season.isValidForMonth(currentMonth)) {
                return season;
            }
        }
        return ALL_SEASON;
    }

    public static CropSeason fromString(String season) {
        for (CropSeason s : CropSeason.values()) {
            if (s.name().equalsIgnoreCase(season)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown crop season: " + season);
    }
}
