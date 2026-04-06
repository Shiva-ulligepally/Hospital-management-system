package com.hospital.service;

import com.hospital.entity.Appointment;
import com.hospital.util.TimeUtils;
import com.hospital.util.TokenQRGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service for generating QR codes for appointments
 * Provides appointment-specific QR code generation functionality
 */
@Service
public class QrCodeService {

    private static final Logger logger = LoggerFactory.getLogger(QrCodeService.class);

    @Autowired
    private TokenQRGenerator tokenQRGenerator;

    /**
     * Generates a QR code for an appointment containing essential appointment details
     *
     * @param appointment the appointment entity
     * @return Base64 encoded PNG QR code with data:image/png;base64, prefix, or null if generation fails
     */
    public String generateAppointmentQrCode(Appointment appointment) {
        try {
            if (appointment == null) {
                logger.warn("Cannot generate QR code for null appointment");
                return null;
            }

            // Format appointment data for QR code
            String qrData = formatAppointmentData(appointment);

            // Generate QR code using existing utility
            String qrCode = tokenQRGenerator.generateQRCode(qrData);

            if (qrCode != null) {
                logger.info("Successfully generated QR code for appointment ID: {}", appointment.getId());
            } else {
                logger.error("Failed to generate QR code for appointment ID: {}", appointment.getId());
            }

            return qrCode;
        } catch (Exception e) {
            logger.error("Error generating QR code for appointment ID: {}", appointment.getId(), e);
            return null;
        }
    }

    /**
     * Formats appointment data into a structured string for QR code content
     *
     * @param appointment the appointment entity
     * @return formatted string containing appointment details
     */
    private String formatAppointmentData(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment cannot be null");
        }

        String appointmentId = appointment.getId() != null ? String.valueOf(appointment.getId()) : "";
        String doctorName = appointment.getDoctor() != null && appointment.getDoctor().getUser() != null 
            ? appointment.getDoctor().getUser().getFullName() : "";
        String date = appointment.getAppointmentDate() != null ? appointment.getAppointmentDate().toString() : "";
        String timeSlot = appointment.getTimeSlot() != null ? TimeUtils.formatTime(appointment.getTimeSlot()) : "";

        // Format: APPT|ID:{id}|DOCTOR:{name}|DATE:{date}|TIME:{time}
        return String.format("APPT|ID:%s|DOCTOR:%s|DATE:%s|TIME:%s",
                appointmentId, doctorName, date, timeSlot);
    }

    /**
     * Generates QR code data string without creating the actual QR image
     * Useful for testing or when only the data string is needed
     *
     * @param appointment the appointment entity
     * @return formatted appointment data string
     */
    public String generateAppointmentQrData(Appointment appointment) {
        if (appointment == null) {
            return null;
        }
        return formatAppointmentData(appointment);
    }
}