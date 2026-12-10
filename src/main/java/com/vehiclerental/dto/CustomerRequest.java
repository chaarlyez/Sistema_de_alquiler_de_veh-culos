package com.vehiclerental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Write DTO for a customer. Internal fields (id, active, deactivatedAt, timestamps) are set by
 * the server, not by the client (prevents mass assignment, SEC-02).
 */
public record CustomerRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        // Decision 11: the document must contain digits only.
        @NotBlank @Pattern(regexp = "\\d+", message = "document number must contain digits only")
        @Size(max = 20) String documentNumber,
        @Email @Size(max = 100) String email,
        @Size(max = 20) String phone) {
}
