package com.hospital.service.impl;

import com.hospital.dto.AppointmentDto;
import com.hospital.entity.*;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.hospital.service.QrCodeService;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private QrCodeService qrCodeService;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Patient patient;
    private Doctor doctor;
    private Department department;
    private User patientUser;
    private User doctorUser;

    @BeforeEach
    public void setUp() {
        patientUser = new User();
        patientUser.setId(1L);
        patientUser.setEmail("patient@example.com");
        patientUser.setFullName("John Patient");

        patient = new Patient();
        patient.setId(1L);
        patient.setUser(patientUser);

        department = new Department();
        department.setId(1L);
        department.setName("Cardiology");

        doctorUser = new User();
        doctorUser.setId(2L);
        doctorUser.setEmail("doctor@example.com");
        doctorUser.setFullName("Dr. Jane Doe");

        doctor = new Doctor();
        doctor.setId(1L);
        doctor.setUser(doctorUser);
        doctor.setDepartment(department);
        doctor.setAvailableTimeStart(LocalTime.of(9, 0));
        doctor.setAvailableTimeEnd(LocalTime.of(17, 0));
    }

    @Test
    public void testBookAppointmentSuccess() {
        when(patientRepository.findByUserId(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorIdAndAppointmentDate(1L, LocalDate.now().plusDays(1)))
                .thenReturn(java.util.Collections.emptyList());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment appt = invocation.getArgument(0);
            appt.setId(1L);
            return appt;
        });

        AppointmentDto dto = new AppointmentDto();
        dto.setDoctorId(1L);
        dto.setAppointmentDate(LocalDate.now().plusDays(1));
        dto.setTimeSlot(LocalTime.of(10, 0));
        dto.setSymptoms("Chest pain");

        AppointmentDto result = appointmentService.bookAppointment(1L, dto);

        assertNotNull(result);
        assertEquals(AppointmentStatus.BOOKED.name(), result.getStatus());
        assertEquals("Dr. Jane Doe", result.getDoctorName());
    }

    @Test
    public void testBookAppointmentPatientNotFound() {
        when(patientRepository.findByUserId(1L)).thenReturn(Optional.empty());

        AppointmentDto dto = new AppointmentDto();
        dto.setDoctorId(1L);
        dto.setAppointmentDate(LocalDate.now().plusDays(1));
        dto.setTimeSlot(LocalTime.of(10, 0));

        assertThrows(ResourceNotFoundException.class, () -> appointmentService.bookAppointment(1L, dto));
    }

    @Test
    public void testBookAppointmentDoctorNotFound() {
        when(patientRepository.findByUserId(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());

        AppointmentDto dto = new AppointmentDto();
        dto.setDoctorId(1L);
        dto.setAppointmentDate(LocalDate.now().plusDays(1));
        dto.setTimeSlot(LocalTime.of(10, 0));

        assertThrows(ResourceNotFoundException.class, () -> appointmentService.bookAppointment(1L, dto));
    }

    @Test
    public void testBookAppointmentSlotAlreadyBooked() {
        Appointment existingAppt = new Appointment();
        existingAppt.setId(1L);
        existingAppt.setStatus(AppointmentStatus.BOOKED);
        existingAppt.setTimeSlot(LocalTime.of(10, 0));

        when(patientRepository.findByUserId(1L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorIdAndAppointmentDate(1L, LocalDate.now().plusDays(1)))
                .thenReturn(java.util.Arrays.asList(existingAppt));

        AppointmentDto dto = new AppointmentDto();
        dto.setDoctorId(1L);
        dto.setAppointmentDate(LocalDate.now().plusDays(1));
        dto.setTimeSlot(LocalTime.of(10, 0));

        assertThrows(BadRequestException.class, () -> appointmentService.bookAppointment(1L, dto));
    }
}
