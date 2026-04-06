package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AppointmentDto;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired private AppointmentService appointmentService;

    @PostMapping("/book")
    @PreAuthorize("hasAuthority('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentDto>> bookAppointment(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestBody AppointmentDto appointmentDto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment booked successfully", 
                appointmentService.bookAppointment(userDetails.getId(), appointmentDto)));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('PATIENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<AppointmentDto>> cancelAppointment(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ADMIN"));
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment cancelled", 
                appointmentService.cancelAppointment(userDetails.getId(), id, isAdmin)));
    }

    @GetMapping("/slots/{doctorId}/{date}")
    public ResponseEntity<ApiResponse<List<LocalTime>>> getAvailableSlots(
            @PathVariable Long doctorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", 
                appointmentService.getAvailableSlots(doctorId, date)));
    }

    @PutMapping("/{id}/checkin")
    @PreAuthorize("hasAuthority('PATIENT')")
    public ResponseEntity<ApiResponse<AppointmentDto>> checkInAppointment(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment checked in successfully", 
                appointmentService.checkInAppointment(userDetails.getId(), id)));
    }
}
