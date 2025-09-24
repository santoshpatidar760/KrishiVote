package com.farmerpoll.util;

import org.springframework.stereotype.Component;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;

@Component
public class DateUtil {

    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    public static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String ISO_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String DISPLAY_DATE_FORMAT = "dd MMM yyyy";
    public static final String DISPLAY_DATETIME_FORMAT = "dd MMM yyyy HH:mm";

    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Kolkata");

    /**
     * Get current date time
     */
    public LocalDateTime now() {
        return LocalDateTime.now(DEFAULT_ZONE);
    }

    /**
     * Get current date
     */
    public LocalDate today() {
        return LocalDate.now(DEFAULT_ZONE);
    }

    /**
     * Format LocalDateTime to string
     */
    public String format(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) return null;
        try {
            return dateTime.format(DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Format LocalDate to string
     */
    public String format(LocalDate date, String pattern) {
        if (date == null) return null;
        try {
            return date.format(DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parse string to LocalDateTime
     */
    public LocalDateTime parseDateTime(String dateTimeString, String pattern) {
        if (dateTimeString == null || dateTimeString.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(dateTimeString, DateTimeFormatter.ofPattern(pattern));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Parse string to LocalDate
     */
    public LocalDate parseDate(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateString, DateTimeFormatter.ofPattern(pattern));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Add days to date
     */
    public LocalDateTime addDays(LocalDateTime dateTime, long days) {
        if (dateTime == null) return null;
        return dateTime.plusDays(days);
    }

    /**
     * Add hours to date time
     */
    public LocalDateTime addHours(LocalDateTime dateTime, long hours) {
        if (dateTime == null) return null;
        return dateTime.plusHours(hours);
    }

    /**
     * Add minutes to date time
     */
    public LocalDateTime addMinutes(LocalDateTime dateTime, long minutes) {
        if (dateTime == null) return null;
        return dateTime.plusMinutes(minutes);
    }

    /**
     * Calculate difference in days
     */
    public long daysBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.DAYS.between(start, end);
    }

    /**
     * Calculate difference in hours
     */
    public long hoursBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.HOURS.between(start, end);
    }

    /**
     * Calculate difference in minutes
     */
    public long minutesBetween(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) return 0;
        return ChronoUnit.MINUTES.between(start, end);
    }

    /**
     * Check if date is in the past
     */
    public boolean isPast(LocalDateTime dateTime) {
        if (dateTime == null) return false;
        return dateTime.isBefore(now());
    }

    /**
     * Check if date is in the future
     */
    public boolean isFuture(LocalDateTime dateTime) {
        if (dateTime == null) return false;
        return dateTime.isAfter(now());
    }

    /**
     * Check if date is today
     */
    public boolean isToday(LocalDate date) {
        if (date == null) return false;
        return date.equals(today());
    }

    /**
     * Get start of day
     */
    public LocalDateTime startOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atStartOfDay();
    }

    /**
     * Get end of day
     */
    public LocalDateTime endOfDay(LocalDate date) {
        if (date == null) return null;
        return date.atTime(23, 59, 59, 999999999);
    }

    /**
     * Get start of month
     */
    public LocalDate startOfMonth(LocalDate date) {
        if (date == null) return null;
        return date.withDayOfMonth(1);
    }

    /**
     * Get end of month
     */
    public LocalDate endOfMonth(LocalDate date) {
        if (date == null) return null;
        return date.withDayOfMonth(date.lengthOfMonth());
    }

    /**
     * Get age from birth date
     */
    public int calculateAge(LocalDate birthDate) {
        if (birthDate == null) return 0;
        return Period.between(birthDate, today()).getYears();
    }

    /**
     * Get relative time string (e.g., "2 hours ago", "in 3 days")
     */
    public String getRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;

        LocalDateTime now = now();
        long minutes = Math.abs(minutesBetween(dateTime, now));
        boolean isPast = dateTime.isBefore(now);

        String suffix = isPast ? " ago" : " from now";
        String prefix = isPast ? "" : "in ";

        if (minutes < 1) {
            return "just now";
        } else if (minutes < 60) {
            return prefix + minutes + " minute" + (minutes > 1 ? "s" : "") + suffix;
        } else if (minutes < 1440) { // 24 hours
            long hours = minutes / 60;
            return prefix + hours + " hour" + (hours > 1 ? "s" : "") + suffix;
        } else if (minutes < 43200) { // 30 days
            long days = minutes / 1440;
            return prefix + days + " day" + (days > 1 ? "s" : "") + suffix;
        } else if (minutes < 525600) { // 365 days
            long months = minutes / 43200;
            return prefix + months + " month" + (months > 1 ? "s" : "") + suffix;
        } else {
            long years = minutes / 525600;
            return prefix + years + " year" + (years > 1 ? "s" : "") + suffix;
        }
    }

    /**
     * Check if date range is valid
     */
    public boolean isValidDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return startDate != null && endDate != null && startDate.isBefore(endDate);
    }

    /**
     * Get business days between two dates
     */
    public long getBusinessDaysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return 0;
        }

        long totalDays = ChronoUnit.DAYS.between(startDate, endDate);
        long businessDays = 0;

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek() != DayOfWeek.SATURDAY &&
                    current.getDayOfWeek() != DayOfWeek.SUNDAY) {
                businessDays++;
            }
            current = current.plusDays(1);
        }

        return businessDays;
    }

    /**
     * Get next business day
     */
    public LocalDate getNextBusinessDay(LocalDate date) {
        if (date == null) return null;

        LocalDate nextDay = date.plusDays(1);
        while (nextDay.getDayOfWeek() == DayOfWeek.SATURDAY ||
                nextDay.getDayOfWeek() == DayOfWeek.SUNDAY) {
            nextDay = nextDay.plusDays(1);
        }

        return nextDay;
    }

    /**
     * Get dates in range
     */
    public List<LocalDate> getDatesInRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dates = new ArrayList<>();

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            return dates;
        }

        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            dates.add(current);
            current = current.plusDays(1);
        }

        return dates;
    }

    /**
     * Get quarter of year
     */
    public int getQuarter(LocalDate date) {
        if (date == null) return 0;
        return (date.getMonthValue() - 1) / 3 + 1;
    }

    /**
     * Get week of year
     */
    public int getWeekOfYear(LocalDate date) {
        if (date == null) return 0;
        return date.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfYear());
    }

    /**
     * Convert to epoch millis
     */
    public long toEpochMilli(LocalDateTime dateTime) {
        if (dateTime == null) return 0;
        return dateTime.atZone(DEFAULT_ZONE).toInstant().toEpochMilli();
    }

    /**
     * Convert from epoch millis
     */
    public LocalDateTime fromEpochMilli(long epochMilli) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), DEFAULT_ZONE);
    }

    /**
     * Get current timestamp as string
     */
    public String getCurrentTimestamp() {
        return format(now(), DEFAULT_DATETIME_FORMAT);
    }

    /**
     * Get ISO timestamp
     */
    public String getISOTimestamp(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.atZone(DEFAULT_ZONE).toInstant().toString();
    }
}
