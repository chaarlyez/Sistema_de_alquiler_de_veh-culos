package com.vehiclerental.dto;

import java.time.LocalDate;

/**
 * Neutral read DTO for a public reservation. On purpose it does NOT echo customer data nor reveal
 * whether the document already existed: the response is identical for a new or a returning customer,
 * so the form cannot be used to enumerate customers (SEC-02, decision registered in Fase 5).
 */
public record PublicReservationResponse(
        Long id,
        String vehicleLabel,
        LocalDate startDate,
        LocalDate endDate,
        String status) {
}
