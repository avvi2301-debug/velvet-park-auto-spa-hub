package com.smartparking.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class Invoice implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Column(nullable = false, length = 30)
    private String vehicleNumber;

    @Column(nullable = false, length = 100)
    private String driverName;

    @Column(nullable = false, length = 20)
    private String slotNumber;

    @Column(nullable = false)
    private Double bookedHours;

    @Column(nullable = false)
    private Double actualHours;

    @Column(nullable = false)
    private Double parkingFee;

    @Column(nullable = false)
    private Double servicesFee;

    @Column(nullable = false)
    private Long overstayMinutes = 0L;

    @Column(nullable = false)
    private Double overstayPenalty = 0.0;

    @Column(nullable = false)
    private Double peakHourSurcharge = 0.0;

    @Column(nullable = false)
    private Double subtotal;

    @Column(nullable = false)
    private Double tax;

    @Column(nullable = false)
    private Double grandTotal;

    @Column(nullable = false, length = 30)
    private String paymentStatus = "PAID";

    @Column(length = 50)
    private String paymentMethod = "Fastag / Unified Digital Pay";

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    public Invoice() {
        this.issuedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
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

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public Double getBookedHours() {
        return bookedHours;
    }

    public void setBookedHours(Double bookedHours) {
        this.bookedHours = bookedHours;
    }

    public Double getActualHours() {
        return actualHours;
    }

    public void setActualHours(Double actualHours) {
        this.actualHours = actualHours;
    }

    public Double getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(Double parkingFee) {
        this.parkingFee = parkingFee;
    }

    public Double getServicesFee() {
        return servicesFee;
    }

    public void setServicesFee(Double servicesFee) {
        this.servicesFee = servicesFee;
    }

    public Long getOverstayMinutes() {
        return overstayMinutes;
    }

    public void setOverstayMinutes(Long overstayMinutes) {
        this.overstayMinutes = overstayMinutes;
    }

    public Double getOverstayPenalty() {
        return overstayPenalty;
    }

    public void setOverstayPenalty(Double overstayPenalty) {
        this.overstayPenalty = overstayPenalty;
    }

    public Double getPeakHourSurcharge() {
        return peakHourSurcharge;
    }

    public void setPeakHourSurcharge(Double peakHourSurcharge) {
        this.peakHourSurcharge = peakHourSurcharge;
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

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }
}
