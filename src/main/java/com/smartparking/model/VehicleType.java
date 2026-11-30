package com.smartparking.model;

public enum VehicleType {
    TWO_WHEELER("Two Wheeler (Bike / Scooter)", 2.0),
    FOUR_WHEELER_SEDAN("Four Wheeler (Sedan / Hatchback)", 4.0),
    FOUR_WHEELER_SUV("Four Wheeler (SUV / Luxury)", 5.5),
    ELECTRIC_VEHICLE("Electric Vehicle (EV)", 4.5);

    private final String displayName;
    private final double baseHourlyRate;

    VehicleType(String displayName, double baseHourlyRate) {
        this.displayName = displayName;
        this.baseHourlyRate = baseHourlyRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBaseHourlyRate() {
        return baseHourlyRate;
    }
}
