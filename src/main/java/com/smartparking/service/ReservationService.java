package com.smartparking.service;

import com.smartparking.dto.BookingRequestDto;
import com.smartparking.dto.CheckOutRequestDto;
import com.smartparking.dto.PriceEstimateDto;
import com.smartparking.model.*;
import com.smartparking.repository.InvoiceRepository;
import com.smartparking.repository.ParkingSlotRepository;
import com.smartparking.repository.ReservationRepository;
import com.smartparking.repository.ServicePackageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ParkingSlotRepository slotRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final InvoiceRepository invoiceRepository;
    private final SlotAllocationService slotAllocationService;
    private final DynamicBillingService dynamicBillingService;
    private final QrCodeGeneratorService qrCodeGeneratorService;

    public ReservationService(ReservationRepository reservationRepository,
                              ParkingSlotRepository slotRepository,
                              ServicePackageRepository servicePackageRepository,
                              InvoiceRepository invoiceRepository,
                              SlotAllocationService slotAllocationService,
                              DynamicBillingService dynamicBillingService,
                              QrCodeGeneratorService qrCodeGeneratorService) {
        this.reservationRepository = reservationRepository;
        this.slotRepository = slotRepository;
        this.servicePackageRepository = servicePackageRepository;
        this.invoiceRepository = invoiceRepository;
        this.slotAllocationService = slotAllocationService;
        this.dynamicBillingService = dynamicBillingService;
        this.qrCodeGeneratorService = qrCodeGeneratorService;
    }

    @Transactional
    public Reservation createReservation(BookingRequestDto request) {
        if (request.getVehicleNumber() == null || request.getVehicleNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle license plate number is required");
        }
        if (request.getDriverName() == null || request.getDriverName().trim().isEmpty()) {
            request.setDriverName("Guest Driver");
        }
        if (request.getVehicleType() == null) {
            request.setVehicleType(VehicleType.FOUR_WHEELER_SEDAN);
        }

        double duration = request.getDurationHours() != null && request.getDurationHours() > 0
            ? request.getDurationHours() : 2.0;

        // 1. Thread-safe Nearest-Bay Best-Fit allocation & lock
        ParkingSlot allocatedSlot = slotAllocationService.allocateAndLockBestSlot(
            request.getVehicleType(),
            request.getPreferredGate() != null ? request.getPreferredGate() : "Gate A",
            duration
        );

        // 2. Fetch chosen service packages
        List<ServicePackage> services = new ArrayList<>();
        if (request.getServiceCodes() != null && !request.getServiceCodes().isEmpty()) {
            for (String code : request.getServiceCodes()) {
                servicePackageRepository.findByCode(code).ifPresent(services::add);
            }
        }

        // 3. Calculate upfront pricing quotation
        LocalDateTime start = LocalDateTime.now();
        if (request.getStartTime() != null && !request.getStartTime().isEmpty()) {
            try {
                start = LocalDateTime.parse(request.getStartTime());
            } catch (Exception ignored) {}
        }
        LocalDateTime end = start.plusMinutes((long) (duration * 60));

        PriceEstimateDto quote = dynamicBillingService.calculateEstimate(
            allocatedSlot, duration, services, start.toLocalTime()
        );

        // 4. Generate unique reservation code
        String reservationCode = "RES-" + (100000 + new Random().nextInt(900000));

        // 5. Generate secure digital QR verification pass
        String qrPayload = String.format(
            "{\"resCode\":\"%s\",\"plate\":\"%s\",\"bay\":\"%s\",\"gate\":\"%s\",\"start\":\"%s\"}",
            reservationCode,
            request.getVehicleNumber().toUpperCase(),
            allocatedSlot.getSlotNumber(),
            request.getPreferredGate(),
            start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        );
        String qrCodeBase64 = qrCodeGeneratorService.generateQrCodeBase64(qrPayload, 260, 260);

        // 6. Build and persist reservation
        Reservation reservation = new Reservation();
        reservation.setReservationCode(reservationCode);
        reservation.setVehicleNumber(request.getVehicleNumber().trim().toUpperCase());
        reservation.setDriverName(request.getDriverName().trim());
        reservation.setDriverPhone(request.getDriverPhone());
        reservation.setDriverEmail(request.getDriverEmail());
        reservation.setVehicleType(request.getVehicleType());
        reservation.setSlot(allocatedSlot);
        reservation.setPreferredGate(request.getPreferredGate());
        reservation.setStartTime(start);
        reservation.setExpectedEndTime(end);
        reservation.setSelectedServices(services);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setEstimatedParkingFee(quote.getBaseParkingTotal());
        reservation.setEstimatedServicesFee(quote.getServicesTotal());
        reservation.setEstimatedTotal(quote.getGrandTotal());
        reservation.setQrCodeBase64(qrCodeBase64);

        allocatedSlot.setCurrentReservationCode(reservationCode);
        slotRepository.save(allocatedSlot);

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation checkIn(String reservationCode) {
        Reservation reservation = reservationRepository.findByReservationCode(reservationCode)
            .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationCode));

        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setActualCheckInTime(LocalDateTime.now());

        ParkingSlot slot = reservation.getSlot();
        if (slot != null) {
            slot.setStatus(SlotStatus.OCCUPIED);
            slotRepository.save(slot);
        }

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation updateServiceProgress(String reservationCode, ReservationStatus status) {
        Reservation reservation = reservationRepository.findByReservationCode(reservationCode)
            .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationCode));

        reservation.setStatus(status);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public Invoice checkOut(CheckOutRequestDto request) {
        Reservation reservation = reservationRepository.findByReservationCode(request.getReservationCode())
            .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + request.getReservationCode()));

        LocalDateTime checkIn = reservation.getActualCheckInTime() != null
            ? reservation.getActualCheckInTime() : reservation.getStartTime();
        LocalDateTime checkOut = LocalDateTime.now();

        // Calculate booked duration
        long bookedMinutes = Duration.between(reservation.getStartTime(), reservation.getExpectedEndTime()).toMinutes();
        if (bookedMinutes <= 0) bookedMinutes = 120;
        double bookedHours = bookedMinutes / 60.0;

        // Calculate actual duration and overstay
        long actualMinutes = Duration.between(checkIn, checkOut).toMinutes();
        if (actualMinutes < bookedMinutes) {
            actualMinutes = bookedMinutes; // Minimum billed duration is booked duration
        }

        // Add simulated overstay if provided in request
        long extraSimulated = (request.getSimulatedOverstayMinutes() != null && request.getSimulatedOverstayMinutes() > 0)
            ? request.getSimulatedOverstayMinutes() : 0L;
        actualMinutes += extraSimulated;

        double actualHours = dynamicBillingService.round(actualMinutes / 60.0);

        long overstayMinutes = Math.max(0, actualMinutes - bookedMinutes);
        double overstayPenalty = dynamicBillingService.calculateOverstayPenalty(overstayMinutes);

        // Calculate components
        double slotHourlyRate = reservation.getSlot().getHourlyRate();
        double baseParking = dynamicBillingService.round(slotHourlyRate * (bookedMinutes / 60.0));
        boolean peak = dynamicBillingService.isPeakHour(checkIn.toLocalTime());
        double peakMultiplier = peak ? DynamicBillingService.PEAK_MULTIPLIER : 1.0;
        double parkingFee = dynamicBillingService.round(baseParking * peakMultiplier);

        double servicesFee = reservation.getSelectedServices().stream()
            .mapToDouble(ServicePackage::getPrice).sum();
        servicesFee = dynamicBillingService.round(servicesFee);

        double subtotal = dynamicBillingService.round(parkingFee + servicesFee + overstayPenalty);
        double tax = dynamicBillingService.round(subtotal * DynamicBillingService.TAX_RATE);
        double grandTotal = dynamicBillingService.round(subtotal + tax);

        // Update reservation
        reservation.setActualCheckOutTime(checkOut.plusMinutes(extraSimulated));
        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservationRepository.save(reservation);

        // Free slot
        slotAllocationService.releaseSlot(reservation.getSlot().getId());

        // Create and save invoice
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-" + LocalDateTime.now().getYear() + "-" + (1000 + new Random().nextInt(9000)));
        invoice.setReservation(reservation);
        invoice.setVehicleNumber(reservation.getVehicleNumber());
        invoice.setDriverName(reservation.getDriverName());
        invoice.setSlotNumber(reservation.getSlot().getSlotNumber());
        invoice.setBookedHours(dynamicBillingService.round(bookedHours));
        invoice.setActualHours(actualHours);
        invoice.setParkingFee(parkingFee);
        invoice.setServicesFee(servicesFee);
        invoice.setOverstayMinutes(overstayMinutes);
        invoice.setOverstayPenalty(overstayPenalty);
        invoice.setPeakHourSurcharge(peak ? dynamicBillingService.round(baseParking * 0.25) : 0.0);
        invoice.setSubtotal(subtotal);
        invoice.setTax(tax);
        invoice.setGrandTotal(grandTotal);
        invoice.setPaymentStatus("PAID");
        invoice.setPaymentMethod(request.getPaymentMethod() != null ? request.getPaymentMethod() : "Fastag / Unified Digital Pay");
        invoice.setIssuedAt(LocalDateTime.now());

        return invoiceRepository.save(invoice);
    }
}
