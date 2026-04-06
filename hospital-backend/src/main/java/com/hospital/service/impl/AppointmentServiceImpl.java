package com.hospital.service.impl;

import com.hospital.dto.AppointmentDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentStatus;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.AppointmentService;
import com.hospital.service.QrCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private QrCodeService qrCodeService;

    @Override
    @Transactional
    public AppointmentDto bookAppointment(Long patientUserId, AppointmentDto appointmentDto) {
        logger.info("Booking appointment for patient user ID: {}", patientUserId);
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> {
                    logger.error("Patient not found for user ID: {}", patientUserId);
                    return new ResourceNotFoundException("Patient not found");
                });
        Doctor doctor = doctorRepository.findById(appointmentDto.getDoctorId())
                .orElseThrow(() -> {
                    logger.error("Doctor not found with ID: {}", appointmentDto.getDoctorId());
                    return new ResourceNotFoundException("Doctor not found");
                });

        List<Appointment> existing = appointmentRepository.findByDoctorIdAndAppointmentDate(doctor.getId(), appointmentDto.getAppointmentDate());
        boolean slotTaken = existing.stream().anyMatch(a -> a.getTimeSlot().equals(appointmentDto.getTimeSlot()) && a.getStatus() != AppointmentStatus.CANCELLED);
        if(slotTaken) {
            logger.warn("Time slot already booked for doctor ID: {}, date: {}, time: {}", doctor.getId(), appointmentDto.getAppointmentDate(), appointmentDto.getTimeSlot());
            throw new BadRequestException("This time slot is already booked.");
        }

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setAppointmentDate(appointmentDto.getAppointmentDate());
        appt.setTimeSlot(appointmentDto.getTimeSlot());
        appt.setSymptoms(appointmentDto.getSymptoms());
        appt.setNotes(appointmentDto.getNotes());
        appt.setStatus(AppointmentStatus.BOOKED);

        Appointment saved = appointmentRepository.save(appt);
        logger.info("Appointment booked successfully with ID: {}", saved.getId());

        // Generate QR code for the appointment (non-blocking operation)
        try {
            String qrCode = qrCodeService.generateAppointmentQrCode(saved);
            if (qrCode != null) {
                logger.info("QR code generated for appointment ID: {}", saved.getId());
            }
        } catch (Exception e) {
            logger.warn("Failed to generate QR code for appointment ID: {}, continuing without QR code", saved.getId(), e);
        }

        return mapToDto(saved);
    }

    @Override
    @Transactional
    public AppointmentDto cancelAppointment(Long userId, Long appointmentId, boolean isAdmin) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        
        // Allow patient to cancel their own appointments, or admin to cancel any
        if (!isAdmin && !appt.getPatient().getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only cancel your own appointments.");
        }
        
        appt.setStatus(AppointmentStatus.CANCELLED);
        return mapToDto(appointmentRepository.save(appt));
    }

    @Override
    @Transactional
    public AppointmentDto confirmAppointment(Long doctorUserId, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        if (!appt.getDoctor().getUser().getId().equals(doctorUserId)) {
            throw new BadRequestException("You can only confirm your own appointments.");
        }
        appt.setStatus(AppointmentStatus.CONFIRMED);
        return mapToDto(appointmentRepository.save(appt));
    }

    @Override
    @Transactional
    public AppointmentDto completeAppointment(Long doctorUserId, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        if (!appt.getDoctor().getUser().getId().equals(doctorUserId)) {
            throw new BadRequestException("You can only complete your own appointments.");
        }
        appt.setStatus(AppointmentStatus.COMPLETED);
        return mapToDto(appointmentRepository.save(appt));
    }

    @Override
    @Transactional
    public AppointmentDto checkInAppointment(Long patientUserId, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        
        // Only allow patient to check in their own appointments
        if (!appt.getPatient().getUser().getId().equals(patientUserId)) {
            throw new BadRequestException("You can only check in your own appointments.");
        }
        
        // Only allow check-in if appointment is booked
        if (appt.getStatus() != AppointmentStatus.BOOKED) {
            throw new BadRequestException("Only booked appointments can be checked in. Current status: " + appt.getStatus());
        }
        
        appt.setStatus(AppointmentStatus.CHECKED_IN);
        logger.info("Patient {} checked in for appointment ID: {}", patientUserId, appointmentId);
        return mapToDto(appointmentRepository.save(appt));
    }

    @Override
    public List<AppointmentDto> getAppointmentsByPatient(Long patientUserId) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescTimeSlotDesc(patient.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<AppointmentDto> getAppointmentsByDoctor(Long doctorUserId) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        return appointmentRepository.findByDoctorIdOrderByAppointmentDateDescTimeSlotDesc(doctor.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
                
        List<Appointment> existing = appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
        List<LocalTime> bookedSlots = existing.stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getTimeSlot)
                .collect(Collectors.toList());

        List<LocalTime> allSlots = new ArrayList<>();
        LocalTime current = doctor.getAvailableTimeStart();
        if(current == null) return allSlots;
        LocalTime end = doctor.getAvailableTimeEnd();
        
        while (current.isBefore(end)) {
            if (!bookedSlots.contains(current)) {
                allSlots.add(current);
            }
            current = current.plusMinutes(30);
        }
        return allSlots;
    }

    private AppointmentDto mapToDto(Appointment appt) {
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

        // Generate QR code for the appointment
        try {
            String qrCode = qrCodeService.generateAppointmentQrCode(appt);
            dto.setQrCode(qrCode);
        } catch (Exception e) {
            logger.warn("Failed to generate QR code for appointment ID: {} during mapping", appt.getId(), e);
            dto.setQrCode(null);
        }

        return dto;
    }
}
