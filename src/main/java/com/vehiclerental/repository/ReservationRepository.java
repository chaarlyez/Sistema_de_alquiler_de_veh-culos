package com.vehiclerental.repository;

import com.vehiclerental.model.Reservation;
import com.vehiclerental.model.ReservationStatus;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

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
}
