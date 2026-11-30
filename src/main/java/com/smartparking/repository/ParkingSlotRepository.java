package com.smartparking.repository;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.SlotStatus;
import com.smartparking.model.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    Optional<ParkingSlot> findBySlotNumber(String slotNumber);

    List<ParkingSlot> findByStatus(SlotStatus status);

    List<ParkingSlot> findBySupportedVehicleTypeAndStatus(VehicleType supportedVehicleType, SlotStatus status);

    List<ParkingSlot> findAllByOrderByFloorLevelAscSlotNumberAsc();

    @Query("SELECT s FROM ParkingSlot s WHERE s.status = :status AND s.supportedVehicleType = :vehicleType ORDER BY s.distanceToGateA ASC")
    List<ParkingSlot> findAvailableSlotsByGateA(@Param("vehicleType") VehicleType vehicleType, @Param("status") SlotStatus status);

    @Query("SELECT s FROM ParkingSlot s WHERE s.status = :status AND s.supportedVehicleType = :vehicleType ORDER BY s.distanceToGateB ASC")
    List<ParkingSlot> findAvailableSlotsByGateB(@Param("vehicleType") VehicleType vehicleType, @Param("status") SlotStatus status);

    long countByStatus(SlotStatus status);
}
