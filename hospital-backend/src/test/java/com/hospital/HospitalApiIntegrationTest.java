package com.hospital;

import com.hospital.dto.*;
import com.hospital.entity.RoleName;
import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Hospital Management System API endpoints
 * Tests authentication, authorization, and core functionality
 */
@SpringBootTest
@AutoConfigureMockMvc
public class HospitalApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String authToken;
    private RegisterRequest validRegisterRequest;
    private LoginRequest validLoginRequest;

    @BeforeEach
    public void setUp() {
        // Clear existing test data if needed
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setFullName("Test Patient");
        validRegisterRequest.setEmail("patient@test.com");
        validRegisterRequest.setPassword("TestPass123");
        validRegisterRequest.setPhone("+1234567890");
        validRegisterRequest.setRole("PATIENT");

        validLoginRequest = new LoginRequest();
        validLoginRequest.setEmail("patient@test.com");
        validLoginRequest.setPassword("TestPass123");
    }

    @Test
    public void testApiHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    public void testUserRegistrationWithValidData() throws Exception {
        registerUser(validRegisterRequest);
    }

    @Test
    public void testUserRegistrationWithInvalidEmail() throws Exception {
        validRegisterRequest.setEmail("invalid-email");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testUserRegistrationWithWeakPassword() throws Exception {
        validRegisterRequest.setPassword("weak");
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validRegisterRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testUserLoginWithValidCredentials() throws Exception {
        // First register
        registerUser(validRegisterRequest);

        // Then login
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").exists())
                .andReturn();

        // Extract token for subsequent requests
        String responseBody = result.getResponse().getContentAsString();
        authToken = objectMapper.readTree(responseBody).get("data").get("token").asText();
    }

    @Test
    public void testUnauthorizedAccessToProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/patient/appointments")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "patient@test.com", roles = "PATIENT")
    public void testPatientCanAccessOwnAppointments() throws Exception {
        mockMvc.perform(get("/api/patient/appointments")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testWrongPasswordLoginFails() throws Exception {
        registerUser(validRegisterRequest);

        validLoginRequest.setPassword("WrongPassword123");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testDoctorListIsPublic() throws Exception {
        mockMvc.perform(get("/api/doctors/public")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testApiResponseStructure() throws Exception {
        mockMvc.perform(get("/api/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    public void testErrorResponseStructure() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RegisterRequest())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());
    }

    // Helper methods

    private void registerUser(RegisterRequest request) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
