package com.vehiclerental.dto;

/**
 * Read DTO for a customer (back-office only). The public form never receives this: it would expose
 * personal data (document, email, phone) of every customer (SEC-02).
 */
public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String documentNumber,
        String email,
        String phone,
        boolean active) {
}
