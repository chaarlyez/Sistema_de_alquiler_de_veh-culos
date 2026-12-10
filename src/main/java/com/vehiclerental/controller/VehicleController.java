package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiMapper;
import com.vehiclerental.dto.VehicleRequest;
import com.vehiclerental.dto.VehicleResponse;
import com.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Back-office CRUD for vehicles (E1). Removal is logical (RETIRED), never a physical delete (RN15). */
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleResponse> list() {
        return vehicleService.findAll().stream().map(ApiMapper::toVehicleResponse).toList();
    }

    @GetMapping("/{id}")
    public VehicleResponse get(@PathVariable Long id) {
        return ApiMapper.toVehicleResponse(vehicleService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return ApiMapper.toVehicleResponse(vehicleService.create(request));
    }

    @PutMapping("/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return ApiMapper.toVehicleResponse(vehicleService.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public VehicleResponse deactivate(@PathVariable Long id) {
        return ApiMapper.toVehicleResponse(vehicleService.deactivate(id));
    }

    @PatchMapping("/{id}/reactivate")
    public VehicleResponse reactivate(@PathVariable Long id) {
        return ApiMapper.toVehicleResponse(vehicleService.reactivate(id));
    }
}
