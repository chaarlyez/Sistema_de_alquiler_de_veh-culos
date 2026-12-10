package com.vehiclerental.controller;

import com.vehiclerental.dto.ApiMapper;
import com.vehiclerental.dto.CustomerRequest;
import com.vehiclerental.dto.CustomerResponse;
import com.vehiclerental.service.CustomerService;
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

/**
 * Back-office CRUD for customers (E2). Returns full customer data including PII (document, email,
 * phone) because it is the employee's back-office; the public form never reaches these endpoints.
 * Removal is logical (active=false), never a physical delete (RN15).
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerResponse> list() {
        return customerService.findAll().stream().map(ApiMapper::toCustomerResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return ApiMapper.toCustomerResponse(customerService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        return ApiMapper.toCustomerResponse(customerService.create(request));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return ApiMapper.toCustomerResponse(customerService.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    public CustomerResponse deactivate(@PathVariable Long id) {
        return ApiMapper.toCustomerResponse(customerService.deactivate(id));
    }

    @PatchMapping("/{id}/reactivate")
    public CustomerResponse reactivate(@PathVariable Long id) {
        return ApiMapper.toCustomerResponse(customerService.reactivate(id));
    }
}
