package com.hospital.service.impl;

import com.hospital.dto.PrescriptionDto;
import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentStatus;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.Prescription;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {

    @Autowired private PrescriptionRepository prescriptionRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;

    @Override
    public PrescriptionDto createPrescription(Long doctorUserId, PrescriptionDto dto) {
        Doctor doctor = doctorRepository.findByUserId(doctorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        
        Appointment appointment = appointmentRepository.findById(dto.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
                
        if (!appointment.getDoctor().getId().equals(doctor.getId())) {
            throw new BadRequestException("You can only prescribe for your own appointments");
        }
        
        if (prescriptionRepository.findByAppointmentId(appointment.getId()).isPresent()) {
            throw new BadRequestException("Prescription already exists for this appointment");
        }

        Prescription prescription = new Prescription();
        prescription.setAppointment(appointment);
        prescription.setDoctor(doctor);
        prescription.setPatient(appointment.getPatient());
        prescription.setDiagnosis(dto.getDiagnosis());
        prescription.setMedicines(dto.getMedicines());
        prescription.setInstructions(dto.getInstructions());
        
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        return mapToDto(prescriptionRepository.save(prescription));
    }

    @Override
    public PrescriptionDto getByAppointment(Long appointmentId) {
        Prescription p = prescriptionRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));
        return mapToDto(p);
    }

    @Override
    public List<PrescriptionDto> getByPatient(Long patientUserId) {
        Patient patient = patientRepository.findByUserId(patientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return prescriptionRepository.findByPatientIdOrderByIssuedAtDesc(patient.getId())
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    private PrescriptionDto mapToDto(Prescription p) {
        PrescriptionDto dto = new PrescriptionDto();
        dto.setId(p.getId());
        dto.setAppointmentId(p.getAppointment().getId());
        dto.setDoctorName(p.getDoctor().getUser().getFullName());
        dto.setPatientName(p.getPatient().getUser().getFullName());
        dto.setDiagnosis(p.getDiagnosis());
        dto.setMedicines(p.getMedicines());
        dto.setInstructions(p.getInstructions());
        dto.setIssuedAt(p.getIssuedAt());
        return dto;
    }
}
