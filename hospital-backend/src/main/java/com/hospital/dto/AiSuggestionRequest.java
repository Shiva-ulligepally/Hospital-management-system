package com.hospital.dto;

import lombok.Data;

/**
 * DTO for AI department suggestion request
 */
@Data
public class AiSuggestionRequest {
    private String symptoms;
}