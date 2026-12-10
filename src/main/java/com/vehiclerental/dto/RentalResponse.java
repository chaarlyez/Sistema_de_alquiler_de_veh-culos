package com.vehiclerental.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read DTO for a rental (back-office). */
public record RentalResponse(
        Long id,
        Long vehicleId,
        String vehicleLabel,
        Long customerId,
        String customerName,
        Long reservationId,
        LocalDateTime actualStartDate,
        LocalDateTime actualEndDate,
        String status,
        BigDecimal totalAmount) {
}
