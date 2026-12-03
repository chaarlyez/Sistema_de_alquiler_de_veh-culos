package com.vehiclerental.controller;

import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.ReservationService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public endpoints used by the customer reservation form (E5). No authentication (MVP).
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ReservationService reservationService;

    public PublicController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/available-vehicles")
    public List<Vehicle> availableVehicles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reservationService.findAvailableVehicles(startDate, endDate);
    }

    // Body carries the customer data and the vehicle by id, e.g.
    // {"vehicle":{"id":1},"customer":{"firstName":"...","documentNumber":"..."},"startDate":"...","endDate":"..."}.
    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserve(@RequestBody Reservation reservation) {
        return reservationService.createPublic(reservation);
    }
}
