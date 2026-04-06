package com.hospital.dto;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentDto {
    private Long id;
    private Long patientId;
    private String patientName;
    
    @NotNull(message = "Doctor ID is required")
    private Long doctorId;
    private String doctorName;
    private String departmentName;
    
    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date must be in the future or today")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appointmentDate;
    
    @NotNull(message = "Time slot is required")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime timeSlot;
    private String status;
    private String symptoms;
    private String notes;
    private String qrCode; // Base64 encoded QR code image
}
