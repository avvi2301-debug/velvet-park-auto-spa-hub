package com.smartparking.model;

public enum SlotStatus {
    AVAILABLE("Available", "#10b981"),
    RESERVED_LOCKED("Reserved & Locked", "#8b5cf6"),
    OCCUPIED("Occupied", "#ef4444"),
    MAINTENANCE("Maintenance", "#f59e0b");

    private final String label;
    private final String colorHex;

    SlotStatus(String label, String colorHex) {
        this.label = label;
        this.colorHex = colorHex;
    }

    public String getLabel() {
        return label;
    }

    public String getColorHex() {
        return colorHex;
    }
}
