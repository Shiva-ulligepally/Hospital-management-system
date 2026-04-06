package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AppointmentDto;
import com.hospital.dto.DoctorDto;
import com.hospital.dto.DepartmentDto;
import com.hospital.dto.PagedResponse;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.AppointmentService;
import com.hospital.service.DoctorService;
import com.hospital.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class DoctorController {

    @Autowired private DoctorService doctorService;
    @Autowired private AppointmentService appointmentService;
    @Autowired private DepartmentRepository departmentRepository;

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<DepartmentDto>>> getAllDepartments() {
        List<DepartmentDto> departments = departmentRepository.findAll().stream()
                .map(dept -> {
                    DepartmentDto dto = new DepartmentDto();
                    dto.setId(dept.getId());
                    dto.setName(dept.getName());
                    dto.setDescription(dept.getDescription());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", departments));
    }

    @GetMapping("/doctors/department/{deptId}")
    public ResponseEntity<ApiResponse<List<DoctorDto>>> getDoctorsByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", doctorService.getDoctorsByDepartment(deptId)));
    }

    @GetMapping("/doctors/public")
    public ResponseEntity<ApiResponse<PagedResponse<DoctorDto>>> getAllDoctors(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", doctorService.getAllDoctors(page, size)));
    }

    @GetMapping("/doctors/public/{id}")
    public ResponseEntity<ApiResponse<DoctorDto>> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", doctorService.getDoctorById(id)));
    }

    @GetMapping("/doctor/profile")
    @PreAuthorize("hasAuthority('DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorDto>> getProfile(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", doctorService.getProfile(userDetails.getId())));
    }

    @PutMapping("/doctor/profile")
    @PreAuthorize("hasAuthority('DOCTOR')")
    public ResponseEntity<ApiResponse<DoctorDto>> updateProfile(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody DoctorDto doctorDto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated", doctorService.updateProfile(userDetails.getId(), doctorDto)));
    }

    @GetMapping("/doctor/appointments")
    @PreAuthorize("hasAuthority('DOCTOR')")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getAppointments(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", appointmentService.getAppointmentsByDoctor(userDetails.getId())));
    }

    @PutMapping("/doctor/appointments/{id}/confirm")
    @PreAuthorize("hasAuthority('DOCTOR')")
    public ResponseEntity<ApiResponse<AppointmentDto>> confirmAppointment(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Appointment confirmed", appointmentService.confirmAppointment(userDetails.getId(), id)));
    }
}
