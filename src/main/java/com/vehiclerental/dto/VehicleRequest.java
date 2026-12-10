package com.vehiclerental.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * Write DTO for a vehicle. Only these fields are accepted from the client; internal fields
 * (id, status, deactivatedAt, timestamps) are set by the server (prevents mass assignment, SEC-02).
 */
public record VehicleRequest(
        @NotBlank String licensePlate,
        @NotBlank String brand,
        @NotBlank String model,
        @NotNull @Min(1950) @Max(2100) Integer year,
        @NotBlank String type,
        @NotNull @Positive BigDecimal pricePerDay) {
}
