package com.vehiclerental.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import com.vehiclerental.dto.VehicleRequest;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.ReservationRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock private VehicleRepository vehicleRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private RentalRepository rentalRepository;
    @InjectMocks private VehicleService service;

    private Vehicle vehicle(Long id, VehicleStatus status) {
        Vehicle v = new Vehicle();
        v.setId(id);
        v.setStatus(status);
        return v;
    }

    private VehicleRequest request() {
        return new VehicleRequest("AB123CD", "Fiat", "Cronos", 2023, "Economico", new BigDecimal("80000"));
    }

    @Test
    void create_setsStatusAvailable() {
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        Vehicle result = service.create(request());
        assertThat(result.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    // RF46: a vehicle with pending/confirmed reservations cannot be deactivated.
    @Test
    void deactivate_withBlockingReservation_throwsConflict() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(reservationRepository.existsByVehicleIdAndStatusIn(anyLong(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.deactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deactivate_withActiveRental_throwsConflict() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(reservationRepository.existsByVehicleIdAndStatusIn(anyLong(), any())).thenReturn(false);
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> service.deactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deactivate_success_setsRetiredWithDate() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        when(reservationRepository.existsByVehicleIdAndStatusIn(anyLong(), any())).thenReturn(false);
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicle result = service.deactivate(1L);

        assertThat(result.getStatus()).isEqualTo(VehicleStatus.RETIRED);
        assertThat(result.getDeactivatedAt()).isNotNull();
    }

    @Test
    void reactivate_nonRetired_throwsBadRequest() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.AVAILABLE)));
        assertThatThrownBy(() -> service.reactivate(1L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void reactivate_retired_becomesAvailableWithoutDate() {
        Vehicle retired = vehicle(1L, VehicleStatus.RETIRED);
        retired.setDeactivatedAt(java.time.LocalDateTime.now());
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(retired));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicle result = service.reactivate(1L);

        assertThat(result.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(result.getDeactivatedAt()).isNull();
    }

    @Test
    void update_retiredVehicle_throwsConflict() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle(1L, VehicleStatus.RETIRED)));
        assertThatThrownBy(() -> service.update(1L, request()))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
    }
}
