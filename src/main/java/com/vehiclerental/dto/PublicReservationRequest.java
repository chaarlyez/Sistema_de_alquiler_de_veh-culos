package com.vehiclerental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Write DTO for the public reservation form (E5): the customer sends their own basic data plus the
 * chosen vehicle id and the date range. The server reuses or creates the customer (decision 12).
 */
public record PublicReservationRequest(
        @NotNull Long vehicleId,
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Pattern(regexp = "\\d+", message = "document number must contain digits only")
        @Size(max = 20) String documentNumber,
        @Email @Size(max = 100) String email,
        @Size(max = 20) String phone,
        @NotNull @FutureOrPresent LocalDate startDate,
        @NotNull LocalDate endDate) {
}
