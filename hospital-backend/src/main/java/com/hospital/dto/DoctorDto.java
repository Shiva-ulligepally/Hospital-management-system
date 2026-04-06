package com.hospital.dto;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalTime;

@Data
public class DoctorDto {
    private Long id;
    private UserDto user;
    private DepartmentDto department;
    
    @NotBlank(message = "Specialization is required")
    @Size(min = 3, max = 100, message = "Specialization must be between 3 and 100 characters")
    private String specialization;
    
    @NotBlank(message = "Qualification is required")
    @Size(min = 5, max = 200, message = "Qualification must be between 5 and 200 characters")
    private String qualification;
    
    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    @Max(value = 70, message = "Experience cannot exceed 70 years")
    private Integer experience;
    
    @NotNull(message = "Consultation fee is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Consultation fee must be greater than 0")
    private Double consultationFee;
    
    @NotBlank(message = "Available days are required")
    private String availableDays;
    
    @NotNull(message = "Available time start is required")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime availableTimeStart;
    
    @NotNull(message = "Available time end is required")
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime availableTimeEnd;
    
    @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
    private String bio;
}
