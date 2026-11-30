package com.smartparking;

import com.smartparking.dto.PriceEstimateDto;
import com.smartparking.model.ParkingSlot;
import com.smartparking.model.ServiceCategory;
import com.smartparking.model.ServicePackage;
import com.smartparking.model.VehicleType;
import com.smartparking.service.DynamicBillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DynamicBillingServiceTest {

    private DynamicBillingService billingService;

    @BeforeEach
    void setUp() {
        billingService = new DynamicBillingService();
    }

    @Test
    void testStandardParkingFeeCalculation() {
        ParkingSlot slot = new ParkingSlot("A-01", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 10, 50, 4.0, false, null);

        // Non-peak hour (e.g., 14:00)
        LocalTime nonPeak = LocalTime.of(14, 0);
        PriceEstimateDto quote = billingService.calculateEstimate(slot, 2.0, Collections.emptyList(), nonPeak);

        assertEquals(8.0, quote.getBaseParkingTotal());
        assertEquals(1.0, quote.getPeakMultiplier());
        assertEquals(0.0, quote.getServicesTotal());
        assertEquals(8.0, quote.getSubtotal());
        assertEquals(1.44, quote.getTax()); // 18% of 8.0 = 1.44
        assertEquals(9.44, quote.getGrandTotal());
    }

    @Test
    void testPeakHourMultiplierApplied() {
        ParkingSlot slot = new ParkingSlot("A-01", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 10, 50, 4.0, false, null);

        // Morning Peak hour (09:00)
        LocalTime peak = LocalTime.of(9, 0);
        PriceEstimateDto quote = billingService.calculateEstimate(slot, 2.0, Collections.emptyList(), peak);

        assertEquals(1.25, quote.getPeakMultiplier());
        assertEquals(10.0, quote.getBaseParkingTotal()); // 8.0 * 1.25 = 10.0
    }

    @Test
    void testOverstayPenaltyGracePeriod() {
        // Less than or equal to 10 minutes grace period should have $0 penalty
        double penaltyWithinGrace = billingService.calculateOverstayPenalty(8);
        assertEquals(0.0, penaltyWithinGrace);

        double penaltyAtGrace = billingService.calculateOverstayPenalty(10);
        assertEquals(0.0, penaltyAtGrace);

        // 70 minutes overstay = 60 minutes chargeable = 1 hour * $10 = $10.0
        double penaltyOverstay = billingService.calculateOverstayPenalty(70);
        assertEquals(10.0, penaltyOverstay);
    }

    @Test
    void testServiceBundleCalculation() {
        ParkingSlot slot = new ParkingSlot("A-01", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 10, 50, 4.0, false, null);

        ServicePackage wash = new ServicePackage("WASH", "Wash", ServiceCategory.CLEANING, 15.0, 20, "Wash", "droplet", "POP", "");
        List<ServicePackage> services = List.of(wash);

        PriceEstimateDto quote = billingService.calculateEstimate(slot, 2.0, services, LocalTime.of(14, 0));

        assertEquals(15.0, quote.getServicesTotal());
        assertEquals(23.0, quote.getSubtotal()); // 8.0 + 15.0 = 23.0
    }
}
