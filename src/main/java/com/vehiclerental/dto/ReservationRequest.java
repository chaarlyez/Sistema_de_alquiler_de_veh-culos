package com.vehiclerental.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Write DTO for a back-office reservation: the employee books an existing vehicle and customer by id.
 * The cross-field rule (endDate after startDate) and overlap (RN12) are checked in the service.
 */
public record ReservationRequest(
        @NotNull Long vehicleId,
        @NotNull Long customerId,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull LocalDate endDate) {
}
