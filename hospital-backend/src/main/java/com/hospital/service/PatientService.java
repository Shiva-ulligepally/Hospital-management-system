package com.hospital.service;

import com.hospital.dto.PatientDto;

public interface PatientService {
    PatientDto getProfile(Long userId);
    PatientDto updateProfile(Long userId, PatientDto patientDto);
    String getMedicalHistory(Long userId);
}
