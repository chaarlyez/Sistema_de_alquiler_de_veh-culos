package com.vehiclerental.model;

/**
 * Status of a reservation.
 * Logical deletion sets it to CANCELLED; reservations are never physically removed (RN15).
 */
public enum ReservationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}
