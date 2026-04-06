package com.hospital.util;

import com.hospital.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

public class TimeUtilsTest {

    @Test
    public void testParseTimeSafely_ValidHHMMSS() {
        LocalTime result = TimeUtils.parseTimeSafely("14:30:00");
        assertEquals(LocalTime.of(14, 30, 0), result);
    }

    @Test
    public void testParseTimeSafely_ValidHHMM() {
        LocalTime result = TimeUtils.parseTimeSafely("14:30");
        assertEquals(LocalTime.of(14, 30, 0), result);
    }

    @Test
    public void testParseTimeSafely_InvalidExtraColons() {
        LocalTime result = TimeUtils.parseTimeSafely("11:00:00:00");
        assertEquals(LocalTime.of(11, 0, 0), result);
    }

    @Test
    public void testParseTimeSafely_InvalidFormat() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            TimeUtils.parseTimeSafely("invalid");
        });
        assertTrue(exception.getMessage().contains("Invalid time format"));
    }

    @Test
    public void testParseTimeSafely_NullInput() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            TimeUtils.parseTimeSafely(null);
        });
        assertTrue(exception.getMessage().contains("Time cannot be null or empty"));
    }

    @Test
    public void testFormatTime() {
        LocalTime time = LocalTime.of(14, 30, 45);
        String result = TimeUtils.formatTime(time);
        assertEquals("14:30:45", result);
    }

    @Test
    public void testFormatTime_Null() {
        String result = TimeUtils.formatTime(null);
        assertNull(result);
    }
}