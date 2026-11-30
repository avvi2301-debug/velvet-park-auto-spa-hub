package com.smartparking.dto;

import java.util.List;

public class PriceEstimateDto {

    private String slotNumber;
    private Integer distanceToGateMeters;
    private Double hourlyRate;
    private Double durationHours;
    private Double baseParkingTotal;
    private Double peakMultiplier;
    private Double servicesTotal;
    private Double subtotal;
    private Double tax;
    private Double grandTotal;
    private List<String> serviceNames;

    public PriceEstimateDto() {
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public Integer getDistanceToGateMeters() {
        return distanceToGateMeters;
    }

    public void setDistanceToGateMeters(Integer distanceToGateMeters) {
        this.distanceToGateMeters = distanceToGateMeters;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(Double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Double getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(Double durationHours) {
        this.durationHours = durationHours;
    }

    public Double getBaseParkingTotal() {
        return baseParkingTotal;
    }

    public void setBaseParkingTotal(Double baseParkingTotal) {
        this.baseParkingTotal = baseParkingTotal;
    }

    public Double getPeakMultiplier() {
        return peakMultiplier;
    }

    public void setPeakMultiplier(Double peakMultiplier) {
        this.peakMultiplier = peakMultiplier;
    }

    public Double getServicesTotal() {
        return servicesTotal;
    }

    public void setServicesTotal(Double servicesTotal) {
        this.servicesTotal = servicesTotal;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Double getTax() {
        return tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public Double getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(Double grandTotal) {
        this.grandTotal = grandTotal;
    }

    public List<String> getServiceNames() {
        return serviceNames;
    }

    public void setServiceNames(List<String> serviceNames) {
        this.serviceNames = serviceNames;
    }
}
