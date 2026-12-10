package com.vehiclerental.dto;

import java.math.BigDecimal;

/**
 * Read DTO for the public availability search: only what a customer needs to choose a vehicle.
 * No internal status, no license plate exposed beyond what the form needs.
 */
public record AvailableVehicleResponse(
        Long id,
        String brand,
        String model,
        Integer year,
        String type,
        BigDecimal pricePerDay) {
}
