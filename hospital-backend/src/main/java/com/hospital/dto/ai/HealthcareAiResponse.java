package com.hospital.dto.ai;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Complete healthcare AI response
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class HealthcareAiResponse {
    private ArticleDto article;
    private DepartmentInfoDto departmentInfo;
    private AnalysisDto analysis;
}