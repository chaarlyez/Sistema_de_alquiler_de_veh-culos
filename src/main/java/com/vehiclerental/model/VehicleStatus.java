package com.vehiclerental.model;

/**
 * Status of a vehicle.
 * Logical deletion sets it to RETIRED; vehicles are never physically removed (RN15).
 */
public enum VehicleStatus {
    AVAILABLE,
    RENTED,
    MAINTENANCE,
    RETIRED
}
