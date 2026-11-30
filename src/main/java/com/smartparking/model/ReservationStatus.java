package com.smartparking.model;

public enum ReservationStatus {
    CONFIRMED("Confirmed (Locked)"),
    CHECKED_IN("Vehicle Parked"),
    SERVICE_IN_PROGRESS("Service In-Progress"),
    SERVICE_COMPLETED("Service Completed"),
    CHECKED_OUT("Checked Out & Settled"),
    CANCELLED("Cancelled");

    private final String description;

    ReservationStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
