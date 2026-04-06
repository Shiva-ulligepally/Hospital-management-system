package com.hospital.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.hospital.exception.BadRequestException;

import java.io.IOException;
import java.time.LocalTime;

/**
 * Custom JSON deserializer for LocalTime that safely handles various time formats
 */
public class LocalTimeDeserializer extends JsonDeserializer<LocalTime> {

    @Override
    public LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String timeString = p.getText();
        try {
            return TimeUtils.parseTimeSafely(timeString);
        } catch (BadRequestException e) {
            // Re-throw as IOException to be handled by Jackson
            throw new IOException(e.getMessage(), e);
        }
    }
}