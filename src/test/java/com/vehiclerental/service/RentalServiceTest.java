package com.vehiclerental.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vehiclerental.dto.RentalRequest;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock private RentalRepository rentalRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private VehicleRepository vehicleRepository;
    @Mock private CustomerRepository customerRepository;
    @InjectMocks private RentalService service;

    private Vehicle vehicle(Long id, VehicleStatus status, String pricePerDay) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setStatus(status);
        v.setPricePerDay(new BigDecimal(pricePerDay));
        return v;
    }

    private Customer customer(Long id) {
        Customer c = new Customer();
        c.setId(id);
        return c;
    }

    private void echoSavedRental() {
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // RN13 / decision 7: at least one day is charged and partial days round up.
    @Test
    void finish_computesAmountRoundingUpPartialDays_andReleasesVehicle() {
        Vehicle v = vehicle(1L, VehicleStatus.RENTED, "80000");
        Rental rental = new Rental();
        rental.setVehicle(v);
        rental.setStatus(RentalStatus.ACTIVE);
        // 50 hours => 2 full days + 2 hours => rounds up to 3 days.
        rental.setActualStartDate(LocalDateTime.now().minusHours(50));
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        echoSavedRental();

        Rental result = service.finish(10L);

        assertThat(result.getStatus()).isEqualTo(RentalStatus.FINISHED);
        assertThat(result.getTotalAmount()).isEqualByComparingTo("240000"); // 3 * 80000
        assertThat(result.getActualEndDate()).isNotNull();
        assertThat(v.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    @Test
    void finish_nonActiveRental_throwsBadRequest() {
        Rental rental = new Rental();
        rental.setStatus(RentalStatus.FINISHED);
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));

        assertThatThrownBy(() -> service.finish(10L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // RN18: a voided rental keeps no return date nor amount.
    @Test
    void voidRental_clearsAmountAndReleasesVehicle() {
        Vehicle v = vehicle(1L, VehicleStatus.RENTED, "80000");
        Rental rental = new Rental();
        rental.setVehicle(v);
        rental.setStatus(RentalStatus.ACTIVE);
        rental.setTotalAmount(new BigDecimal("1"));
        when(rentalRepository.findById(10L)).thenReturn(Optional.of(rental));
        echoSavedRental();

        Rental result = service.voidRental(10L);

        assertThat(result.getStatus()).isEqualTo(RentalStatus.VOIDED);
        assertThat(result.getTotalAmount()).isNull();
        assertThat(result.getActualEndDate()).isNull();
        assertThat(v.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    // RN14: a vehicle that is not AVAILABLE cannot start a rental.
    @Test
    void startDirect_vehicleNotAvailable_throwsBadRequest() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.MAINTENANCE, "80000")));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));

        assertThatThrownBy(() -> service.startDirect(new RentalRequest(1L, 2L), false))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // RN14: a vehicle with an active rental cannot start another one.
    @Test
    void startDirect_vehicleWithActiveRental_throwsConflict() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE, "80000")));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> service.startDirect(new RentalRequest(1L, 2L), false))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    // Decision 4: an upcoming reservation of another customer blocks a direct rental unless confirmed.
    @Test
    void startDirect_upcomingReservationOfOtherCustomer_throwsConflictUnlessConfirmed() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE, "80000")));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);
        Reservation upcoming = new Reservation();
        upcoming.setStartDate(java.time.LocalDate.now().plusDays(2));
        when(reservationRepository.findUpcomingForOtherCustomers(eq(1L), any(), eq(2L), any()))
                .thenReturn(List.of(upcoming));

        assertThatThrownBy(() -> service.startDirect(new RentalRequest(1L, 2L), false))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void startDirect_success_setsVehicleRented() {
        Vehicle v = vehicle(1L, VehicleStatus.AVAILABLE, "80000");
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(v));
        when(customerRepository.findById(2L)).thenReturn(Optional.of(customer(2L)));
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);
        when(reservationRepository.findUpcomingForOtherCustomers(eq(1L), any(), eq(2L), any())).thenReturn(List.of());
        echoSavedRental();

        Rental result = service.startDirect(new RentalRequest(1L, 2L), false);

        assertThat(result.getStatus()).isEqualTo(RentalStatus.ACTIVE);
        assertThat(v.getStatus()).isEqualTo(VehicleStatus.RENTED);
        verify(vehicleRepository).save(v);
    }

    @Test
    void startFromReservation_cancelled_throwsBadRequest() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.CANCELLED);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> service.startFromReservation(5L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void startFromReservation_alreadyHasRental_throwsConflict() {
        Reservation r = new Reservation();
        r.setStatus(ReservationStatus.CONFIRMED);
        when(reservationRepository.findById(5L)).thenReturn(Optional.of(r));
        when(rentalRepository.existsByReservationId(5L)).thenReturn(true);

        assertThatThrownBy(() -> service.startFromReservation(5L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(rentalRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.NOT_FOUND);
    }
}
