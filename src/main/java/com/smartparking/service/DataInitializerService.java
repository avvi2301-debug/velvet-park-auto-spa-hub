package com.smartparking.service;

import com.smartparking.dto.BookingRequestDto;
import com.smartparking.model.*;
import com.smartparking.repository.ParkingSlotRepository;
import com.smartparking.repository.ReservationRepository;
import com.smartparking.repository.ServicePackageRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class DataInitializerService implements ApplicationRunner {

    private final ParkingSlotRepository slotRepository;
    private final ServicePackageRepository servicePackageRepository;
    private final ReservationService reservationService;
    private final ReservationRepository reservationRepository;
    private final QrCodeGeneratorService qrCodeGeneratorService;

    public DataInitializerService(ParkingSlotRepository slotRepository,
                                  ServicePackageRepository servicePackageRepository,
                                  ReservationService reservationService,
                                  ReservationRepository reservationRepository,
                                  QrCodeGeneratorService qrCodeGeneratorService) {
        this.slotRepository = slotRepository;
        this.servicePackageRepository = servicePackageRepository;
        this.reservationService = reservationService;
        this.reservationRepository = reservationRepository;
        this.qrCodeGeneratorService = qrCodeGeneratorService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (servicePackageRepository.count() == 0) {
            initServices();
        }

        if (slotRepository.count() == 0) {
            initParkingSlots();
            seedDemoReservations();
        }

        backfillMissingQrCodes();
    }

    private void initServices() {
        List<ServicePackage> services = Arrays.asList(
            new ServicePackage(
                "WASH_FOAM",
                "Rose Petal Snow Foam Wash & Air Dry",
                ServiceCategory.CLEANING,
                16.0,
                25,
                "pH-balanced snow foam bath with botanical rose extracts, rim de-ironing, and ultra-plush microfiber towel dry.",
                "sparkles",
                "FAVORITE 💖",
                "/images/spa-wash.svg"
            ),
            new ServicePackage(
                "DETAILING_CERAMIC",
                "Ceramic Mirror Gloss & Interior Steam",
                ServiceCategory.CLEANING,
                48.0,
                60,
                "Hydrophobic ceramic seal, deep leather conditioning, steam sanitized air vents, and streak-free mirror glass gloss.",
                "diamond",
                "LUXE GLAM ✨",
                "/images/spa-detailing.svg"
            ),
            new ServicePackage(
                "AROMA_STEAM",
                "French Rose & Vanilla Aromatherapy Detox",
                ServiceCategory.MAINTENANCE,
                22.0,
                30,
                "Ultrasonic botanical cabin mist with organic French Damask rose and warm vanilla, removing allergen particles.",
                "flower",
                "BESPOKE 🌸",
                "/images/spa-fragrance.svg"
            ),
            new ServicePackage(
                "INSPECT_SAFETY",
                "360° Safety Diagnostic & Tire Silk Gloss",
                ServiceCategory.INSPECTION,
                24.0,
                35,
                "Computerized multi-point brake and battery audit, tire pressure balance, and deep satin black tire silk conditioning.",
                "shield",
                "SAFETY FIRST 🛡️",
                "/images/service-inspection.svg"
            ),
            new ServicePackage(
                "EV_RAPID_CHARGE",
                "50kW Rapid EV Charge & Battery Health",
                ServiceCategory.EV_CHARGING,
                19.0,
                40,
                "Rapid DC fast charge boosting battery level to 80%+ while you shop or dine, plus detailed battery health score.",
                "zap",
                "ECO RAPID ⚡",
                "/images/spa-ev.svg"
            )
        );

        servicePackageRepository.saveAll(services);
    }

    private void initParkingSlots() {
        // Zone A: Near Elevator Glass Lobby - Well-lit SafeZone
        List<ParkingSlot> slots = Arrays.asList(
            new ParkingSlot("A-01", "Zone A - Glass Elevator Lobby", 1, VehicleType.FOUR_WHEELER_SEDAN, 8, 45, 4.0, false, null),
            new ParkingSlot("A-02", "Zone A - Glass Elevator Lobby", 1, VehicleType.FOUR_WHEELER_SEDAN, 12, 42, 4.0, false, null),
            new ParkingSlot("A-03", "Zone A - Glass Elevator Lobby", 1, VehicleType.FOUR_WHEELER_SEDAN, 16, 40, 4.0, false, null),
            new ParkingSlot("A-04", "Zone A - Extra-Wide Comfort Bay", 1, VehicleType.FOUR_WHEELER_SUV,   20, 36, 5.5, false, null),
            new ParkingSlot("A-05", "Zone A - Extra-Wide Comfort Bay", 1, VehicleType.FOUR_WHEELER_SUV,   25, 32, 5.5, false, null),
            new ParkingSlot("A-06", "Zone A - Level 2 Skybridge",      2, VehicleType.FOUR_WHEELER_SEDAN, 30, 50, 3.5, false, null),

            // Zone B: EV Fast Charging Salon
            new ParkingSlot("B-01", "Zone B - EV Charging Salon", 1, VehicleType.ELECTRIC_VEHICLE, 18, 25, 4.5, true, 50),
            new ParkingSlot("B-02", "Zone B - EV Charging Salon", 1, VehicleType.ELECTRIC_VEHICLE, 22, 22, 4.5, true, 50),
            new ParkingSlot("B-03", "Zone B - EV Charging Salon", 1, VehicleType.ELECTRIC_VEHICLE, 26, 20, 4.5, true, 50),
            new ParkingSlot("B-04", "Zone B - EV Charging Salon", 1, VehicleType.ELECTRIC_VEHICLE, 30, 18, 4.5, true, 100),
            new ParkingSlot("B-05", "Zone B - EV Charging Salon", 2, VehicleType.ELECTRIC_VEHICLE, 38, 28, 4.0, true, 50),

            // Zone C: Two-Wheeler Arena
            new ParkingSlot("C-01", "Zone C - 2W Boutique", 1, VehicleType.TWO_WHEELER, 10, 35, 2.0, false, null),
            new ParkingSlot("C-02", "Zone C - 2W Boutique", 1, VehicleType.TWO_WHEELER, 14, 32, 2.0, false, null),
            new ParkingSlot("C-03", "Zone C - 2W Boutique", 1, VehicleType.TWO_WHEELER, 18, 28, 2.0, false, null),
            new ParkingSlot("C-04", "Zone C - 2W Boutique", 1, VehicleType.TWO_WHEELER, 22, 25, 2.0, false, null),
            new ParkingSlot("C-05", "Zone C - 2W Boutique", 2, VehicleType.TWO_WHEELER, 30, 40, 1.5, false, null),
            new ParkingSlot("C-06", "Zone C - 2W Boutique", 2, VehicleType.TWO_WHEELER, 34, 38, 1.5, false, null),

            // Zone D: VIP Detailing Lounge
            new ParkingSlot("D-01", "Zone D - VIP Detailing Lounge", 1, VehicleType.FOUR_WHEELER_SUV,   45, 10, 6.0, true, 50),
            new ParkingSlot("D-02", "Zone D - VIP Detailing Lounge", 1, VehicleType.FOUR_WHEELER_SEDAN, 40, 12, 5.0, false, null),
            new ParkingSlot("D-03", "Zone D - VIP Detailing Lounge", 1, VehicleType.FOUR_WHEELER_SEDAN, 38, 15, 5.0, false, null),
            new ParkingSlot("D-04", "Zone D - VIP Detailing Lounge", 1, VehicleType.FOUR_WHEELER_SUV,   35, 18, 6.0, false, null)
        );

        slotRepository.saveAll(slots);
    }

    private void seedDemoReservations() {
        try {
            BookingRequestDto b1 = new BookingRequestDto();
            b1.setVehicleNumber("MH-12-EV-9999");
            b1.setDriverName("Rohan Verma");
            b1.setDriverPhone("+91 98765 43210");
            b1.setDriverEmail("rohan@example.com");
            b1.setVehicleType(VehicleType.ELECTRIC_VEHICLE);
            b1.setPreferredGate("Gate A");
            b1.setDurationHours(3.0);
            b1.setServiceCodes(Arrays.asList("EV_RAPID_CHARGE", "WASH_FOAM"));
            Reservation r1 = reservationService.createReservation(b1);
            reservationService.checkIn(r1.getReservationCode());
            reservationService.updateServiceProgress(r1.getReservationCode(), ReservationStatus.SERVICE_IN_PROGRESS);

            BookingRequestDto b2 = new BookingRequestDto();
            b2.setVehicleNumber("MH-14-AB-3421");
            b2.setDriverName("Ananya Sharma");
            b2.setDriverPhone("+91 91234 56789");
            b2.setDriverEmail("ananya@example.com");
            b2.setVehicleType(VehicleType.FOUR_WHEELER_SEDAN);
            b2.setPreferredGate("Gate B");
            b2.setDurationHours(2.0);
            b2.setServiceCodes(List.of("DETAILING_CERAMIC"));
            reservationService.createReservation(b2);
        } catch (Exception ignored) {
        }
    }

    private void backfillMissingQrCodes() {
        try {
            List<Reservation> allReservations = reservationRepository.findAll();
            for (Reservation r : allReservations) {
                if (r.getQrCodeBase64() == null || r.getQrCodeBase64().length() < 20) {
                    String bay = r.getSlot() != null ? r.getSlot().getSlotNumber() : "A-01";
                    String gate = r.getPreferredGate() != null ? r.getPreferredGate() : "Gate A";
                    String payload = String.format(
                        "{\"resCode\":\"%s\",\"plate\":\"%s\",\"bay\":\"%s\",\"gate\":\"%s\"}",
                        r.getReservationCode(), r.getVehicleNumber(), bay, gate
                    );
                    String generatedQr = qrCodeGeneratorService.generateQrCodeBase64(payload, 260, 260);
                    r.setQrCodeBase64(generatedQr);
                    reservationRepository.save(r);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
