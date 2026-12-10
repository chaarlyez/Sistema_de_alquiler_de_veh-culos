package com.vehiclerental.repository;

import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    // A vehicle cannot start a new rental while it already has one in the given status (ACTIVE).
    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);

    // A customer with an active rental cannot be deactivated.
    boolean existsByCustomerIdAndStatus(Long customerId, RentalStatus status);

    // RN04: a reservation can derive into at most one rental.
    boolean existsByReservationId(Long reservationId);
}
