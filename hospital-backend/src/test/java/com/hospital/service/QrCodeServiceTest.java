package com.hospital.service;

import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentStatus;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.User;
import com.hospital.util.TokenQRGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class QrCodeServiceTest {

    @Mock
    private TokenQRGenerator tokenQRGenerator;

    @InjectMocks
    private QrCodeService qrCodeService;

    private Appointment testAppointment;
    private Doctor testDoctor;
    private Patient testPatient;
    private User testDoctorUser;
    private User testPatientUser;

    @BeforeEach
    public void setUp() {
        // Create test user for doctor
        testDoctorUser = new User();
        testDoctorUser.setId(1L);
        testDoctorUser.setFullName("Dr. John Smith");

        // Create test user for patient
        testPatientUser = new User();
        testPatientUser.setId(2L);
        testPatientUser.setFullName("John Doe");

        // Create test doctor
        testDoctor = new Doctor();
        testDoctor.setId(1L);
        testDoctor.setUser(testDoctorUser);

        // Create test patient
        testPatient = new Patient();
        testPatient.setId(1L);
        testPatient.setUser(testPatientUser);

        // Create test appointment
        testAppointment = new Appointment();
        testAppointment.setId(123L);
        testAppointment.setDoctor(testDoctor);
        testAppointment.setPatient(testPatient);
        testAppointment.setAppointmentDate(LocalDate.of(2026, 3, 25));
        testAppointment.setTimeSlot(LocalTime.of(14, 30));
        testAppointment.setStatus(AppointmentStatus.BOOKED);
    }

    @Test
    public void testGenerateAppointmentQrCode_Success() {
        // Arrange
        String expectedQrCode = "data:image/png;base64,fakeBase64Data";
        when(tokenQRGenerator.generateQRCode(anyString())).thenReturn(expectedQrCode);

        // Act
        String result = qrCodeService.generateAppointmentQrCode(testAppointment);

        // Assert
        assertNotNull(result);
        assertEquals(expectedQrCode, result);
        assertTrue(result.startsWith("data:image/png;base64,"));
    }

    @Test
    public void testGenerateAppointmentQrCode_NullAppointment() {
        // Act
        String result = qrCodeService.generateAppointmentQrCode(null);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGenerateAppointmentQrCode_GeneratorFailure() {
        // Arrange
        when(tokenQRGenerator.generateQRCode(anyString())).thenReturn(null);

        // Act
        String result = qrCodeService.generateAppointmentQrCode(testAppointment);

        // Assert
        assertNull(result);
    }

    @Test
    public void testGenerateAppointmentQrData() {
        // Act
        String result = qrCodeService.generateAppointmentQrData(testAppointment);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("APPT|ID:123"));
        assertTrue(result.contains("DOCTOR:Dr. John Smith"));
        assertTrue(result.contains("DATE:2026-03-25"));
        assertTrue(result.contains("TIME:14:30:00"));
    }

    @Test
    public void testGenerateAppointmentQrData_NullAppointment() {
        // Act
        String result = qrCodeService.generateAppointmentQrData(null);

        // Assert
        assertNull(result);
    }
}