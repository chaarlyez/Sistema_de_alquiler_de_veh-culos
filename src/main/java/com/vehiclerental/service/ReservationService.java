package com.vehiclerental.service;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business rules for reservations: a customer books a vehicle for a date range.
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              VehicleRepository vehicleRepository,
                              CustomerRepository customerRepository,
                              RentalRepository rentalRepository) {
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found: " + id));
    }

    /**
     * Creates a PENDING reservation after validating dates, vehicle state and availability.
     * The request body carries the vehicle and customer by id (e.g. {"vehicle":{"id":1}, ...}).
     */
    @Transactional
    public Reservation create(Reservation reservation) {
        Vehicle vehicle = loadVehicle(reservation.getVehicle());
        Customer customer = loadCustomer(reservation.getCustomer());

        LocalDate startDate = reservation.getStartDate();
        LocalDate endDate = reservation.getEndDate();
        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate and endDate are required");
        }
        // RF26: the end must be after the start.
        if (!endDate.isAfter(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endDate must be after startDate");
        }
        // Decision 9: a reservation cannot start in the past.
        if (startDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate cannot be before today");
        }
        // Decision 6: a vehicle in maintenance (or retired) cannot be reserved in the MVP.
        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE || vehicle.getStatus() == VehicleStatus.RETIRED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the vehicle cannot be reserved (maintenance or retired)");
        }
        // RN12: no overlapping non-cancelled reservation for the same vehicle.
        if (reservationRepository.existsOverlapping(vehicle.getId(), ReservationStatus.CANCELLED, startDate, endDate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the vehicle is already reserved for those dates");
        }

        reservation.setVehicle(vehicle);
        reservation.setCustomer(customer);
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation confirm(Long id) {
        Reservation reservation = findById(id);
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only a PENDING reservation can be confirmed");
        }
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation cancel(Long id) {
        Reservation reservation = findById(id);
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the reservation is already cancelled");
        }
        // A reservation that already became a rental cannot be cancelled (mockup: cancelar-bloqueada).
        if (rentalRepository.existsByReservationId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the reservation already has a rental and cannot be cancelled");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    private Vehicle loadVehicle(Vehicle ref) {
        if (ref == null || ref.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vehicle id is required");
        }
        return vehicleRepository.findById(ref.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + ref.getId()));
    }

    private Customer loadCustomer(Customer ref) {
        if (ref == null || ref.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customer id is required");
        }
        return customerRepository.findById(ref.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + ref.getId()));
    }
}
