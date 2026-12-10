package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiMapper;
import com.vehiclerental.dto.RentalRequest;
import com.vehiclerental.dto.RentalResponse;
import com.vehiclerental.service.RentalService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
    public List<RentalResponse> list() {
        return rentalService.findAll().stream().map(ApiMapper::toRentalResponse).toList();
    }

    @GetMapping("/{id}")
    public RentalResponse get(@PathVariable Long id) {
        return ApiMapper.toRentalResponse(rentalService.findById(id));
    }

    // Starts a rental from an existing reservation.
    @PostMapping("/from-reservation/{reservationId}")
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse startFromReservation(@PathVariable Long reservationId) {
        return ApiMapper.toRentalResponse(rentalService.startFromReservation(reservationId));
    }

    // Starts a direct rental. Body carries vehicle and customer by id.
    // confirmed=true proceeds despite an upcoming reservation of another customer (decision 4).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse startDirect(@Valid @RequestBody RentalRequest request,
                                      @RequestParam(defaultValue = "false") boolean confirmed) {
        return ApiMapper.toRentalResponse(rentalService.startDirect(request, confirmed));
    }

    @PatchMapping("/{id}/finish")
    public RentalResponse finish(@PathVariable Long id) {
        return ApiMapper.toRentalResponse(rentalService.finish(id));
    }

    @PatchMapping("/{id}/void")
    public RentalResponse voidRental(@PathVariable Long id) {
        return ApiMapper.toRentalResponse(rentalService.voidRental(id));
    }
}
