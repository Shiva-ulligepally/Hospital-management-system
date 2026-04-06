package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AppointmentDto;
import com.hospital.dto.PatientDto;
import com.hospital.dto.PrescriptionDto;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.AppointmentService;
import com.hospital.service.PatientService;
import com.hospital.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
@PreAuthorize("hasAuthority('PATIENT')")
public class PatientController {

    @Autowired private PatientService patientService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private PrescriptionService prescriptionService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDto>> getProfile(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", patientService.getProfile(userDetails.getId())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<PatientDto>> updateProfile(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody PatientDto patientDto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated", patientService.updateProfile(userDetails.getId(), patientDto)));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getAppointments(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", appointmentService.getAppointmentsByPatient(userDetails.getId())));
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<ApiResponse<List<PrescriptionDto>>> getPrescriptions(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", prescriptionService.getByPatient(userDetails.getId())));
    }
}
