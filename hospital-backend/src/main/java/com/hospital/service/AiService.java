package com.hospital.service;

import com.hospital.dto.AiSuggestionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Pattern;

/**
 * AI Service for intelligent department suggestion based on symptoms.
 * Uses rule-based approach with keyword matching.
 * Can be extended to integrate with external LLMs (OpenAI, Gemini, Claude).
 */
@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    // Symptom to department mappings
    private static final Map<String, Set<String>> SYMPTOM_KEYWORDS = new HashMap<>();

    static {
        // Cardiology keywords
        SYMPTOM_KEYWORDS.put("Cardiology", new HashSet<>(Arrays.asList(
                "chest pain", "heart", "cardiac", "palpitation", "arrhythmia", 
                "high blood pressure", "hypertension", "shortness of breath", 
                "breathlessness", "angina", "infarction", "ecg", "echocardiogram",
                "coronary", "valve", "myocardial", "tachycardia", "bradycardia"
        )));

        // Orthopedics keywords
        SYMPTOM_KEYWORDS.put("Orthopedics", new HashSet<>(Arrays.asList(
                "bone", "joint pain", "fracture", "sprain", "arthritis", "osteoporosis",
                "back pain", "knee pain", "shoulder pain", "neck pain", "ligament",
                "tendon", "muscle pain", "sports injury", "dislocation", "osteoma",
                "cartilage", "inflammation", "swelling"
        )));

        // Dermatology keywords
        SYMPTOM_KEYWORDS.put("Dermatology", new HashSet<>(Arrays.asList(
                "skin rash", "acne", "eczema", "psoriasis", "hives", "allergy",
                "itching", "burning", "redness", "wound", "scar", "wart", "mole",
                "melanoma", "fungal", "infection", "dermatitis", "urticaria",
                "pigmentation", "blistering"
        )));

        // Gynecology keywords
        SYMPTOM_KEYWORDS.put("Gynecology", new HashSet<>(Arrays.asList(
                "menstrual", "period", "pregnancy", "vaginal", "pelvic pain",
                "cramps", "discharge", "contraception", "uterine", "ovarian",
                "menopause", "hormone", "breast pain", "infertility", "miscarriage",
                "abortion", "gynecological"
        )));

        // Neurology keywords
        SYMPTOM_KEYWORDS.put("Neurology", new HashSet<>(Arrays.asList(
                "headache", "migraine", "dizziness", "seizure", "epilepsy", "nerve",
                "neuropathy", "paralysis", "weakness", "numbness", "tingling",
                "tremor", "vertigo", "stroke", "brain", "neurological", "sciatica",
                "back pain", "spinal", "concussion"
        )));

        // ENT (Otolaryngology) keywords
        SYMPTOM_KEYWORDS.put("ENT", new HashSet<>(Arrays.asList(
                "ear pain", "hearing loss", "deafness", "tinnitus", "throat pain",
                "sore throat", "throat infection", "tonsil", "laryngitis", "hoarseness",
                "nasal", "nose", "sinus", "congestion", "rhinitis", "polyp", "vertigo",
                "dizziness", "eustachian"
        )));

        // Gastroenterology keywords
        SYMPTOM_KEYWORDS.put("Gastroenterology", new HashSet<>(Arrays.asList(
                "stomach", "abdominal pain", "nausea", "vomiting", "diarrhea", "constipation",
                "indigestion", "heartburn", "acid reflux", "gerd", "ulcer", "colitis",
                "crohn", "appendicitis", "gastritis", "hepatitis", "liver", "pancreas",
                "gallstone", "intestine", "bowel", "dysentery"
        )));

        // Pulmonology/Respiratory keywords
        SYMPTOM_KEYWORDS.put("Pulmonology", new HashSet<>(Arrays.asList(
                "cough", "shortness of breath", "breathlessness", "wheezing", "asthma",
                "pneumonia", "bronchitis", "tuberculosis", "lung", "respiratory",
                "chest pain", "phlegm", "sputum", "dyspnea", "emphysema", "copd",
                "covid", "influenza", "cold"
        )));

        // Pediatrics keywords
        SYMPTOM_KEYWORDS.put("Pediatrics", new HashSet<>(Arrays.asList(
                "baby", "child", "infant", "newborn", "fever", "cough", "cold",
                "vaccination", "immunization", "growth", "development", "rash",
                "crying", "feeding", "diarrhea", "vomiting", "teething", "colic"
        )));

        // General Medicine keywords
        SYMPTOM_KEYWORDS.put("General Medicine", new HashSet<>(Arrays.asList(
                "fever", "cold", "flu", "infection", "general", "checkup", "weakness",
                "fatigue", "tiredness", "malaise", "body ache", "chills", "sweating",
                "pain", "discomfort", "diagnosis", "test", "blood test", "consultation"
        )));
    }

    /**
     * Suggests appropriate department(s) based on symptoms
     *
     * @param symptoms the symptoms described by the patient
     * @return AiSuggestionResponse containing suggested department and confidence
     */
    public AiSuggestionResponse suggestDepartment(String symptoms) {
        try {
            if (!StringUtils.hasText(symptoms)) {
                logger.warn("Empty symptoms provided");
                return new AiSuggestionResponse("General Medicine", "LOW", 
                    "No symptoms provided. Visiting General Medicine for initial consultation.");
            }

            String lowerSymptoms = symptoms.toLowerCase().trim();
            logger.info("Processing symptom suggestion for: {}", lowerSymptoms);

            // Calculate relevance scores for each department
            Map<String, Integer> departmentScores = new HashMap<>();
            SYMPTOM_KEYWORDS.forEach((dept, keywords) -> {
                int score = calculateRelevanceScore(lowerSymptoms, keywords);
                if (score > 0) {
                    departmentScores.put(dept, score);
                }
            });

            // If no matches found, default to General Medicine
            if (departmentScores.isEmpty()) {
                logger.info("No specific department matched for symptoms: {}", lowerSymptoms);
                return new AiSuggestionResponse("General Medicine", "LOW",
                    "Symptoms match General Medicine. Specialist can refer you if needed.");
            }

            // Find the department with highest score
            String suggestedDepartment = departmentScores.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse("General Medicine");

            Integer score = departmentScores.get(suggestedDepartment);
            String confidence = determineConfidence(score);
            String reasoning = buildReasoning(lowerSymptoms, suggestedDepartment);

            logger.info("Suggested department: {} with confidence: {}", suggestedDepartment, confidence);
            return new AiSuggestionResponse(suggestedDepartment, confidence, reasoning);

        } catch (Exception e) {
            logger.error("Error in suggestDepartment", e);
            return new AiSuggestionResponse("General Medicine", "LOW",
                "Error processing symptoms. Please consult General Medicine.");
        }
    }

    /**
     * Calculates relevance score based on keyword matching
     */
    private int calculateRelevanceScore(String symptoms, Set<String> keywords) {
        int score = 0;
        for (String keyword : keywords) {
            if (symptoms.contains(keyword)) {
                score += keyword.split(" ").length * 10; // Weight multi-word keywords higher
            }
        }
        return score;
    }

    /**
     * Determines confidence level based on score
     */
    private String determineConfidence(Integer score) {
        if (score == null || score == 0) {
            return "LOW";
        } else if (score >= 30) {
            return "HIGH";
        } else if (score >= 15) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    /**
     * Builds a brief reasoning explanation for the suggestion
     */
    private String buildReasoning(String symptoms, String department) {
        return String.format("Based on your symptoms ('%s'), %s is the most suitable department for your condition.",
                symptoms.substring(0, Math.min(50, symptoms.length())) + (symptoms.length() > 50 ? "..." : ""),
                department);
    }
}