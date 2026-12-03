package com.vehiclerental.service;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business rules for rentals: the effective use of a vehicle once the customer picks it up.
 */
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final ReservationRepository reservationRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;

    public RentalService(RentalRepository rentalRepository,
                         ReservationRepository reservationRepository,
                         VehicleRepository vehicleRepository,
                         CustomerRepository customerRepository) {
        this.rentalRepository = rentalRepository;
        this.reservationRepository = reservationRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
    }

    public List<Rental> findAll() {
        return rentalRepository.findAll();
    }

    public Rental findById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rental not found: " + id));
    }

    /** Starts a rental from an existing reservation (RN04: one rental per reservation). */
    @Transactional
    public Rental startFromReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found: " + reservationId));
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "a cancelled reservation cannot start a rental");
        }
        if (rentalRepository.existsByReservationId(reservationId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the reservation already has a rental");
        }
        Vehicle vehicle = reservation.getVehicle();
        requireVehicleAvailable(vehicle);

        Rental rental = new Rental();
        rental.setReservation(reservation);
        rental.setVehicle(vehicle);
        rental.setCustomer(reservation.getCustomer());
        return startRental(rental, vehicle);
    }

    /**
     * Starts a direct rental (no reservation). The body carries vehicle and customer by id.
     * Decision 4: if the vehicle has an upcoming reservation of another customer, it is rejected
     * unless {@code confirmed} is true.
     */
    @Transactional
    public Rental startDirect(Rental rental, boolean confirmed) {
        Vehicle vehicle = loadVehicle(rental.getVehicle());
        Customer customer = loadCustomer(rental.getCustomer());
        requireVehicleAvailable(vehicle);

        if (!confirmed) {
            List<Reservation> upcoming = reservationRepository.findUpcomingForOtherCustomers(
                    vehicle.getId(), ReservationStatus.CANCELLED, customer.getId(), LocalDate.now());
            if (!upcoming.isEmpty()) {
                LocalDate nextDate = upcoming.get(0).getStartDate();
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "the vehicle has an upcoming reservation on " + nextDate + "; resend with confirmed=true to proceed");
            }
        }

        rental.setReservation(null);
        rental.setVehicle(vehicle);
        rental.setCustomer(customer);
        return startRental(rental, vehicle);
    }

    /** Finishes an active rental, computing the amount (decision 7: at least one day). */
    @Transactional
    public Rental finish(Long id) {
        Rental rental = findById(id);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only an ACTIVE rental can be finished");
        }
        LocalDateTime end = LocalDateTime.now();
        rental.setActualEndDate(end);
        rental.setTotalAmount(computeAmount(rental.getActualStartDate(), end, rental.getVehicle().getPricePerDay()));
        rental.setStatus(RentalStatus.FINISHED);

        releaseVehicle(rental.getVehicle());
        return rentalRepository.save(rental);
    }

    /** Voids an active rental (RN18: no return date nor amount). */
    @Transactional
    public Rental voidRental(Long id) {
        Rental rental = findById(id);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only an ACTIVE rental can be voided");
        }
        rental.setActualEndDate(null);
        rental.setTotalAmount(null);
        rental.setStatus(RentalStatus.VOIDED);

        releaseVehicle(rental.getVehicle());
        return rentalRepository.save(rental);
    }

    // ---- helpers ----

    private Rental startRental(Rental rental, Vehicle vehicle) {
        rental.setActualStartDate(LocalDateTime.now());
        rental.setStatus(RentalStatus.ACTIVE);
        vehicle.setStatus(VehicleStatus.RENTED);
        vehicleRepository.save(vehicle);
        return rentalRepository.save(rental);
    }

    private void requireVehicleAvailable(Vehicle vehicle) {
        // Decision 5: only an AVAILABLE vehicle can start a rental.
        if (vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the vehicle is not available to rent");
        }
        // A vehicle cannot have two active rentals at once.
        if (rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the vehicle already has an active rental");
        }
    }

    private void releaseVehicle(Vehicle vehicle) {
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicleRepository.save(vehicle);
    }

    /** Decision 7 / RN13: at least one day is charged; partial days round up. */
    private BigDecimal computeAmount(LocalDateTime start, LocalDateTime end, BigDecimal pricePerDay) {
        long hours = Duration.between(start, end).toHours();
        long days = hours / 24;
        if (hours % 24 != 0) {
            days++;
        }
        if (days < 1) {
            days = 1;
        }
        return pricePerDay.multiply(BigDecimal.valueOf(days));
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
