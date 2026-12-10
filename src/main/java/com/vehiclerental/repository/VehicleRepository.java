package com.vehiclerental.repository;

import com.vehiclerental.model.ReservationStatus;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    // Listado del back-office: oculta los vehiculos dados de baja (RETIRED), RN15.
    List<Vehicle> findByStatusNot(VehicleStatus status);

    /**
     * Vehicles available to reserve for the range [startDate, endDate): status AVAILABLE and with
     * no overlapping non-cancelled reservation. Used by the public reservation form (E5).
     */
    @Query("""
            select v from Vehicle v
            where v.status = :available
              and not exists (
                  select 1 from Reservation r
                  where r.vehicle = v
                    and r.status <> :cancelled
                    and r.startDate < :endDate
                    and r.endDate > :startDate
              )
            order by v.pricePerDay asc
            """)
    List<Vehicle> findAvailable(@Param("available") VehicleStatus available,
                               @Param("cancelled") ReservationStatus cancelled,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);
}
