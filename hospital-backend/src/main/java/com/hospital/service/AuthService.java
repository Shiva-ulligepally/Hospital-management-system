package com.hospital.service;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.JwtResponse;
import com.hospital.dto.LoginRequest;
import com.hospital.dto.RegisterRequest;

public interface AuthService {
    ApiResponse<String> register(RegisterRequest registerRequest);
    ApiResponse<JwtResponse> login(LoginRequest loginRequest);
}
