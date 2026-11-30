package com.smartparking.dto;

import com.smartparking.model.VehicleType;
import java.util.ArrayList;
import java.util.List;

public class BookingRequestDto {

    private String vehicleNumber;
    private String driverName;
    private String driverPhone;
    private String driverEmail;
    private VehicleType vehicleType;
    private String preferredGate = "Gate A";
    private Double durationHours = 2.0;
    private String startTime; // ISO string or empty for now
    private List<String> serviceCodes = new ArrayList<>();

    public BookingRequestDto() {
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public String getDriverEmail() {
        return driverEmail;
    }

    public void setDriverEmail(String driverEmail) {
        this.driverEmail = driverEmail;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getPreferredGate() {
        return preferredGate;
    }

    public void setPreferredGate(String preferredGate) {
        this.preferredGate = preferredGate;
    }

    public Double getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Double durationHours) {
        this.durationHours = durationHours;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public List<String> getServiceCodes() {
        return serviceCodes;
    }

    public void setServiceCodes(List<String> serviceCodes) {
        this.serviceCodes = serviceCodes;
    }
}
