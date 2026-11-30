package com.smartparking.controller;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.SlotStatus;
import com.smartparking.model.VehicleType;
import com.smartparking.repository.ParkingSlotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin(origins = "*")
public class ParkingApiController {

    private final ParkingSlotRepository slotRepository;

    public ParkingApiController(ParkingSlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    @GetMapping
    public ResponseEntity<List<ParkingSlot>> getAllSlots() {
        return ResponseEntity.ok(slotRepository.findAllByOrderByFloorLevelAscSlotNumberAsc());
    }

    @GetMapping("/available")
    public ResponseEntity<List<ParkingSlot>> getAvailableSlots(
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(required = false, defaultValue = "Gate A") String gate) {

        if (vehicleType != null) {
            if ("Gate B".equalsIgnoreCase(gate)) {
                return ResponseEntity.ok(slotRepository.findAvailableSlotsByGateB(vehicleType, SlotStatus.AVAILABLE));
            } else {
                return ResponseEntity.ok(slotRepository.findAvailableSlotsByGateA(vehicleType, SlotStatus.AVAILABLE));
            }
        }
        return ResponseEntity.ok(slotRepository.findByStatus(SlotStatus.AVAILABLE));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParkingSlot> getSlotById(@PathVariable Long id) {
        return slotRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ParkingSlot> updateSlotStatus(
            @PathVariable Long id,
            @RequestParam SlotStatus status) {
        return slotRepository.findById(id).map(slot -> {
            slot.setStatus(status);
            if (status == SlotStatus.AVAILABLE) {
                slot.setCurrentReservationCode(null);
            }
            return ResponseEntity.ok(slotRepository.save(slot));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/reset-all")
    public ResponseEntity<java.util.Map<String, Object>> resetAllSlots() {
        List<ParkingSlot> slots = slotRepository.findAll();
        for (ParkingSlot s : slots) {
            s.setStatus(SlotStatus.AVAILABLE);
            s.setCurrentReservationCode(null);
        }
        slotRepository.saveAll(slots);
        return ResponseEntity.ok(java.util.Map.of(
            "message", "All 21 parking bays have been reset to AVAILABLE in MySQL database.",
            "count", slots.size()
        ));
    }
}
