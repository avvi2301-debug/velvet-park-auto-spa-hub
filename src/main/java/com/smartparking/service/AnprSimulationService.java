package com.smartparking.service;

import com.smartparking.dto.CheckOutRequestDto;
import com.smartparking.dto.SimulationAnprDto;
import com.smartparking.model.*;
import com.smartparking.repository.AnprEventRepository;
import com.smartparking.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AnprSimulationService {

    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;
    private final AnprEventRepository anprEventRepository;

    public AnprSimulationService(ReservationRepository reservationRepository,
                                 ReservationService reservationService,
                                 AnprEventRepository anprEventRepository) {
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
        this.anprEventRepository = anprEventRepository;
    }

    @Transactional
    public Map<String, Object> processAnprScan(SimulationAnprDto dto) {
        String plate = dto.getLicensePlate() != null ? dto.getLicensePlate().trim().toUpperCase() : "MH-12-AB-1234";
        String gate = dto.getGate() != null ? dto.getGate() : "Gate A";
        String direction = dto.getDirection() != null ? dto.getDirection().toUpperCase() : "ENTRY";

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("licensePlateDetected", plate);
        result.put("gate", gate);
        result.put("direction", direction);
        result.put("ocrConfidence", 98.7 + (new Random().nextDouble() * 1.1));
        result.put("recognitionLatencyMs", 35 + new Random().nextInt(25));

        // Find active reservation matching this license plate
        List<Reservation> activeReservations = reservationRepository.findByVehicleNumberIgnoreCaseAndStatusIn(
            plate,
            Arrays.asList(ReservationStatus.CONFIRMED, ReservationStatus.CHECKED_IN,
                          ReservationStatus.SERVICE_IN_PROGRESS, ReservationStatus.SERVICE_COMPLETED)
        );

        if (!activeReservations.isEmpty()) {
            Reservation res = activeReservations.get(0);
            result.put("matchedReservationCode", res.getReservationCode());
            result.put("driverName", res.getDriverName());
            result.put("assignedSlot", res.getSlot().getSlotNumber());
            result.put("currentStatus", res.getStatus().name());

            if ("ENTRY".equalsIgnoreCase(direction)) {
                if (res.getStatus() == ReservationStatus.CONFIRMED) {
                    reservationService.checkIn(res.getReservationCode());
                    result.put("actionTaken", "CHECK_IN_SUCCESSFUL");
                    result.put("message", "License Plate Verified. Barrier Gate Lifted! Proceed to Bay " + res.getSlot().getSlotNumber());
                } else {
                    result.put("actionTaken", "ALREADY_CHECKED_IN");
                    result.put("message", "Vehicle already inside parking bay " + res.getSlot().getSlotNumber());
                }
                result.put("barrierStatus", "OPENED");
            } else {
                // EXIT direction
                CheckOutRequestDto outDto = new CheckOutRequestDto();
                outDto.setReservationCode(res.getReservationCode());
                Invoice invoice = reservationService.checkOut(outDto);
                result.put("actionTaken", "CHECK_OUT_SUCCESSFUL");
                result.put("invoiceNumber", invoice.getInvoiceNumber());
                result.put("grandTotal", invoice.getGrandTotal());
                result.put("message", "Exit Gate Opened. Fastag / Digital Auto-Debit: $" + invoice.getGrandTotal());
                result.put("barrierStatus", "OPENED");
            }

            // Save ANPR log
            AnprEvent event = new AnprEvent(
                gate, plate, direction, res.getReservationCode(),
                res.getSlot().getSlotNumber(), (String) result.get("barrierStatus"),
                (Double) result.get("ocrConfidence")
            );
            anprEventRepository.save(event);

        } else {
            result.put("actionTaken", "NO_RESERVATION_FOUND");
            result.put("barrierStatus", "DENIED");
            result.put("message", "No active booking found for vehicle " + plate + ". Please scan QR at reception or reserve online.");

            AnprEvent event = new AnprEvent(
                gate, plate, direction, null,
                null, "DENIED", (Double) result.get("ocrConfidence")
            );
            anprEventRepository.save(event);
        }

        return result;
    }

    public List<AnprEvent> getRecentEvents() {
        return anprEventRepository.findTop15ByOrderByTimestampDesc();
    }
}
