package com.vehiclerental.service;

import com.vehiclerental.dto.CustomerRequest;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * CRUD and logical removal of customers (E2). Shared entity: this module is built on top of the
 * core {@code Customer} entity.
 */
@Service
public class CustomerService {

    private static final List<ReservationStatus> BLOCKING_RESERVATIONS =
            List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;
    private final RentalRepository rentalRepository;

    public CustomerService(CustomerRepository customerRepository,
                           ReservationRepository reservationRepository,
                           RentalRepository rentalRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
        this.rentalRepository = rentalRepository;
    }

    /** Back-office list: hides deactivated customers (RN15). */
    public List<Customer> findAll() {
        return customerRepository.findByActiveTrue();
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
    }

    @Transactional
    public Customer create(CustomerRequest request) {
        customerRepository.findByDocumentNumber(request.documentNumber()).ifPresent(c -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "a customer with that document already exists");
        });
        Customer customer = new Customer();
        apply(request, customer);
        customer.setActive(true);
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer update(Long id, CustomerRequest request) {
        Customer customer = findById(id);
        if (!customer.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "an inactive customer cannot be edited; reactivate it first");
        }
        // If the document changes, it must not collide with another customer.
        customerRepository.findByDocumentNumber(request.documentNumber()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "another customer already uses that document");
            }
        });
        apply(request, customer);
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer deactivate(Long id) {
        Customer customer = findById(id);
        if (!customer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the customer is already inactive");
        }
        if (reservationRepository.existsByCustomerIdAndStatusIn(id, BLOCKING_RESERVATIONS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the customer has pending or confirmed reservations");
        }
        if (rentalRepository.existsByCustomerIdAndStatus(id, RentalStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "the customer has an active rental");
        }
        customer.setActive(false);
        customer.setDeactivatedAt(LocalDateTime.now());
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer reactivate(Long id) {
        Customer customer = findById(id);
        if (customer.isActive()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "the customer is already active");
        }
        customer.setActive(true);
        customer.setDeactivatedAt(null);
        return customerRepository.save(customer);
    }

    private void apply(CustomerRequest request, Customer customer) {
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setDocumentNumber(request.documentNumber());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
    }
}
