package com.vehiclerental.service;

import com.vehiclerental.dto.VehicleRequest;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * CRUD and logical removal of vehicles (E1). Shared entity: this module is built on top of the
 * core {@code Vehicle} entity defined with the reservations/rentals core.
 */
@Service
public class VehicleService {

    private static final List<ReservationStatus> BLOCKING_RESERVATIONS =
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

    private final VehicleRepository vehicleRepository;
    private final ReservationRepository reservationRepository;
    private final RentalRepository rentalRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          ReservationRepository reservationRepository,
                          RentalRepository rentalRepository) {
        this.vehicleRepository = vehicleRepository;
        this.reservationRepository = reservationRepository;
        this.rentalRepository = rentalRepository;
    }

    /** Back-office list: hides retired vehicles (RN15). */
    public List<Vehicle> findAll() {
        return vehicleRepository.findByStatusNot(VehicleStatus.RETIRED);
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + id));
    }

    @Transactional
    public Vehicle create(VehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        apply(request, vehicle);
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle update(Long id, VehicleRequest request) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() == VehicleStatus.RETIRED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "a retired vehicle cannot be edited; reactivate it first");
        }
        apply(request, vehicle);
        return vehicleRepository.save(vehicle);
    }

    /** Logical removal (RN15 -> RETIRED). RF46: blocked if the vehicle is still committed. */
    @Transactional
    public Vehicle deactivate(Long id) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() == VehicleStatus.RETIRED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the vehicle is already retired");
        }
        if (reservationRepository.existsByVehicleIdAndStatusIn(id, BLOCKING_RESERVATIONS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the vehicle has pending or confirmed reservations");
        }
        if (rentalRepository.existsByVehicleIdAndStatus(id, RentalStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the vehicle has an active rental");
        }
        vehicle.setStatus(VehicleStatus.RETIRED);
        vehicle.setDeactivatedAt(LocalDateTime.now());
        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle reactivate(Long id) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() != VehicleStatus.RETIRED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "only a retired vehicle can be reactivated");
        }
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        vehicle.setDeactivatedAt(null);
        return vehicleRepository.save(vehicle);
    }

    private void apply(VehicleRequest request, Vehicle vehicle) {
        vehicle.setLicensePlate(request.licensePlate());
        vehicle.setBrand(request.brand());
        vehicle.setModel(request.model());
        vehicle.setYear(request.year());
        vehicle.setType(request.type());
        vehicle.setPricePerDay(request.pricePerDay());
    }
}
