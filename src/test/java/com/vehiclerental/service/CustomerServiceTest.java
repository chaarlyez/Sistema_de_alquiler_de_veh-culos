package com.vehiclerental.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.vehiclerental.dto.CustomerRequest;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock private CustomerRepository customerRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private RentalRepository rentalRepository;
    @InjectMocks private CustomerService service;

    private Customer customer(Long id, boolean active) {
        Customer c = new Customer();
        c.setId(id);
        c.setActive(active);
        return c;
    }

    private CustomerRequest request() {
        return new CustomerRequest("Lucia", "Fernandez", "30111222", "l@e.com", "123");
    }

    @Test
    void create_withDuplicateDocument_throwsConflict() {
        when(customerRepository.findByDocumentNumber("30111222")).thenReturn(Optional.of(customer(9L, true)));
        assertThatThrownBy(() -> service.create(request()))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void create_newDocument_savesActiveCustomer() {
        when(customerRepository.findByDocumentNumber("30111222")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));
        Customer result = service.create(request());
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void deactivate_withBlockingReservation_throwsConflict() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer(1L, true)));
        when(reservationRepository.existsByCustomerIdAndStatusIn(anyLong(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.deactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deactivate_withActiveRental_throwsConflict() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer(1L, true)));
        when(reservationRepository.existsByCustomerIdAndStatusIn(anyLong(), any())).thenReturn(false);
        when(rentalRepository.existsByCustomerIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> service.deactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deactivate_success_setsInactiveWithDate() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer(1L, true)));
        when(reservationRepository.existsByCustomerIdAndStatusIn(anyLong(), any())).thenReturn(false);
        when(rentalRepository.existsByCustomerIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        Customer result = service.deactivate(1L);

        assertThat(result.isActive()).isFalse();
        assertThat(result.getDeactivatedAt()).isNotNull();
    }

    @Test
    void reactivate_alreadyActive_throwsBadRequest() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer(1L, true)));
        assertThatThrownBy(() -> service.reactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
