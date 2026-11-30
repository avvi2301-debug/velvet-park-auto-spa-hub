package com.smartparking.model;

public enum ServiceCategory {
    CLEANING("Wash & Detailing"),
    MAINTENANCE("Fluid & Mechanical"),
    INSPECTION("Safety & Health Diagnostics"),
    EV_CHARGING("EV Fast Charging");

    private final String title;

    ServiceCategory(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
