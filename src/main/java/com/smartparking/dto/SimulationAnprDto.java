package com.smartparking.dto;

public class SimulationAnprDto {

    private String gate = "Gate A";
    private String licensePlate;
    private String direction = "ENTRY"; // ENTRY or EXIT

    public SimulationAnprDto() {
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
}
