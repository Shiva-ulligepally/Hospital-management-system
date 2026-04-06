package com.hospital.service.impl;

import com.hospital.dto.DepartmentDto;
import com.hospital.dto.DoctorDto;
import com.hospital.dto.PagedResponse;
import com.hospital.dto.UserDto;
import com.hospital.entity.Doctor;
import com.hospital.entity.Role;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.UserRepository;
import com.hospital.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorServiceImpl implements DoctorService {

    @Autowired private DoctorRepository doctorRepository;
    @Autowired private UserRepository userRepository;

    @Override
    public PagedResponse<DoctorDto> getAllDoctors(int pageNo, int pageSize) {
        Page<Doctor> doctorsPage = doctorRepository.findAll(PageRequest.of(pageNo, pageSize));
        List<DoctorDto> content = doctorsPage.getContent().stream().map(this::mapToDto).collect(Collectors.toList());
        return new PagedResponse<>(content, doctorsPage.getNumber(), doctorsPage.getSize(), 
                                   doctorsPage.getTotalElements(), doctorsPage.getTotalPages(), doctorsPage.isLast());
    }

    @Override
    public DoctorDto getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return mapToDto(doctor);
    }

    @Override
    public List<DoctorDto> getDoctorsByDepartment(Long departmentId) {
        return doctorRepository.findByDepartmentId(departmentId).stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public DoctorDto getProfile(Long userId) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));
        return mapToDto(doctor);
    }

    @Override
    public DoctorDto updateProfile(Long userId, DoctorDto doctorDto) {
        Doctor doctor = doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        if (doctorDto.getSpecialization() != null) doctor.setSpecialization(doctorDto.getSpecialization());
        if (doctorDto.getQualification() != null) doctor.setQualification(doctorDto.getQualification());
        if (doctorDto.getExperience() != null) doctor.setExperience(doctorDto.getExperience());
        if (doctorDto.getConsultationFee() != null) doctor.setConsultationFee(doctorDto.getConsultationFee());
        if (doctorDto.getAvailableDays() != null) doctor.setAvailableDays(doctorDto.getAvailableDays());
        if (doctorDto.getAvailableTimeStart() != null) doctor.setAvailableTimeStart(doctorDto.getAvailableTimeStart());
        if (doctorDto.getAvailableTimeEnd() != null) doctor.setAvailableTimeEnd(doctorDto.getAvailableTimeEnd());
        if (doctorDto.getBio() != null) doctor.setBio(doctorDto.getBio());

        if (doctorDto.getUser() != null) {
            if (doctorDto.getUser().getFullName() != null) doctor.getUser().setFullName(doctorDto.getUser().getFullName());
            if (doctorDto.getUser().getPhone() != null) doctor.getUser().setPhone(doctorDto.getUser().getPhone());
            userRepository.save(doctor.getUser());
        }

        return mapToDto(doctorRepository.save(doctor));
    }

    private DoctorDto mapToDto(Doctor doctor) {
        DoctorDto dto = new DoctorDto();
        dto.setId(doctor.getId());
        dto.setSpecialization(doctor.getSpecialization());
        dto.setQualification(doctor.getQualification());
        dto.setExperience(doctor.getExperience());
        dto.setConsultationFee(doctor.getConsultationFee());
        dto.setAvailableDays(doctor.getAvailableDays());
        dto.setAvailableTimeStart(doctor.getAvailableTimeStart());
        dto.setAvailableTimeEnd(doctor.getAvailableTimeEnd());
        dto.setBio(doctor.getBio());

        UserDto userDto = new UserDto();
        userDto.setId(doctor.getUser().getId());
        userDto.setFullName(doctor.getUser().getFullName());
        userDto.setEmail(doctor.getUser().getEmail());
        userDto.setPhone(doctor.getUser().getPhone());
        userDto.setProfilePicture(doctor.getUser().getProfilePicture());
        userDto.setEnabled(doctor.getUser().isEnabled());
        userDto.setRoles(doctor.getUser().getRoles().stream().map(Role::getName).map(Enum::name).collect(Collectors.toSet()));
        dto.setUser(userDto);

        if (doctor.getDepartment() != null) {
            DepartmentDto deptDto = new DepartmentDto();
            deptDto.setId(doctor.getDepartment().getId());
            deptDto.setName(doctor.getDepartment().getName());
            deptDto.setDescription(doctor.getDepartment().getDescription());
            dto.setDepartment(deptDto);
        }
        return dto;
    }
}
