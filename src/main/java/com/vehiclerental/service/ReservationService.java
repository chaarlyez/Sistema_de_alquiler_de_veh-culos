package com.vehiclerental.service;

import com.vehiclerental.dto.PublicReservationRequest;
import com.vehiclerental.dto.ReservationRequest;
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
 * Overlap (RN12) is checked here and also enforced by the database (EXCLUDE constraint), so two
 * concurrent requests cannot both succeed (the second fails the unique/exclusion constraint).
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

    /** Vehicles available to reserve for the given range (public form, E5). */
    public List<Vehicle> findAvailableVehicles(LocalDate startDate, LocalDate endDate) {
        requireValidRange(startDate, endDate);
        return vehicleRepository.findAvailable(VehicleStatus.AVAILABLE, ReservationStatus.CANCELLED, startDate, endDate);
    }

    /** Creates a PENDING reservation for an existing customer (back-office). */
    @Transactional
    public Reservation create(ReservationRequest request) {
        Vehicle vehicle = loadVehicle(request.vehicleId());
        Customer customer = loadCustomer(request.customerId());
        return persist(vehicle, customer, request.startDate(), request.endDate());
    }

    /**
     * Public reservation (E5): the body carries the customer data (not an id) and the vehicle by id.
     * Decision 12: creating or reactivating the customer and saving the reservation happen in a single
     * transaction, so a failed reservation never leaves a half-created customer behind.
     */
    @Transactional
    public Reservation createPublic(PublicReservationRequest request) {
        Customer customer = resolveCustomer(request);
        Vehicle vehicle = loadVehicle(request.vehicleId());
        return persist(vehicle, customer, request.startDate(), request.endDate());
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

    // ---- shared logic ----

    private Reservation persist(Vehicle vehicle, Customer customer, LocalDate startDate, LocalDate endDate) {
        validate(vehicle, startDate, endDate);
        Reservation reservation = new Reservation();
        reservation.setVehicle(vehicle);
        reservation.setCustomer(customer);
        reservation.setStartDate(startDate);
        reservation.setEndDate(endDate);
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
    }

    private void validate(Vehicle vehicle, LocalDate startDate, LocalDate endDate) {
        requireValidRange(startDate, endDate);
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
    }

    private void requireValidRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "startDate and endDate are required");
        }
        // RF26: the end must be after the start.
        if (!endDate.isAfter(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endDate must be after startDate");
        }
    }

    /** Reuses an existing customer by document (reactivating it if inactive) or creates a new one. */
    private Customer resolveCustomer(PublicReservationRequest request) {
        return customerRepository.findByDocumentNumber(request.documentNumber())
                .map(existing -> {
                    // Reactivate if it was logically removed (RN15).
                    if (!existing.isActive()) {
                        existing.setActive(true);
                        existing.setDeactivatedAt(null);
                    }
                    return existing;
                })
                .orElseGet(() -> {
                    Customer created = new Customer();
                    created.setFirstName(request.firstName());
                    created.setLastName(request.lastName());
                    created.setDocumentNumber(request.documentNumber());
                    created.setEmail(request.email());
                    created.setPhone(request.phone());
                    created.setActive(true);
                    return customerRepository.save(created);
                });
    }

    private Vehicle loadVehicle(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + id));
    }

    private Customer loadCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
    }
}
