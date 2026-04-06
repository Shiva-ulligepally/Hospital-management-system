package com.hospital.util;

import com.hospital.exception.BadRequestException;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for handling time-related operations with safe parsing
 */
public class TimeUtils {

    private static final DateTimeFormatter TIME_FORMATTER_HH_MM_SS = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter TIME_FORMATTER_HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Safely parses a time string, handling various formats and invalid inputs
     * Accepts formats like "HH:mm" and "HH:mm:ss", and trims extra characters from invalid inputs
     *
     * @param timeString the time string to parse
     * @return LocalTime object
     * @throws BadRequestException if the time string is invalid
     */
    public static LocalTime parseTimeSafely(String timeString) {
        if (!StringUtils.hasText(timeString)) {
            throw new BadRequestException("Time cannot be null or empty");
        }

        String sanitizedTime = sanitizeTimeString(timeString.trim());

        // Try parsing as HH:mm:ss first
        try {
            return LocalTime.parse(sanitizedTime, TIME_FORMATTER_HH_MM_SS);
        } catch (DateTimeParseException e) {
            // If that fails, try HH:mm format
            try {
                return LocalTime.parse(sanitizedTime, TIME_FORMATTER_HH_MM);
            } catch (DateTimeParseException ex) {
                throw new BadRequestException("Invalid time format: " + timeString + ". Expected formats: HH:mm or HH:mm:ss");
            }
        }
    }

    /**
     * Sanitizes a time string by trimming extra characters beyond the expected format
     * For example: "11:00:00:00" becomes "11:00:00"
     *
     * @param timeString the raw time string
     * @return sanitized time string
     */
    private static String sanitizeTimeString(String timeString) {
        // If it contains more than 2 colons, trim to first 2 parts + seconds if available
        String[] parts = timeString.split(":");
        if (parts.length >= 3) {
            // Take only the first 3 parts (HH:mm:ss)
            return parts[0] + ":" + parts[1] + ":" + parts[2];
        } else if (parts.length == 2) {
            // HH:mm format, add :00 for seconds
            return timeString + ":00";
        } else if (parts.length == 1 && timeString.length() >= 4) {
            // Try to extract HH:mm from longer string
            String cleaned = timeString.replaceAll("[^0-9:]", "");
            parts = cleaned.split(":");
            if (parts.length >= 2) {
                return parts[0] + ":" + parts[1] + ":00";
            }
        }

        return timeString;
    }

    /**
     * Formats a LocalTime to HH:mm:ss string
     *
     * @param time the LocalTime to format
     * @return formatted time string
     */
    public static String formatTime(LocalTime time) {
        if (time == null) {
            return null;
        }
        return time.format(TIME_FORMATTER_HH_MM_SS);
    }
}