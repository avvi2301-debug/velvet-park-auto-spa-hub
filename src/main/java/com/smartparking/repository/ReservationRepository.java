package com.smartparking.repository;

import com.smartparking.model.Reservation;
import com.smartparking.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByReservationCode(String reservationCode);

    List<Reservation> findByVehicleNumberIgnoreCase(String vehicleNumber);

    List<Reservation> findByVehicleNumberIgnoreCaseAndStatusIn(String vehicleNumber, List<ReservationStatus> statuses);

    List<Reservation> findByStatus(ReservationStatus status);

    List<Reservation> findAllByOrderByCreatedAtDesc();

    @Query("SELECT r FROM Reservation r WHERE r.status IN ('CONFIRMED', 'CHECKED_IN', 'SERVICE_IN_PROGRESS') ORDER BY r.startTime ASC")
    List<Reservation> findActiveReservations();

    long countByStatus(ReservationStatus status);
}
