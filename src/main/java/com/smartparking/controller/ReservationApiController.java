package com.smartparking.controller;

import com.smartparking.dto.BookingRequestDto;
import com.smartparking.dto.CheckOutRequestDto;
import com.smartparking.dto.PriceEstimateDto;
import com.smartparking.model.*;
import com.smartparking.repository.ReservationRepository;
import com.smartparking.repository.ServicePackageRepository;
import com.smartparking.service.DynamicBillingService;
import com.smartparking.service.ReservationService;
import com.smartparking.service.SlotAllocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
public class ReservationApiController {

    private final ReservationService reservationService;
    private final ReservationRepository reservationRepository;
    private final SlotAllocationService slotAllocationService;
    private final DynamicBillingService dynamicBillingService;
    private final ServicePackageRepository servicePackageRepository;
    private final com.smartparking.service.QrCodeGeneratorService qrCodeGeneratorService;

    public ReservationApiController(ReservationService reservationService,
                                    ReservationRepository reservationRepository,
                                    SlotAllocationService slotAllocationService,
                                    DynamicBillingService dynamicBillingService,
                                    ServicePackageRepository servicePackageRepository,
                                    com.smartparking.service.QrCodeGeneratorService qrCodeGeneratorService) {
        this.reservationService = reservationService;
        this.reservationRepository = reservationRepository;
        this.slotAllocationService = slotAllocationService;
        this.dynamicBillingService = dynamicBillingService;
        this.servicePackageRepository = servicePackageRepository;
        this.qrCodeGeneratorService = qrCodeGeneratorService;
    }

    @PostMapping("/quote")
    public ResponseEntity<PriceEstimateDto> calculateQuote(@RequestBody BookingRequestDto request) {
        VehicleType vType = request.getVehicleType() != null ? request.getVehicleType() : VehicleType.FOUR_WHEELER_SEDAN;
        String gate = request.getPreferredGate() != null ? request.getPreferredGate() : "Gate A";

        Optional<ParkingSlot> candidateSlot = slotAllocationService.findBestFitCandidate(vType, gate);
        ParkingSlot slot = candidateSlot.orElse(null);

        List<ServicePackage> services = new ArrayList<>();
        if (request.getServiceCodes() != null) {
            for (String code : request.getServiceCodes()) {
                servicePackageRepository.findByCode(code).ifPresent(services::add);
            }
        }

        PriceEstimateDto estimate = dynamicBillingService.calculateEstimate(
            slot, request.getDurationHours(), services, LocalTime.now()
        );
        return ResponseEntity.ok(estimate);
    }

    @PostMapping("/book")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequestDto request) {
        try {
            Reservation reservation = reservationService.createReservation(request);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> getReservation(@PathVariable String code) {
        return reservationRepository.findByReservationCode(code)
            .map(r -> {
                if (r.getQrCodeBase64() == null || r.getQrCodeBase64().length() < 20) {
                    String bay = r.getSlot() != null ? r.getSlot().getSlotNumber() : "A-01";
                    String gate = r.getPreferredGate() != null ? r.getPreferredGate() : "Gate A";
                    String payload = String.format("{\"resCode\":\"%s\",\"plate\":\"%s\",\"bay\":\"%s\",\"gate\":\"%s\"}",
                        r.getReservationCode(), r.getVehicleNumber(), bay, gate);
                    String qr = qrCodeGeneratorService.generateQrCodeBase64(payload, 260, 260);
                    r.setQrCodeBase64(qr);
                    reservationRepository.save(r);
                }
                return ResponseEntity.ok(r);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{code}/check-in")
    public ResponseEntity<?> checkIn(@PathVariable String code) {
        try {
            Reservation reservation = reservationService.checkIn(code);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{code}/service-status")
    public ResponseEntity<?> updateServiceStatus(@PathVariable String code, @RequestBody Map<String, String> body) {
        try {
            ReservationStatus newStatus = ReservationStatus.valueOf(body.get("status"));
            Reservation reservation = reservationService.updateServiceProgress(code, newStatus);
            return ResponseEntity.ok(reservation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/check-out")
    public ResponseEntity<?> checkOut(@RequestBody CheckOutRequestDto request) {
        try {
            Invoice invoice = reservationService.checkOut(request);
            return ResponseEntity.ok(invoice);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<Reservation>> getActiveReservations() {
        return ResponseEntity.ok(reservationRepository.findActiveReservations());
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations() {
        return ResponseEntity.ok(reservationRepository.findAllByOrderByCreatedAtDesc());
    }
}
