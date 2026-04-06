package com.hospital.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for healthcare AI request
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HealthcareAiRequest {
    private String symptoms;
    private String departmentName;
    private String userQuery;
}