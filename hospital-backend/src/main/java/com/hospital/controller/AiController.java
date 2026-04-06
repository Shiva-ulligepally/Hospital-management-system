package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AiSuggestionRequest;
import com.hospital.dto.AiSuggestionResponse;
import com.hospital.exception.BadRequestException;
import com.hospital.service.AiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for AI-based features
 * Provides endpoints for symptom analysis and department suggestions
 * Validates all inputs and returns meaningful error messages
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);

    @Autowired
    private AiService aiService;

    /**
     * Suggests appropriate department based on symptoms
     * Validates input to ensure symptoms are provided before processing
     *
     * @param request contains symptoms description
     * @return response with suggested department and confidence level
     * @throws BadRequestException if symptoms are empty or null
     */
    @PostMapping("/suggest-department")
    public ResponseEntity<ApiResponse<AiSuggestionResponse>> suggestDepartment(
            @RequestBody AiSuggestionRequest request) {
        
        // Validate request body is not null
        if (request == null) {
            logger.warn("AI suggestion request body is null");
            throw new BadRequestException("Request body cannot be empty");
        }

        // Validate symptoms field
        if (!StringUtils.hasText(request.getSymptoms())) {
            logger.warn("AI suggestion request has empty symptoms");
            throw new BadRequestException("Please describe your symptoms");
        }

        try {
            String symptoms = request.getSymptoms().trim();
            logger.info("AI suggestion request for symptoms: {}", 
                    symptoms.length() > 50 ? symptoms.substring(0, 50) + "..." : symptoms);
            
            AiSuggestionResponse suggestion = aiService.suggestDepartment(symptoms);
            
            logger.info("Department suggestion generated successfully: {}", 
                    suggestion.getDepartment());
            
            return ResponseEntity.ok(new ApiResponse<>(
                    true,
                    "Department suggestion generated successfully",
                    suggestion
            ));
        } catch (BadRequestException e) {
            logger.warn("Bad request in symptom suggestion: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error in symptom suggestion", e);
            throw new BadRequestException("Failed to process your symptoms: " + e.getMessage());
        }
    }

    /**
     * Health check endpoint for monitoring service status
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        logger.info("AI service health check requested");
        return ResponseEntity.ok(new ApiResponse<>(
                true,
                "AI service is running",
                "OK"
        ));
    }
}