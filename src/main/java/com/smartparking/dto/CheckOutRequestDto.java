package com.smartparking.dto;

public class CheckOutRequestDto {

    private String reservationCode;
    private Long simulatedOverstayMinutes = 0L;
    private String paymentMethod = "Fastag / Unified Digital Pay";

    public CheckOutRequestDto() {
    }

    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public Long getSimulatedOverstayMinutes() {
        return simulatedOverstayMinutes;
    }

    public void setSimulatedOverstayMinutes(Long simulatedOverstayMinutes) {
        this.simulatedOverstayMinutes = simulatedOverstayMinutes;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
