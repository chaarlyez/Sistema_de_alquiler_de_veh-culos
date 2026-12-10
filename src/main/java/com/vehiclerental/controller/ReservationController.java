package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiMapper;
import com.vehiclerental.dto.ReservationRequest;
import com.vehiclerental.dto.ReservationResponse;
import com.vehiclerental.service.ReservationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponse> list() {
        return reservationService.findAll().stream().map(ApiMapper::toReservationResponse).toList();
    }

    @GetMapping("/{id}")
    public ReservationResponse get(@PathVariable Long id) {
        return ApiMapper.toReservationResponse(reservationService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return ApiMapper.toReservationResponse(reservationService.create(request));
    }

    @PatchMapping("/{id}/confirm")
    public ReservationResponse confirm(@PathVariable Long id) {
        return ApiMapper.toReservationResponse(reservationService.confirm(id));
    }

    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        return ApiMapper.toReservationResponse(reservationService.cancel(id));
    }
}
