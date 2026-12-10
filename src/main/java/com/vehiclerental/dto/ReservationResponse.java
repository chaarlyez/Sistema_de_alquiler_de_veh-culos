package com.vehiclerental.dto;

import java.time.LocalDate;

/** Read DTO for a reservation (back-office). Exposes the related ids and a short vehicle label. */
public record ReservationResponse(
        Long id,
        Long vehicleId,
        String vehicleLabel,
        Long customerId,
        String customerName,
        LocalDate startDate,
        LocalDate endDate,
        String status) {
}
