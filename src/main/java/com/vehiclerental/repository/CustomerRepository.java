package com.vehiclerental.repository;

import com.vehiclerental.model.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Used by the public reservation form to reuse an existing customer by document (E5, decision 12).
    Optional<Customer> findByDocumentNumber(String documentNumber);
}
