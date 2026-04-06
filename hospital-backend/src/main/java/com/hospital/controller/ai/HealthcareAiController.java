package com.hospital.controller.ai;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.ai.HealthcareAiRequest;
import com.hospital.dto.ai.HealthcareAiResponse;
import com.hospital.exception.BadRequestException;
import com.hospital.service.ai.HealthcareAiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for healthcare AI assistant endpoints
 * Handles healthcare queries, symptom analysis, and medical information requests
 */
@RestController
@RequestMapping("/api/ai/healthcare")
@CrossOrigin(origins = "*")
public class HealthcareAiController {

    private static final Logger logger = LoggerFactory.getLogger(HealthcareAiController.class);

    @Autowired
    private HealthcareAiService healthcareAiService;

    /**
     * Process healthcare request and generate AI response
     * Validates input before processing to ensure symptoms, department, or query is provided
     * 
     * @param request containing symptoms, department, or query
     * @return HealthcareAiResponse with article, department info, and analysis
     * @throws BadRequestException if input is invalid or empty
     */
    @PostMapping("/process")
    public ResponseEntity<ApiResponse<HealthcareAiResponse>> processHealthcareRequest(
            @RequestBody HealthcareAiRequest request) {
        
        // Validate request body is not null
        if (request == null) {
            logger.warn("Healthcare AI request body is null");
            throw new BadRequestException("Request body cannot be empty");
        }

        // Validate at least one field has valid input
        boolean hasValidInput = StringUtils.hasText(request.getSymptoms()) ||
                StringUtils.hasText(request.getDepartmentName()) ||
                StringUtils.hasText(request.getUserQuery());

        if (!hasValidInput) {
            logger.warn("Healthcare AI request has no valid input fields");
            throw new BadRequestException(
                "Please provide at least one of: symptoms, department name, or health query"
            );
        }

        try {
            logger.info("Processing healthcare AI request - symptoms: '{}', department: '{}', query: '{}'",
                    sanitizeLog(request.getSymptoms()),
                    sanitizeLog(request.getDepartmentName()),
                    sanitizeLog(request.getUserQuery()));
            
            // Trim whitespace from inputs
            if (request.getSymptoms() != null) {
                request.setSymptoms(request.getSymptoms().trim());
            }
            if (request.getDepartmentName() != null) {
                request.setDepartmentName(request.getDepartmentName().trim());
            }
            if (request.getUserQuery() != null) {
                request.setUserQuery(request.getUserQuery().trim());
            }

            HealthcareAiResponse response = healthcareAiService.processHealthcareRequest(request);
            
            logger.info("Healthcare AI response generated successfully");
            return ResponseEntity.ok(new ApiResponse<>(
                    true,
                    "Healthcare information generated successfully",
                    response
            ));
            
        } catch (BadRequestException e) {
            logger.warn("Bad request in healthcare AI: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Critical error processing healthcare request", e);
            throw new BadRequestException("Failed to process healthcare information: " + e.getMessage());
        }
    }

    /**
     * Health check endpoint for monitoring service status
     * 
     * @return service status
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        logger.info("Healthcare AI health check requested");
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "Healthcare AI service is running",
                "OK"
        ));
    }

    /**
     * Sanitizes input for logging (prevents exposing sensitive data)
     */
    private String sanitizeLog(String input) {
        if (!StringUtils.hasText(input)) {
            return "empty";
        }
        if (input.length() > 50) {
            return input.substring(0, 50) + "...";
        }
        return input;
    }
}