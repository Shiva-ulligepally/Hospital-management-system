package com.hospital.dto.ai;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * Analysis section of healthcare AI response
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AnalysisDto {
    private String condition;
    private String department;
    private List<String> medicines;
    private List<String> homeRemedies;
    private String urgency;
    private String advice;
    private String disclaimer;
}