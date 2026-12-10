package com.vehiclerental.dto;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.Vehicle;

/**
 * Maps entities to response DTOs. Plain static methods: no framework magic, easy to read.
 * Keeping the mapping in one place makes sure no endpoint serializes an entity by accident.
 */
public final class ApiMapper {

    private ApiMapper() {
    }

    public static VehicleResponse toVehicleResponse(Vehicle v) {
        return new VehicleResponse(
                v.getId(), v.getLicensePlate(), v.getBrand(), v.getModel(), v.getYear(),
                v.getType(), v.getStatus().name(), v.getPricePerDay(), v.getDeactivatedAt());
    }

    public static AvailableVehicleResponse toAvailableVehicleResponse(Vehicle v) {
        return new AvailableVehicleResponse(
                v.getId(), v.getBrand(), v.getModel(), v.getYear(), v.getType(), v.getPricePerDay());
    }

    public static CustomerResponse toCustomerResponse(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getFirstName(), c.getLastName(), c.getDocumentNumber(),
                c.getEmail(), c.getPhone(), c.isActive());
    }

    public static ReservationResponse toReservationResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getVehicle().getId(), vehicleLabel(r.getVehicle()),
                r.getCustomer().getId(), customerName(r.getCustomer()),
                r.getStartDate(), r.getEndDate(), r.getStatus().name());
    }

    public static PublicReservationResponse toPublicReservationResponse(Reservation r) {
        return new PublicReservationResponse(
                r.getId(), vehicleLabel(r.getVehicle()),
                r.getStartDate(), r.getEndDate(), r.getStatus().name());
    }

    public static RentalResponse toRentalResponse(Rental r) {
        return new RentalResponse(
                r.getId(),
                r.getVehicle().getId(), vehicleLabel(r.getVehicle()),
                r.getCustomer().getId(), customerName(r.getCustomer()),
                r.getReservation() != null ? r.getReservation().getId() : null,
                r.getActualStartDate(), r.getActualEndDate(),
                r.getStatus().name(), r.getTotalAmount());
    }

    private static String vehicleLabel(Vehicle v) {
        return v.getBrand() + " " + v.getModel() + " (" + v.getLicensePlate() + ")";
    }

    private static String customerName(Customer c) {
        return c.getFirstName() + " " + c.getLastName();
    }
}
