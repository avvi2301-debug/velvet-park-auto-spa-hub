package com.smartparking.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "anpr_events")
public class AnprEvent implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String gate; // "Gate A" or "Gate B"

    @Column(nullable = false, length = 30)
    private String licensePlate;

    @Column(nullable = false, length = 20)
    private String direction; // "ENTRY" or "EXIT"

    @Column(length = 40)
    private String matchedReservationCode;

    @Column(length = 20)
    private String slotNumber;

    @Column(nullable = false, length = 20)
    private String barrierStatus; // "OPENED" or "DENIED"

    @Column(nullable = false)
    private Double confidenceScore; // e.g. 98.7%

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public AnprEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public AnprEvent(String gate, String licensePlate, String direction, String matchedReservationCode,
                     String slotNumber, String barrierStatus, Double confidenceScore) {
        this.gate = gate;
        this.licensePlate = licensePlate;
        this.direction = direction;
        this.matchedReservationCode = matchedReservationCode;
        this.slotNumber = slotNumber;
        this.barrierStatus = barrierStatus;
        this.confidenceScore = confidenceScore;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGate() {
        return gate;
    }

    public void setGate(String gate) {
        this.gate = gate;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getMatchedReservationCode() {
        return matchedReservationCode;
    }

    public void setMatchedReservationCode(String matchedReservationCode) {
        this.matchedReservationCode = matchedReservationCode;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getBarrierStatus() {
        return barrierStatus;
    }

    public void setBarrierStatus(String barrierStatus) {
        this.barrierStatus = barrierStatus;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
