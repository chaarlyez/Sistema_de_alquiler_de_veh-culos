package com.vehiclerental.model;

/**
 * Status of a rental.
 * Logical deletion sets it to VOIDED; rentals are never physically removed (RN15).
 */
public enum RentalStatus {
    ACTIVE,
    FINISHED,
    VOIDED
}
