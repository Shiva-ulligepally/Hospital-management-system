package com.hospital.service.impl;

import com.hospital.dto.AppointmentDto;
import com.hospital.dto.DepartmentDto;
import com.hospital.dto.UserDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Role;
import com.hospital.entity.User;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.UserRepository;
import com.hospital.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalDoctors", doctorRepository.count());
        stats.put("totalPatients", patientRepository.count());
        stats.put("totalAppointments", appointmentRepository.count());
        
        List<Department> departments = departmentRepository.findAll();
        List<Map<String, Object>> deptStats = departments.stream().map(dept -> {
            Map<String, Object> map = new HashMap<>();
            map.put("department", dept.getName());
            map.put("appointmentCount", appointmentRepository.countAppointmentsByDepartmentId(dept.getId()));
            return map;
        }).collect(Collectors.toList());
        
        stats.put("appointmentsPerDepartment", deptStats);
        return stats;
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream().map(this::mapUserToDto).collect(Collectors.toList());
    }

    @Override
    public UserDto toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setEnabled(!user.isEnabled());
        return mapUserToDto(userRepository.save(user));
    }

    @Override
    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream().map(this::mapDepartmentToDto).collect(Collectors.toList());
    }

    @Override
    public DepartmentDto addDepartment(DepartmentDto departmentDto) {
        Department dept = new Department();
        dept.setName(departmentDto.getName());
        dept.setDescription(departmentDto.getDescription());
        return mapDepartmentToDto(departmentRepository.save(dept));
    }

    @Override
    public DepartmentDto updateDepartment(Long id, DepartmentDto departmentDto) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        if (departmentDto.getName() != null) dept.setName(departmentDto.getName());
        if (departmentDto.getDescription() != null) dept.setDescription(departmentDto.getDescription());
        return mapDepartmentToDto(departmentRepository.save(dept));
    }

    @Override
    public void deleteDepartment(Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        departmentRepository.delete(dept);
    }

    @Override
    public List<AppointmentDto> getAllAppointments() {
        return appointmentRepository.findAll().stream().map(this::mapAppointmentToDto).collect(Collectors.toList());
    }

    private UserDto mapUserToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setEnabled(user.isEnabled());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setRoles(user.getRoles().stream().map(Role::getName).map(Enum::name).collect(Collectors.toSet()));
        return dto;
    }

    private DepartmentDto mapDepartmentToDto(Department dept) {
        DepartmentDto dto = new DepartmentDto();
        dto.setId(dept.getId());
        dto.setName(dept.getName());
        dto.setDescription(dept.getDescription());
        return dto;
    }

    private AppointmentDto mapAppointmentToDto(Appointment appt) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appt.getId());
        dto.setPatientId(appt.getPatient().getId());
        dto.setPatientName(appt.getPatient().getUser().getFullName());
        dto.setDoctorId(appt.getDoctor().getId());
        dto.setDoctorName(appt.getDoctor().getUser().getFullName());
        dto.setDepartmentName(appt.getDoctor().getDepartment().getName());
        dto.setAppointmentDate(appt.getAppointmentDate());
        dto.setTimeSlot(appt.getTimeSlot());
        dto.setStatus(appt.getStatus().name());
        dto.setSymptoms(appt.getSymptoms());
        dto.setNotes(appt.getNotes());
        return dto;
    }
}
