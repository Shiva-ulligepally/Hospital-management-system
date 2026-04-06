package com.hospital.service;

import com.hospital.dto.PrescriptionDto;
import java.util.List;

public interface PrescriptionService {
    PrescriptionDto createPrescription(Long doctorUserId, PrescriptionDto prescriptionDto);
    PrescriptionDto getByAppointment(Long appointmentId);
    List<PrescriptionDto> getByPatient(Long patientId);
}
