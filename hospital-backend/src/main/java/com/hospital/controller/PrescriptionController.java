package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.PrescriptionDto;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    @Autowired private PrescriptionService prescriptionService;

    @PostMapping
    @PreAuthorize("hasAuthority('DOCTOR')")
    public ResponseEntity<ApiResponse<PrescriptionDto>> createPrescription(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody PrescriptionDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Prescription created", 
                prescriptionService.createPrescription(userDetails.getId(), dto)));
    }

    @GetMapping("/{appointmentId}")
    @PreAuthorize("hasAnyAuthority('PATIENT', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PrescriptionDto>> getPrescriptionByAppointment(
            @PathVariable Long appointmentId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", 
                prescriptionService.getByAppointment(appointmentId)));
    }
}
