package com.hospital.service.impl;

import com.hospital.dto.PatientDto;
import com.hospital.dto.UserDto;
import com.hospital.entity.Patient;
import com.hospital.entity.Role;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import com.hospital.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

@Service
public class PatientServiceImpl implements PatientService {

    @Autowired private PatientRepository patientRepository;
    @Autowired private UserRepository userRepository;

    @Override
    public PatientDto getProfile(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return mapToDto(patient);
    }

    @Override
    public PatientDto updateProfile(Long userId, PatientDto patientDto) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
                
        if (patientDto.getDateOfBirth() != null) patient.setDateOfBirth(patientDto.getDateOfBirth());
        if (patientDto.getGender() != null) patient.setGender(patientDto.getGender());
        if (patientDto.getBloodGroup() != null) patient.setBloodGroup(patientDto.getBloodGroup());
        if (patientDto.getAddress() != null) patient.setAddress(patientDto.getAddress());
        if (patientDto.getMedicalHistory() != null) patient.setMedicalHistory(patientDto.getMedicalHistory());

        if (patientDto.getUser() != null) {
            if (patientDto.getUser().getFullName() != null) patient.getUser().setFullName(patientDto.getUser().getFullName());
            if (patientDto.getUser().getPhone() != null) patient.getUser().setPhone(patientDto.getUser().getPhone());
            userRepository.save(patient.getUser());
        }
        
        return mapToDto(patientRepository.save(patient));
    }

    @Override
    public String getMedicalHistory(Long userId) {
        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        return patient.getMedicalHistory();
    }

    private PatientDto mapToDto(Patient patient) {
        PatientDto dto = new PatientDto();
        dto.setId(patient.getId());
        dto.setDateOfBirth(patient.getDateOfBirth());
        dto.setGender(patient.getGender());
        dto.setBloodGroup(patient.getBloodGroup());
        dto.setAddress(patient.getAddress());
        dto.setMedicalHistory(patient.getMedicalHistory());
        
        UserDto userDto = new UserDto();
        userDto.setId(patient.getUser().getId());
        userDto.setFullName(patient.getUser().getFullName());
        userDto.setEmail(patient.getUser().getEmail());
        userDto.setPhone(patient.getUser().getPhone());
        userDto.setProfilePicture(patient.getUser().getProfilePicture());
        userDto.setEnabled(patient.getUser().isEnabled());
        userDto.setRoles(patient.getUser().getRoles().stream().map(Role::getName).map(Enum::name).collect(Collectors.toSet()));
        
        dto.setUser(userDto);
        return dto;
    }
}
