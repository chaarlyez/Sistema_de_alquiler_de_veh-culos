package com.vehiclerental.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Write DTO to start a direct rental (no reservation): the employee picks an existing vehicle and
 * customer by id. The actual start date, status and amount are set by the server, never by the client.
 */
public record RentalRequest(
        @NotNull Long vehicleId,
        @NotNull Long customerId) {
}
