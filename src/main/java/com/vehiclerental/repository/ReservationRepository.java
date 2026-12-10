package com.vehiclerental.repository;

import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // RF46: un vehiculo con reservas PENDING o CONFIRMED no se puede dar de baja.
    boolean existsByVehicleIdAndStatusIn(Long vehicleId, Collection<ReservationStatus> statuses);

    // Un cliente con reservas PENDING o CONFIRMED no se puede dar de baja.
    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<ReservationStatus> statuses);

    /**
     * RN12: tells whether the vehicle already has a non-cancelled reservation whose date range
     * overlaps [startDate, endDate). Two ranges overlap when each starts before the other ends.
     */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicle.id = :vehicleId
              and r.status <> :excluded
              and r.startDate < :endDate
              and r.endDate > :startDate
            """)
    boolean existsOverlapping(@Param("vehicleId") Long vehicleId,
                              @Param("excluded") ReservationStatus excluded,
                              @Param("startDate") LocalDate startDate,
                              @Param("endDate") LocalDate endDate);

    /**
     * Decision 4: upcoming non-cancelled reservations of the vehicle made by a different customer,
     * earliest first. Used to warn before a direct rental that could keep the vehicle past a booking.
     */
    @Query("""
            select r from Reservation r
            where r.vehicle.id = :vehicleId
              and r.status <> :excluded
              and r.customer.id <> :customerId
              and r.startDate >= :fromDate
            order by r.startDate asc
            """)
    List<Reservation> findUpcomingForOtherCustomers(@Param("vehicleId") Long vehicleId,
                                                    @Param("excluded") ReservationStatus excluded,
                                                    @Param("customerId") Long customerId,
                                                    @Param("fromDate") LocalDate fromDate);
}
