package com.hospital.controller;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.AppointmentDto;
import com.hospital.dto.DepartmentDto;
import com.hospital.dto.UserDto;
import com.hospital.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    @Autowired private AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", adminService.getDashboardStats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", adminService.getAllUsers()));
    }

    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<ApiResponse<UserDto>> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "User status updated", adminService.toggleUserStatus(id)));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<AppointmentDto>>> getAllAppointments() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", adminService.getAllAppointments()));
    }

    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<DepartmentDto>>> getAllDepartments() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Success", adminService.getAllDepartments()));
    }

    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<DepartmentDto>> addDepartment(@RequestBody DepartmentDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Department added", adminService.addDepartment(dto)));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<DepartmentDto>> updateDepartment(@PathVariable Long id, @RequestBody DepartmentDto dto) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Department updated", adminService.updateDepartment(id, dto)));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<String>> deleteDepartment(@PathVariable Long id) {
        adminService.deleteDepartment(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Department deleted", null));
    }
}
