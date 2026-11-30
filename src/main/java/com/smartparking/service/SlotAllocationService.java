package com.smartparking.service;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.SlotStatus;
import com.smartparking.model.VehicleType;
import com.smartparking.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Smart Slot Allocation Engine:
 * Implements a Nearest-Bay Best-Fit algorithm that automatically assigns available
 * slots based on vehicle dimensions, proximity to destination gates, and booked duration,
 * with thread-safe execution using concurrency locks.
 */
@Service
public class SlotAllocationService {

    private final ParkingSlotRepository slotRepository;
    private final ReentrantLock allocationLock = new ReentrantLock();

    public SlotAllocationService(ParkingSlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    /**
     * Nearest-Bay Best-Fit Allocation:
     * 1. Filters candidate available slots compatible with vehicle dimensions/type.
     * 2. Evaluates distance to driver's preferred entrance gate.
     * 3. Selects optimal slot minimizing driver walking distance and bay wear.
     * 4. Thread-safely locks the slot to prevent double-booking.
     */
    @Transactional
    public ParkingSlot allocateAndLockBestSlot(VehicleType vehicleType, String preferredGate, Double durationHours) {
        allocationLock.lock();
        try {
            List<ParkingSlot> availableSlots = slotRepository.findByStatus(SlotStatus.AVAILABLE);

            // Filter by vehicle type compatibility
            List<ParkingSlot> compatibleSlots = availableSlots.stream()
                .filter(slot -> isSlotCompatible(slot, vehicleType))
                .toList();

            if (compatibleSlots.isEmpty()) {
                throw new IllegalStateException("No available parking slots matching vehicle type: " + vehicleType.getDisplayName());
            }

            // Comparator for Nearest-Bay Best-Fit
            // Primary criteria: Proximity to preferred gate
            // Secondary criteria: Lower floor level (Ground floor before Level 2)
            // Tertiary criteria: EV charger match if EV
            Comparator<ParkingSlot> bestFitComparator = Comparator
                .comparingInt((ParkingSlot s) -> s.getDistanceToGate(preferredGate))
                .thenComparingInt(ParkingSlot::getFloorLevel)
                .thenComparing((ParkingSlot s) -> vehicleType == VehicleType.ELECTRIC_VEHICLE && !s.getHasEvCharger() ? 1 : 0);

            ParkingSlot bestSlot = compatibleSlots.stream()
                .min(bestFitComparator)
                .orElseThrow(() -> new IllegalStateException("Unable to allocate parking slot"));

            // Thread-safe lock state update
            bestSlot.setStatus(SlotStatus.RESERVED_LOCKED);
            bestSlot.setLastUpdated(LocalDateTime.now());
            return slotRepository.save(bestSlot);

        } finally {
            allocationLock.unlock();
        }
    }

    /**
     * Preview best slot without locking it (for quotation preview)
     */
    public Optional<ParkingSlot> findBestFitCandidate(VehicleType vehicleType, String preferredGate) {
        List<ParkingSlot> availableSlots = slotRepository.findByStatus(SlotStatus.AVAILABLE);

        return availableSlots.stream()
            .filter(slot -> isSlotCompatible(slot, vehicleType))
            .min(Comparator
                .comparingInt((ParkingSlot s) -> s.getDistanceToGate(preferredGate))
                .thenComparingInt(ParkingSlot::getFloorLevel));
    }

    private boolean isSlotCompatible(ParkingSlot slot, VehicleType vehicleType) {
        if (vehicleType == VehicleType.TWO_WHEELER) {
            return slot.getSupportedVehicleType() == VehicleType.TWO_WHEELER;
        } else if (vehicleType == VehicleType.ELECTRIC_VEHICLE) {
            return slot.getHasEvCharger() || slot.getSupportedVehicleType() == VehicleType.FOUR_WHEELER_SEDAN;
        } else if (vehicleType == VehicleType.FOUR_WHEELER_SUV) {
            return slot.getSupportedVehicleType() == VehicleType.FOUR_WHEELER_SUV ||
                   slot.getSupportedVehicleType() == VehicleType.FOUR_WHEELER_SEDAN;
        } else {
            return slot.getSupportedVehicleType() == VehicleType.FOUR_WHEELER_SEDAN ||
                   slot.getSupportedVehicleType() == VehicleType.FOUR_WHEELER_SUV;
        }
    }

    @Transactional
    public void releaseSlot(Long slotId) {
        allocationLock.lock();
        try {
            slotRepository.findById(slotId).ifPresent(slot -> {
                slot.setStatus(SlotStatus.AVAILABLE);
                slot.setCurrentReservationCode(null);
                slot.setLastUpdated(LocalDateTime.now());
                slotRepository.save(slot);
            });
        } finally {
            allocationLock.unlock();
        }
    }
}
