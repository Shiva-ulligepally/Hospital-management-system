package com.hospital.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.ai.*;
import com.hospital.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * Service for healthcare AI assistant
 * Integrates with LLM APIs (OpenAI or Gemini)
 * Generates health articles, department info, and symptom analysis
 */
@Service
public class HealthcareAiService {

    private static final Logger logger = LoggerFactory.getLogger(HealthcareAiService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${ai.provider:openai}")
    private String aiProvider;

    @Value("${ai.openai.api-key:}")
    private String openaiApiKey;

    @Value("${ai.openai.model:gpt-3.5-turbo}")
    private String openaiModel;

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${ai.gemini.model:gemini-pro}")
    private String geminiModel;

    // Store current request for fallback context-aware responses
    private ThreadLocal<HealthcareAiRequest> currentRequest = new ThreadLocal<>();

    /**
     * Process healthcare AI request and generate structured response
     */
    public HealthcareAiResponse processHealthcareRequest(HealthcareAiRequest request) {
        try {
            logger.info("Processing healthcare AI request - symptoms: {}, department: {}, query: {}",
                    request.getSymptoms(), request.getDepartmentName(), request.getUserQuery());

            if (!hasValidInput(request)) {
                throw new BadRequestException("Please provide symptoms, department name, or health query");
            }

            // Store request in ThreadLocal for fallback access
            currentRequest.set(request);

            // Normalize input for better natural language understanding
            normalizeInput(request);

            String prompt = buildMasterPrompt(request);
            String llmResponse = callLLM(prompt, request);
            HealthcareAiResponse response = parseResponse(llmResponse, request);

            logger.info("Healthcare AI response generated successfully");
            return response;

        } catch (Exception e) {
            logger.error("Error processing healthcare AI request", e);
            throw new BadRequestException("Failed to process healthy information: " + e.getMessage());
        } finally {
            currentRequest.remove();
        }
    }

    /**
     * Validate input
     */
    private boolean hasValidInput(HealthcareAiRequest request) {
        return StringUtils.hasText(request.getSymptoms()) ||
               StringUtils.hasText(request.getDepartmentName()) ||
               StringUtils.hasText(request.getUserQuery());
    }

    /**
     * Normalize user input for better natural language understanding
     * - Trim whitespace
     * - Convert to lowercase for processing
     * - Remove extra punctuation
     * - Merge userQuery into symptoms if symptoms are empty
     */
    private void normalizeInput(HealthcareAiRequest request) {
        // Trim all fields
        if (request.getSymptoms() != null) {
            request.setSymptoms(request.getSymptoms().trim());
        }
        if (request.getDepartmentName() != null) {
            request.setDepartmentName(request.getDepartmentName().trim());
        }
        if (request.getUserQuery() != null) {
            request.setUserQuery(request.getUserQuery().trim());
        }

        // If only userQuery exists, treat it as symptoms + query combined for better understanding
        if (!StringUtils.hasText(request.getSymptoms()) && StringUtils.hasText(request.getUserQuery())) {
            String query = request.getUserQuery();
            // Extract potential symptoms from natural language query
            String extractedSymptoms = extractSymptoms(query);
            if (StringUtils.hasText(extractedSymptoms)) {
                request.setSymptoms(extractedSymptoms);
            }
        }
    }

    /**
     * Extract symptoms from natural language text
     * Example: "I have fever and body pain" -> "fever, body pain"
     */
    private String extractSymptoms(String text) {
        if (!StringUtils.hasText(text)) return "";

        String lower = text.toLowerCase();
        List<String> foundSymptoms = new ArrayList<>();

        // Comprehensive symptom keywords to look for
        String[] symptomKeywords = {
            "fever", "high temperature", "cold", "common cold", "cough", "persistent cough",
            "headache", "severe headache", "migraine", "stomach pain", "abdominal pain",
            "chest pain", "chest discomfort", "back pain", "lower back pain", "body pain",
            "body ache", "muscle ache", "joint pain", "acne", "rash", "skin rash",
            "burning", "itching", "itchy", "vomiting", "nausea", "diarrhea", "loose motion",
            "constipation", "sore throat", "throat pain", "runny nose", "nasal congestion",
            "sneezing", "wheezing", "shortness of breath", "breathing difficulty",
            "dizziness", "vertigo", "weakness", "fatigue", "tiredness", "anxiety", "stress",
            "depression", "insomnia", "sleep disorder", "cannot sleep", "sleeplessness",
            "palpitation", "irregular heartbeat", "high blood pressure", "hypertension",
            "diabetes", "high sugar", "low sugar", "hypoglycemia", "hyperglycemia",
            "indigestion", "acidity", "gas", "bloating", "inflammation", "swelling",
            "infection", "wound", "injury", "fracture", "sprain", "strain",
            "allergies", "allergy", "hay fever", "asthma", "breathing problem",
            "coughing blood", "hemoptysis", "nose bleed", "epistaxis", "bleeding",
            "menstrual", "periods", "menstruation", "cramps", "painful periods"
        };

        for (String symptom : symptomKeywords) {
            if (lower.contains(symptom)) {
                foundSymptoms.add(symptom);
            }
        }

        return String.join(", ", foundSymptoms);
    }

    /**
     * Build comprehensive master prompt for LLM
     * Uses natural language understanding to extract symptoms and provide medical advice
     */
    private String buildMasterPrompt(HealthcareAiRequest request) {
        StringBuilder prompt = new StringBuilder();

        // Improved prompt that handles natural English input
        prompt.append("You are a healthcare assistant.\n\n");
        prompt.append("The user will write in normal English. You must:\n");
        prompt.append("- Understand symptoms from the sentence\n");
        prompt.append("- Identify possible condition\n");
        prompt.append("- Suggest correct medical department\n");
        prompt.append("- Recommend only safe OTC medicines\n");
        prompt.append("- Give simple home remedies\n");
        prompt.append("- Set urgency level (Low, Medium, High)\n\n");

        // Add user's specific input
        if (StringUtils.hasText(request.getSymptoms())) {
            prompt.append("User symptoms or query: ").append(request.getSymptoms()).append("\n\n");
        }

        if (StringUtils.hasText(request.getDepartmentName())) {
            prompt.append("User is asking about: ").append(request.getDepartmentName()).append(" department.\n");
            prompt.append("Describe this medical department clearly.\n\n");
        }

        if (StringUtils.hasText(request.getUserQuery())) {
            prompt.append("Additional user query: ").append(request.getUserQuery()).append("\n\n");
        }

        // Critical rules for consistent output
        prompt.append("STRICT RULES:\n");
        prompt.append("- Always return ONLY valid JSON\n");
        prompt.append("- Do not include explanations\n");
        prompt.append("- Do not include markdown\n");
        prompt.append("- Keep answers short and clear\n");
        prompt.append("- Recommend ONLY safe OTC medicines (paracetamol, ibuprofen, etc.)\n");
        prompt.append("- Add disclaimer: 'Consult a doctor before taking any medication'\n\n");

        prompt.append("Return JSON with this structure (analysis section is mandatory, article and departmentInfo can be empty):\n");
        prompt.append(getJsonTemplate());

        return prompt.toString();
    }

    /**
     * Get JSON template for LLM to follow
     */
    private String getJsonTemplate() {
        return """
        {
          "article": {
            "title": "string or empty",
            "content": "string or empty",
            "tips": ["tip1", "tip2", "tip3"],
            "imageKeyword": "string for unsplash image or empty"
          },
          "departmentInfo": {
            "name": "string or empty",
            "description": "string or empty"
          },
          "analysis": {
            "condition": "string or empty",
            "department": "string or empty",
            "medicines": ["medicine1", "medicine2"],
            "homeRemedies": ["remedy1", "remedy2"],
            "urgency": "Low/Medium/High or empty",
            "advice": "string or empty",
            "disclaimer": "Consult a doctor before taking any medication"
          }
        }
        """;
    }

    /**
     * Call LLM API (OpenAI or Gemini)
     */
    private String callLLM(String prompt, HealthcareAiRequest request) {
        try {
            if ("gemini".equalsIgnoreCase(aiProvider)) {
                return callGeminiApi(prompt);
            } else {
                return callOpenaiApi(prompt);
            }
        } catch (Exception e) {
            logger.error("Error calling LLM API", e);
            // Use context-aware fallback with user's symptoms instead of generic response
            String symptoms = request.getSymptoms() != null ? request.getSymptoms() : "";
            String query = request.getUserQuery() != null ? request.getUserQuery() : "";
            String fallbackInput = (symptoms + " " + query).trim();
            return getFallbackSymptomsResponse(fallbackInput);
        }
    }

    /**
     * Call OpenAI API
     */
    private String callOpenaiApi(String prompt) {
        try {
            if (!StringUtils.hasText(openaiApiKey)) {
                logger.warn("OpenAI API key not configured");
                return getFallbackResponse();
            }

            String url = "https://api.openai.com/v1/chat/completions";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + openaiApiKey);

            String requestBody = String.format("""
                {
                  "model": "%s",
                  "messages": [
                    {
                      "role": "system",
                      "content": "You are a healthcare information assistant. Return ONLY valid JSON, no markdown."
                    },
                    {
                      "role": "user",
                      "content": "%s"
                    }
                  ],
                  "temperature": 0.7,
                  "max_tokens": 1500
                }
                """, openaiModel, escapeJson(prompt));

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.path("choices").get(0).path("message").path("content").asText();
            }

            return getFallbackResponse();

        } catch (Exception e) {
            logger.error("Error calling OpenAI API", e);
            return getFallbackResponse();
        }
    }

    /**
     * Call Google Gemini API
     */
    private String callGeminiApi(String prompt) {
        try {
            if (!StringUtils.hasText(geminiApiKey)) {
                logger.warn("Gemini API key not configured");
                return getFallbackResponse();
            }

            String url = "https://generativelanguage.googleapis.com/v1beta/models/" + geminiModel + 
                        ":generateContent?key=" + geminiApiKey;

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String requestBody = String.format("""
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": "%s"
                        }
                      ]
                    }
                  ]
                }
                """, escapeJson(prompt));

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                return root.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText();
            }

            return getFallbackResponse();

        } catch (Exception e) {
            logger.error("Error calling Gemini API", e);
            return getFallbackResponse();
        }
    }

    /**
     * Parse LLM response to structured DTO with context-aware fallback
     */
    private HealthcareAiResponse parseResponse(String jsonResponse, HealthcareAiRequest request) {
        try {
            // Clean up response - remove markdown code blocks if present
            String cleaned = jsonResponse.trim();
            if (cleaned.startsWith("```json")) {
                cleaned = cleaned.substring(7);
            }
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.substring(3);
            }
            if (cleaned.endsWith("```")) {
                cleaned = cleaned.substring(0, cleaned.length() - 3);
            }
            cleaned = cleaned.trim();

            return objectMapper.readValue(cleaned, HealthcareAiResponse.class);

        } catch (Exception e) {
            logger.error("Error parsing LLM response, using context-aware fallback", e);
            // Use context-aware fallback instead of generic response
            String symptoms = request.getSymptoms() != null ? request.getSymptoms() : "";
            String query = request.getUserQuery() != null ? request.getUserQuery() : "";
            String fallbackInput = (symptoms + " " + query).trim();
            
            String fallbackResponse = getFallbackSymptomsResponse(fallbackInput);
            try {
                return objectMapper.readValue(fallbackResponse, HealthcareAiResponse.class);
            } catch (Exception ex) {
                logger.error("Error parsing fallback response", ex);
                return getDefaultResponse();
            }
        }
    }

    /**
     * Get fallback response when API is unavailable
     * Provides basic symptom interpretation based on extracted keywords
     */
    private String getFallbackResponse() {
        return """
        {
          "article": {
            "title": "General Health Tips",
            "content": "Maintain a healthy lifestyle by staying hydrated, exercising regularly, eating balanced meals, and getting adequate sleep. Prevention is always better than cure.",
            "tips": ["Drink 8 glasses of water daily", "Exercise for 30 minutes daily", "Eat fruits and vegetables", "Get 7-8 hours of sleep"],
            "imageKeyword": "healthy lifestyle"
          },
          "departmentInfo": {
            "name": "",
            "description": ""
          },
          "analysis": {
            "condition": "",
            "department": "General Medicine",
            "medicines": [],
            "homeRemedies": ["Rest and relaxation", "Stay hydrated"],
            "urgency": "Low",
            "advice": "Maintain a healthy lifestyle and consult a doctor if symptoms persist.",
            "disclaimer": "Consult a doctor before taking any medication"
          }
        }
        """;
    }

    /**
     * Get fallback understanding of common symptoms when LLM fails
     * Maps common symptoms to appropriate departments - CONTEXT-AWARE & ACCURATE
     */
    private String getFallbackSymptomsResponse(String symptoms) {
        if (!StringUtils.hasText(symptoms)) {
            return getFallbackResponse();
        }

        String lower = symptoms.toLowerCase();
        String department = "General Medicine";
        String condition = "General Illness";
        List<String> medicines = new ArrayList<>();
        List<String> remedies = new ArrayList<>();
        String advice = "Rest and consult a doctor if symptoms persist.";
        String urgency = "Low";
        String title = "Health Guidance";
        String content = "";

        // Enhanced symptom to department mapping with accurate recommendations
        if (lower.contains("fever") || lower.contains("cold") || lower.contains("cough") || 
            lower.contains("flu") || lower.contains("temperature")) {
            department = "General Medicine";
            condition = "Fever/Cold/Respiratory Infection";
            medicines = Arrays.asList("Paracetamol 500mg", "Ibuprofen 400mg", "Cough syrup");
            remedies = Arrays.asList("Rest for 7-10 days", "Drink plenty of water", "Warm tea with honey", "Gargle with salt water");
            advice = "Take rest, stay hydrated, and consult a doctor if fever persists beyond 5 days or gets worse.";
            title = "Cold & Fever Management";
            content = "Fever is usually your body fighting infection. Keep warm, hydrate well, and monitor temperature regularly.";
            urgency = "Low";
        } else if (lower.contains("headache") || lower.contains("migraine") || lower.contains("head pain")) {
            department = "Neurology";
            condition = "Headache/Migraine";
            medicines = Arrays.asList("Paracetamol 500mg", "Ibuprofen 400mg");
            remedies = Arrays.asList("Rest in a quiet, dark room", "Apply cold compress", "Avoid bright screens", "Stay hydrated");
            advice = "Rest your eyes, avoid stress, and consult a neurologist if headaches are frequent (more than 2x weekly).";
            title = "Headache & Migraine Relief";
            content = "Migraines can be triggered by stress, lack of sleep, or dietary issues. Identify your triggers and manage them.";
            urgency = "Low";
        } else if (lower.contains("stomach") || lower.contains("digestive") || lower.contains("abdominal") ||
                   (lower.contains("pain") && lower.contains("stomach")) || lower.contains("indigestion")) {
            department = "Gastroenterology";
            condition = "Stomach/Digestive Issue";
            medicines = Arrays.asList("Antacid (Omeprazole)", "Ginger", "Mint tea");
            remedies = Arrays.asList("Eat light, bland diet", "Ginger tea", "Avoid spicy/oily food", "Elevate head while sleeping");
            advice = "Eat smaller portions, avoid greasy foods, and consult a gastroenterologist if pain persists beyond 2 weeks.";
            title = "Digestive System Support";
            content = "Maintain good digestive health by eating slowly, chewing thoroughly, and avoiding trigger foods.";
            urgency = "Medium";
        } else if (lower.contains("chest") || lower.contains("heart") || lower.contains("palpitation") || lower.contains("cardiac")) {
            department = "Cardiology";
            condition = "Cardiac/Chest Issue";
            medicines = Arrays.asList("Consult immediately");
            remedies = Arrays.asList("Rest immediately", "Calm breathing exercises", "Stop any physical activity");
            advice = "URGENT: Seek immediate medical attention. Chest pain requires professional evaluation.";
            title = "Cardiac Emergency Alert";
            content = "Chest pain can indicate serious conditions. Do not delay - visit emergency room immediately.";
            urgency = "High";
        } else if (lower.contains("back") || lower.contains("spine") || lower.contains("back pain") || 
                   lower.contains("lower back")) {
            department = "Orthopedics";
            condition = "Back/Spine Issue";
            medicines = Arrays.asList("Ibuprofen 400mg", "Muscle relaxant cream");
            remedies = Arrays.asList("Rest", "Apply heat pad", "Gentle stretching", "Avoid heavy lifting");
            advice = "Use correct posture, apply heat, and consult an orthopedist if pain persists more than a week.";
            title = "Back Pain Management";
            content = "Most back pain improves with rest and proper posture. Strengthen your core muscles to prevent recurrence.";
            urgency = "Medium";
        } else if (lower.contains("skin") || lower.contains("rash") || lower.contains("acne") || 
                   lower.contains("itching") || lower.contains("derma")) {
            department = "Dermatology";
            condition = "Skin Condition";
            medicines = Arrays.asList("Moisturizer", "Sunscreen SPF 30+", "Anti-bacterial cream");
            remedies = Arrays.asList("Keep area clean", "Avoid harsh soaps", "Use mild moisturizer", "Protect from sun");
            advice = "Maintain proper skin hygiene and consult a dermatologist if rash spreads or doesn't improve in 2 weeks.";
            title = "Skincare Guidance";
            content = "Use gentle skincare products, stay hydrated, and protect your skin from excessive sun exposure.";
            urgency = "Low";
        } else if (lower.contains("bone") || lower.contains("fracture") || lower.contains("joint") || 
                   lower.contains("sprain") || lower.contains("arthritis")) {
            department = "Orthopedics";
            condition = "Bone/Joint Issue";
            medicines = Arrays.asList("Ibuprofen 400mg", "Calcium supplement");
            remedies = Arrays.asList("Rest", "Ice compress", "Elevation", "Immobilization if needed");
            advice = "Avoid strenuous activity and consult an orthopedist for proper diagnosis and treatment.";
            title = "Orthopedic Care";
            content = "Proper rest and early treatment can prevent long-term complications with bone and joint issues.";
            urgency = "Medium";
        } else if (lower.contains("eye") || lower.contains("vision") || lower.contains("eye pain") || 
                   lower.contains("blurred")) {
            department = "Ophthalmology";
            condition = "Eye/Vision Issue";
            medicines = Arrays.asList("Eye drops (lubricating)");
            remedies = Arrays.asList("Rest eyes", "Reduce screen time", "20-20-20 rule");
            advice = "Take regular breaks from screens and consult an ophthalmologist for persistent vision issues.";
            title = "Eye Care Tips";
            content = "Protect your eyes by maintaining proper distance from screens and using appropriate lighting.";
            urgency = "Low";
        } else if (lower.contains("throat") || lower.contains("swallow") || lower.contains("tonsil")) {
            department = "ENT (Otolaryngology)";
            condition = "Throat/ENT Issue";
            medicines = Arrays.asList("Throat lozenges", "Antibacterial mouth rinse");
            remedies = Arrays.asList("Gargle with salt water", "Warm liquids", "Honey tea", "Avoid cold drinks");
            advice = "Stay hydrated and consult an ENT specialist if sore throat persists beyond a week.";
            title = "Throat Health";
            content = "Maintain throat health by staying hydrated, avoiding irritants, and practicing good hygiene.";
            urgency = "Low";
        } else if (lower.contains("breathing") || lower.contains("asthma") || lower.contains("wheezing") || 
                   lower.contains("breath")) {
            department = "Pulmonology";
            condition = "Respiratory Issue";
            medicines = Arrays.asList("Inhalers (if asthmatic)", "Bronchodilators");
            remedies = Arrays.asList("Clean air environment", "Breathing exercises", "Avoid allergens", "Steam inhalation");
            advice = "Avoid respiratory irritants and consult a pulmonologist if breathing difficulty continues.";
            title = "Respiratory Health";
            content = "Maintain clean air environments and avoid pollutants that can trigger respiratory issues.";
            urgency = "Medium";
        } else if (lower.contains("diabetes") || lower.contains("blood sugar") || lower.contains("glucose")) {
            department = "Endocrinology";
            condition = "Metabolic/Diabetes Concern";
            medicines = Arrays.asList("Consult endocrinologist");
            remedies = Arrays.asList("Regular exercise", "Balanced diet", "Monitor sugar intake", "Weight management");
            advice = "Maintain healthy diet and exercise routine. Consult an endocrinologist for proper management.";
            title = "Diabetes Management";
            content = "Regular monitoring and lifestyle changes are key to managing diabetes effectively.";
            urgency = "Medium";
        } else if (lower.contains("anxiety") || lower.contains("stress") || lower.contains("depression")) {
            department = "Psychiatry";
            condition = "Mental Health Concern";
            medicines = Arrays.asList("Consult psychiatrist");
            remedies = Arrays.asList("Meditation", "Exercise", "Yoga", "Get adequate sleep", "Talk to someone");
            advice = "Practice relaxation techniques and don't hesitate to consult a mental health professional.";
            title = "Mental Health Support";
            content = "Your mental health is as important as physical health. Seek professional help if needed.";
            urgency = "Medium";
        }

        // Build context-aware fallback JSON response with personalized information
        return String.format("""
        {
          "article": {
            "title": "%s",
            "content": "%s",
            "tips": ["%s", "%s", "%s"],
            "imageKeyword": "%s"
          },
          "departmentInfo": {
            "name": "%s",
            "description": "The %s department specializes in treating %s. Professional evaluation is recommended for accurate diagnosis and treatment."
          },
          "analysis": {
            "condition": "%s",
            "department": "%s",
            "medicines": %s,
            "homeRemedies": %s,
            "urgency": "%s",
            "advice": "%s",
            "disclaimer": "Consult a doctor before taking any medication"
          }
        }
        """,
            escapeJson(title),
            escapeJson(content),
            escapeJson(remedies.get(0)), 
            escapeJson(remedies.size() > 1 ? remedies.get(1) : remedies.get(0)),
            escapeJson(remedies.size() > 2 ? remedies.get(2) : remedies.get(0)),
            getDepartmentKeyword(department),
            escapeJson(department),
            escapeJson(department),
            escapeJson(condition.toLowerCase()),
            escapeJson(condition),
            escapeJson(department),
            medicinesJson(medicines),
            remediesJson(remedies),
            escapeJson(urgency),
            escapeJson(advice));
    }

    /**
     * Helper method to format medicines list as JSON array
     */
    private String medicinesJson(List<String> medicines) {
        return "[" + medicines.stream()
            .map(m -> "\"" + m + "\"")
            .collect(java.util.stream.Collectors.joining(", ")) + "]";
    }

    /**
     * Helper method to format remedies list as JSON array
     */
    private String remediesJson(List<String> remedies) {
        return "[" + remedies.stream()
            .map(r -> "\"" + r + "\"")
            .collect(java.util.stream.Collectors.joining(", ")) + "]";
    }

    /**
     * Get default empty response
     */
    private HealthcareAiResponse getDefaultResponse() {
        HealthcareAiResponse response = new HealthcareAiResponse();
        
        ArticleDto article = new ArticleDto();
        article.setTitle("Stay Healthy");
        article.setContent("Maintain a healthy lifestyle with proper diet, exercise, and sleep.");
        article.setTips(Arrays.asList("Exercise daily", "Eat healthy", "Sleep well"));
        article.setImageKeyword("health");
        
        AnalysisDto analysis = new AnalysisDto();
        analysis.setDepartment("General Medicine");
        analysis.setUrgency("Low");
        analysis.setAdvice("Consult a doctor if symptoms persist.");
        analysis.setDisclaimer("Consult a doctor before taking any medication");
        
        response.setArticle(article);
        response.setAnalysis(analysis);
        
        return response;
    }

    /**
     * Get appropriate unsplash keyword for department
     */
    private String getDepartmentKeyword(String department) {
        switch (department.toLowerCase()) {
            case "cardiology": return "heart health";
            case "neurology": return "brain health";
            case "gastroenterology": return "digestive health";
            case "dermatology": return "skin care";
            case "orthopedics": return "bone health";
            case "pulmonology": return "lung health";
            case "ent (otolaryngology)": return "ear health";
            case "ophthalmology": return "eye health";
            case "endocrinology": return "diabetes management";
            case "psychiatry": return "mental health";
            default: return "healthcare";
        }
    }

    /**
     * Escape JSON special characters
     */
    private String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}