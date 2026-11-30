package com.smartparking;

import com.smartparking.model.ParkingSlot;
import com.smartparking.model.SlotStatus;
import com.smartparking.model.VehicleType;
import com.smartparking.repository.ParkingSlotRepository;
import com.smartparking.service.SlotAllocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class SlotAllocationServiceTest {

    private ParkingSlotRepository slotRepository;
    private SlotAllocationService slotAllocationService;

    @BeforeEach
    void setUp() {
        slotRepository = Mockito.mock(ParkingSlotRepository.class);
        slotAllocationService = new SlotAllocationService(slotRepository);
    }

    @Test
    void testNearestBayBestFitPrioritizesCloserSlot() {
        ParkingSlot farSlot = new ParkingSlot("A-05", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 50, 20, 4.0, false, null);
        farSlot.setId(1L);

        ParkingSlot closeSlot = new ParkingSlot("A-01", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 12, 60, 4.0, false, null);
        closeSlot.setId(2L);

        List<ParkingSlot> availableSlots = Arrays.asList(farSlot, closeSlot);
        when(slotRepository.findByStatus(SlotStatus.AVAILABLE)).thenReturn(availableSlots);
        when(slotRepository.save(any(ParkingSlot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When requesting Gate A, closeSlot has distance 12m vs farSlot 50m
        ParkingSlot allocated = slotAllocationService.allocateAndLockBestSlot(VehicleType.FOUR_WHEELER_SEDAN, "Gate A", 2.0);

        assertNotNull(allocated);
        assertEquals("A-01", allocated.getSlotNumber());
        assertEquals(SlotStatus.RESERVED_LOCKED, allocated.getStatus());
    }

    @Test
    void testEvVehicleAllocationPrefersEvCharger() {
        ParkingSlot nonEvSlot = new ParkingSlot("A-02", "Zone A", 1, VehicleType.FOUR_WHEELER_SEDAN, 15, 60, 4.0, false, null);
        nonEvSlot.setId(1L);

        ParkingSlot evSlot = new ParkingSlot("B-01", "Zone B", 1, VehicleType.ELECTRIC_VEHICLE, 15, 60, 4.5, true, 50);
        evSlot.setId(2L);

        when(slotRepository.findByStatus(SlotStatus.AVAILABLE)).thenReturn(Arrays.asList(nonEvSlot, evSlot));
        when(slotRepository.save(any(ParkingSlot.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ParkingSlot allocated = slotAllocationService.allocateAndLockBestSlot(VehicleType.ELECTRIC_VEHICLE, "Gate A", 2.0);

        assertNotNull(allocated);
        assertTrue(allocated.getHasEvCharger());
        assertEquals("B-01", allocated.getSlotNumber());
    }
}
