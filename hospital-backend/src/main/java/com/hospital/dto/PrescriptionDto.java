package com.hospital.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
public class PrescriptionDto {
    private Long id;
    private Long appointmentId;
    private String doctorName;
    private String patientName;
    
    @NotBlank(message = "Diagnosis is required")
    @Size(max = 1000, message = "Diagnosis cannot exceed 1000 characters")
    private String diagnosis;
    
    @NotBlank(message = "Medicines are required")
    @Size(max = 2000, message = "Medicines list cannot exceed 2000 characters")
    private String medicines;
    
    @Size(max = 1000, message = "Instructions cannot exceed 1000 characters")
    private String instructions;
    private LocalDateTime issuedAt;
}
