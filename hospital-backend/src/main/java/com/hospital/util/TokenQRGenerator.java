package com.hospital.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class TokenQRGenerator {
    private static final Logger logger = LoggerFactory.getLogger(TokenQRGenerator.class);
    private static final String TOKEN_PREFIX = "HOSP";
    private static final int QR_SIZE = 300;

    /**
     * Generates a unique appointment token
     * Format: HOSP-YYYY-XXXX where XXXX is sequential
     */
    public String generateAppointmentToken(Long appointmentId) {
        try {
            LocalDateTime now = LocalDateTime.now();
            String year = String.valueOf(now.getYear());
            String sequence = String.format("%04d", (appointmentId % 10000));
            String token = TOKEN_PREFIX + "-" + year + "-" + sequence;
            logger.info("Generated appointment token: {}", token);
            return token;
        } catch (Exception e) {
            logger.error("Error generating appointment token", e);
            return TOKEN_PREFIX + "-" + System.currentTimeMillis();
        }
    }

    /**
     * Generates a queue number for a specific doctor and date
     * Format: DOC-DDMonYYYY-XXXX
     */
    public String generateQueueNumber(Long doctorId, String dateStr, Integer queueSequence) {
        try {
            String queueNum = String.format("DOC-%s-%04d", dateStr, (queueSequence % 10000));
            logger.info("Generated queue number: {}", queueNum);
            return queueNum;
        } catch (Exception e) {
            logger.error("Error generating queue number", e);
            return "DOC-" + System.nanoTime();
        }
    }

    /**
     * Generates QR code as Base64 encoded PNG
     * QR contains: appointment token + queue number
     */
    public String generateQRCode(String data) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    data,
                    BarcodeFormat.QR_CODE,
                    QR_SIZE,
                    QR_SIZE
            );

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
            byte[] pngData = pngOutputStream.toByteArray();

            String base64QR = Base64.getEncoder().encodeToString(pngData);
            logger.info("Generated QR code for data: {}", data);
            return "data:image/png;base64," + base64QR;
        } catch (Exception e) {
            logger.error("Error generating QR code", e);
            return null;
        }
    }

    /**
     * Generates unique ID
     */
    public String generateUniqueId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generates complete appointment data for QR
     */
    public String generateAppointmentQRData(Long appointmentId, String doctorName, String patientName, String date, String time) {
        String token = generateAppointmentToken(appointmentId);
        return String.format(
                "APPT_ID:%d|TOKEN:%s|DOCTOR:%s|PATIENT:%s|DATE:%s|TIME:%s",
                appointmentId, token, doctorName, patientName, date, time
        );
    }
}
