package com.smartparking.controller;

import com.smartparking.model.Invoice;
import com.smartparking.model.Reservation;
import com.smartparking.model.ReservationStatus;
import com.smartparking.model.SlotStatus;
import com.smartparking.repository.InvoiceRepository;
import com.smartparking.repository.ParkingSlotRepository;
import com.smartparking.repository.ReservationRepository;
import com.smartparking.service.DynamicBillingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsApiController {

    private final ParkingSlotRepository slotRepository;
    private final ReservationRepository reservationRepository;
    private final InvoiceRepository invoiceRepository;
    private final DynamicBillingService dynamicBillingService;

    public StatsApiController(ParkingSlotRepository slotRepository,
                              ReservationRepository reservationRepository,
                              InvoiceRepository invoiceRepository,
                              DynamicBillingService dynamicBillingService) {
        this.slotRepository = slotRepository;
        this.reservationRepository = reservationRepository;
        this.invoiceRepository = invoiceRepository;
        this.dynamicBillingService = dynamicBillingService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        long totalSlots = slotRepository.count();
        long available = slotRepository.countByStatus(SlotStatus.AVAILABLE);
        long occupied = slotRepository.countByStatus(SlotStatus.OCCUPIED);
        long reserved = slotRepository.countByStatus(SlotStatus.RESERVED_LOCKED);
        long maintenance = slotRepository.countByStatus(SlotStatus.MAINTENANCE);

        long activeReservations = reservationRepository.findActiveReservations().size();
        long inProgressServices = reservationRepository.countByStatus(ReservationStatus.SERVICE_IN_PROGRESS);

        List<Invoice> invoices = invoiceRepository.findAll();
        double totalRevenue = invoices.stream().mapToDouble(Invoice::getGrandTotal).sum();

        boolean isPeak = dynamicBillingService.isPeakHour(LocalTime.now());
        double occupancyRate = totalSlots > 0 ? ((occupied + reserved) * 100.0 / totalSlots) : 0.0;

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalSlots", totalSlots);
        stats.put("availableSlots", available);
        stats.put("occupiedSlots", occupied);
        stats.put("reservedSlots", reserved);
        stats.put("maintenanceSlots", maintenance);
        stats.put("activeReservations", activeReservations);
        stats.put("inProgressServices", inProgressServices);
        stats.put("totalRevenue", dynamicBillingService.round(totalRevenue));
        stats.put("isPeakHour", isPeak);
        stats.put("occupancyRatePercentage", dynamicBillingService.round(occupancyRate));

        return ResponseEntity.ok(stats);
    }
}
