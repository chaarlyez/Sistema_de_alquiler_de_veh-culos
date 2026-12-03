package com.vehiclerental.controller;

import com.vehiclerental.model.Rental;
import com.vehiclerental.service.RentalService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public List<Rental> list() {
        return rentalService.findAll();
    }

    @GetMapping("/{id}")
    public Rental get(@PathVariable Long id) {
        return rentalService.findById(id);
    }

    // Starts a rental from an existing reservation.
    @PostMapping("/from-reservation/{reservationId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Rental startFromReservation(@PathVariable Long reservationId) {
        return rentalService.startFromReservation(reservationId);
    }

    // Starts a direct rental. Body carries vehicle and customer by id.
    // confirmed=true proceeds despite an upcoming reservation of another customer (decision 4).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Rental startDirect(@RequestBody Rental rental,
                              @RequestParam(defaultValue = "false") boolean confirmed) {
        return rentalService.startDirect(rental, confirmed);
    }

    @PostMapping("/{id}/finish")
    public Rental finish(@PathVariable Long id) {
        return rentalService.finish(id);
    }

    @PostMapping("/{id}/void")
    public Rental voidRental(@PathVariable Long id) {
        return rentalService.voidRental(id);
    }
}
