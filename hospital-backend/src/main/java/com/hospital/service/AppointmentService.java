package com.hospital.service;

import com.hospital.dto.AppointmentDto;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentService {
    AppointmentDto bookAppointment(Long patientUserId, AppointmentDto appointmentDto);
    AppointmentDto cancelAppointment(Long userId, Long appointmentId, boolean isAdmin);
    AppointmentDto confirmAppointment(Long doctorUserId, Long appointmentId);
    AppointmentDto completeAppointment(Long doctorUserId, Long appointmentId);
    AppointmentDto checkInAppointment(Long patientUserId, Long appointmentId);
    
    List<AppointmentDto> getAppointmentsByPatient(Long patientUserId);
    List<AppointmentDto> getAppointmentsByDoctor(Long doctorUserId);
    List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date);
}
