package com.hospital.service;

import com.hospital.dto.DepartmentDto;
import com.hospital.dto.UserDto;
import com.hospital.dto.AppointmentDto;
import java.util.List;
import java.util.Map;

public interface AdminService {
    Map<String, Object> getDashboardStats();
    
    List<UserDto> getAllUsers();
    UserDto toggleUserStatus(Long userId);
    
    List<DepartmentDto> getAllDepartments();
    DepartmentDto addDepartment(DepartmentDto departmentDto);
    DepartmentDto updateDepartment(Long id, DepartmentDto departmentDto);
    void deleteDepartment(Long id);
    
    List<AppointmentDto> getAllAppointments();
}
