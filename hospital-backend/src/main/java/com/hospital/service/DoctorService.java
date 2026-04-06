package com.hospital.service;

import com.hospital.dto.DoctorDto;
import com.hospital.dto.PagedResponse;
import java.util.List;

public interface DoctorService {
    PagedResponse<DoctorDto> getAllDoctors(int pageNo, int pageSize);
    DoctorDto getDoctorById(Long id);
    List<DoctorDto> getDoctorsByDepartment(Long departmentId);
    DoctorDto updateProfile(Long userId, DoctorDto doctorDto);
    DoctorDto getProfile(Long userId);
}
