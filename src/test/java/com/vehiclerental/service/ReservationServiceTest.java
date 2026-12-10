package com.vehiclerental.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vehiclerental.dto.PublicReservationRequest;
import com.vehiclerental.dto.ReservationRequest;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private RentalRepository rentalRepository;
    @InjectMocks private ReservationService service;

    private Vehicle vehicle(Long id, VehicleStatus status) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setStatus(status);
        return v;
    }

    private Customer customer(Long id) {
        Customer c = new Customer();
        c.setId(id);
        c.setActive(true);
        return c;
    }

    private void echoSavedReservation() {
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void create_withValidRequest_savesPendingReservation() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));
        when(reservationRepository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(false);
        echoSavedReservation();

        Reservation result = service.create(new ReservationRequest(1L, 2L,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.PENDING);
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void create_withOverlap_throwsConflict() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));
        when(reservationRepository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.create(new ReservationRequest(1L, 2L,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3))))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void create_withStartDateInThePast_throwsBadRequest() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));

        assertThatThrownBy(() -> service.create(new ReservationRequest(1L, 2L,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(3))))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_whenVehicleInMaintenance_throwsBadRequest() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.MAINTENANCE)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));

        assertThatThrownBy(() -> service.create(new ReservationRequest(1L, 2L,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3))))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void create_whenEndNotAfterStart_throwsBadRequest() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));

        assertThatThrownBy(() -> service.create(new ReservationRequest(1L, 2L,
                LocalDate.now().plusDays(3), LocalDate.now().plusDays(3))))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void confirm_pendingReservation_becomesConfirmed() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));
        echoSavedReservation();

        assertThat(service.confirm(5L).getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @Test
    void confirm_nonPendingReservation_throwsBadRequest() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> service.confirm(5L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void cancel_reservationWithRental_throwsConflict() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));
        when(rentalRepository.existsByReservationId(5L)).thenReturn(true);

        assertThatThrownBy(() -> service.cancel(5L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void cancel_alreadyCancelled_throwsBadRequest() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> service.cancel(5L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createPublic_newDocument_createsAndReusesCustomer() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findByDocumentNumber("30111222")).thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));
        when(reservationRepository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(false);
        echoSavedReservation();

        Reservation result = service.createPublic(new PublicReservationRequest(1L,
                "Lucia", "Fernandez", "30111222", "l@e.com", "123",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));

        assertThat(result.getStatus()).isEqualTo(ReservationStatus.PENDING);
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createPublic_existingInactiveCustomer_isReactivated() {
        Customer inactive = customer(7L);
        inactive.setActive(false);
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(customerRepository.findByDocumentNumber("30111222")).thenReturn(Optional.of(inactive));
        when(reservationRepository.existsOverlapping(eq(1L), any(), any(), any())).thenReturn(false);
        echoSavedReservation();

        service.createPublic(new PublicReservationRequest(1L,
                "Lucia", "Fernandez", "30111222", null, null,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(3)));

        assertThat(inactive.isActive()).isTrue();
        verify(customerRepository, never()).save(any());
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(reservationRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.NOT_FOUND);
    }
}
