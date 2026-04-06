package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for AI department suggestion response
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiSuggestionResponse {
    private String department;
    private String confidence; // HIGH, MEDIUM, LOW
    private String reasoning;  // Brief explanation
}