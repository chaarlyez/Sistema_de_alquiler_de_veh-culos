package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiMapper;
import com.vehiclerental.dto.AvailableVehicleResponse;
import com.vehiclerental.dto.PublicReservationRequest;
import com.vehiclerental.dto.PublicReservationResponse;
import com.vehiclerental.service.ReservationService;
import jakarta.validation.Valid;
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
 * Rate limited per IP by RateLimitFilter (SEC-03); responses are neutral DTOs that never expose
 * other customers' data nor whether a document already exists (SEC-02).
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ReservationService reservationService;

    public PublicController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/available-vehicles")
    public List<AvailableVehicleResponse> availableVehicles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return reservationService.findAvailableVehicles(startDate, endDate).stream()
                .map(ApiMapper::toAvailableVehicleResponse).toList();
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public PublicReservationResponse reserve(@Valid @RequestBody PublicReservationRequest request) {
        return ApiMapper.toPublicReservationResponse(reservationService.createPublic(request));
    }
}
