package com.vehiclerental.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Read DTO for a vehicle (back-office). */
public record VehicleResponse(
        Long id,
        String licensePlate,
        String brand,
        String model,
        Integer year,
        String type,
        String status,
        BigDecimal pricePerDay,
        LocalDateTime deactivatedAt) {
}
