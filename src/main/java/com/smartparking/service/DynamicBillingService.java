package com.smartparking.service;

import com.smartparking.dto.PriceEstimateDto;
import com.smartparking.model.ParkingSlot;
import com.smartparking.model.ServicePackage;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.List;

/**
 * Dynamic Fee Engine:
 * Automated billing core calculating hourly rates, add-on service packages,
 * peak-hour multipliers, and overstay penalty fees accurately with time-stamped logs.
 */
@Service
public class DynamicBillingService {

    public static final double PEAK_MULTIPLIER = 1.25;
    public static final double OVERSTAY_PENALTY_RATE_PER_HOUR = 10.0; // $10 / hr penalty
    public static final long OVERSTAY_GRACE_PERIOD_MINUTES = 10L;
    public static final double TAX_RATE = 0.18; // 18% GST/Service Tax

    /**
     * Determines whether the given time falls within peak urban rush hours
     * (Morning rush: 08:30 - 10:30, Evening rush: 17:00 - 20:30)
     */
    public boolean isPeakHour(LocalTime time) {
        if (time == null) {
            time = LocalTime.now();
        }
        boolean morningPeak = !time.isBefore(LocalTime.of(8, 30)) && !time.isAfter(LocalTime.of(10, 30));
        boolean eveningPeak = !time.isBefore(LocalTime.of(17, 0)) && !time.isAfter(LocalTime.of(20, 30));
        return morningPeak || eveningPeak;
    }

    /**
     * Estimates initial upfront quotation for reservation
     */
    public PriceEstimateDto calculateEstimate(ParkingSlot slot, Double durationHours,
                                              List<ServicePackage> services, LocalTime reservationTime) {
        double hourlyRate = slot != null ? slot.getHourlyRate() : 4.0;
        double hours = (durationHours != null && durationHours > 0) ? durationHours : 2.0;

        double baseParking = round(hourlyRate * hours);
        double multiplier = isPeakHour(reservationTime) ? PEAK_MULTIPLIER : 1.0;
        double adjustedParking = round(baseParking * multiplier);

        double servicesTotal = 0.0;
        if (services != null) {
            servicesTotal = services.stream().mapToDouble(ServicePackage::getPrice).sum();
        }
        servicesTotal = round(servicesTotal);

        double subtotal = round(adjustedParking + servicesTotal);
        double tax = round(subtotal * TAX_RATE);
        double grandTotal = round(subtotal + tax);

        PriceEstimateDto dto = new PriceEstimateDto();
        if (slot != null) {
            dto.setSlotNumber(slot.getSlotNumber());
            dto.setDistanceToGateMeters(slot.getDistanceToGateA());
            dto.setHourlyRate(hourlyRate);
        }
        dto.setDurationHours(hours);
        dto.setBaseParkingTotal(adjustedParking);
        dto.setPeakMultiplier(multiplier);
        dto.setServicesTotal(servicesTotal);
        dto.setSubtotal(subtotal);
        dto.setTax(tax);
        dto.setGrandTotal(grandTotal);
        if (services != null) {
            dto.setServiceNames(services.stream().map(ServicePackage::getName).toList());
        }

        return dto;
    }

    /**
     * Calculates overstay penalty fee accurately with grace period logic
     */
    public double calculateOverstayPenalty(long overstayMinutes) {
        if (overstayMinutes <= OVERSTAY_GRACE_PERIOD_MINUTES) {
            return 0.0;
        }
        long chargeableMinutes = overstayMinutes - OVERSTAY_GRACE_PERIOD_MINUTES;
        double hours = chargeableMinutes / 60.0;
        return round(hours * OVERSTAY_PENALTY_RATE_PER_HOUR);
    }

    public double round(double value) {
        return BigDecimal.valueOf(value)
            .setScale(2, RoundingMode.HALF_UP)
            .doubleValue();
    }
}
