package com.smartparking.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "parking_slots")
public class ParkingSlot implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String slotNumber;

    @Column(nullable = false, length = 80)
    private String zone;

    @Column(nullable = false)
    private Integer floorLevel = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private VehicleType supportedVehicleType;

    @Column(nullable = false)
    private Integer distanceToGateA; // in meters

    @Column(nullable = false)
    private Integer distanceToGateB; // in meters

    @Column(nullable = false)
    private Double hourlyRate;

    @Column(nullable = false)
    private Boolean hasEvCharger = false;

    private Integer chargerPowerKw; // e.g. 50kW or null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SlotStatus status = SlotStatus.AVAILABLE;

    @Column(length = 50)
    private String currentReservationCode;

    private LocalDateTime lastUpdated;

    public ParkingSlot() {
        this.lastUpdated = LocalDateTime.now();
    }

    public ParkingSlot(String slotNumber, String zone, Integer floorLevel, VehicleType supportedVehicleType,
                       Integer distanceToGateA, Integer distanceToGateB, Double hourlyRate,
                       Boolean hasEvCharger, Integer chargerPowerKw) {
        this.slotNumber = slotNumber;
        this.zone = zone;
        this.floorLevel = floorLevel;
        this.supportedVehicleType = supportedVehicleType;
        this.distanceToGateA = distanceToGateA;
        this.distanceToGateB = distanceToGateB;
        this.hourlyRate = hourlyRate;
        this.hasEvCharger = hasEvCharger;
        this.chargerPowerKw = chargerPowerKw;
        this.status = SlotStatus.AVAILABLE;
        this.lastUpdated = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    public void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    public Integer getDistanceToGate(String gate) {
        if ("Gate B".equalsIgnoreCase(gate) || "GATE_B".equalsIgnoreCase(gate)) {
            return distanceToGateB;
        }
        return distanceToGateA; // Default to Gate A
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public Integer getFloorLevel() {
        return floorLevel;
    }

    public void setFloorLevel(Integer floorLevel) {
        this.floorLevel = floorLevel;
    }

    public VehicleType getSupportedVehicleType() {
        return supportedVehicleType;
    }

    public void setSupportedVehicleType(VehicleType supportedVehicleType) {
        this.supportedVehicleType = supportedVehicleType;
    }

    public Integer getDistanceToGateA() {
        return distanceToGateA;
    }

    public void setDistanceToGateA(Integer distanceToGateA) {
        this.distanceToGateA = distanceToGateA;
    }

    public Integer getDistanceToGateB() {
        return distanceToGateB;
    }

    public void setDistanceToGateB(Integer distanceToGateB) {
        this.distanceToGateB = distanceToGateB;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(Double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Boolean getHasEvCharger() {
        return hasEvCharger;
    }

    public void setHasEvCharger(Boolean hasEvCharger) {
        this.hasEvCharger = hasEvCharger;
    }

    public Integer getChargerPowerKw() {
        return chargerPowerKw;
    }

    public void setChargerPowerKw(Integer chargerPowerKw) {
        this.chargerPowerKw = chargerPowerKw;
    }

    public SlotStatus getStatus() {
        return status;
    }

    public void setStatus(SlotStatus status) {
        this.status = status;
    }

    public String getCurrentReservationCode() {
        return currentReservationCode;
    }

    public void setCurrentReservationCode(String currentReservationCode) {
        this.currentReservationCode = currentReservationCode;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
