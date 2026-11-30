-- =====================================================================
-- SMART RESERVATION PARKING & VEHICLE SERVICE SYSTEM
-- Complete MySQL 8.0 DDL & Pre-Seeded Dataset
-- Database: smart_parking_db
-- =====================================================================

CREATE DATABASE IF NOT EXISTS smart_parking_db;
USE smart_parking_db;

-- 1. Parking Slots Table
CREATE TABLE IF NOT EXISTS parking_slots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slot_number VARCHAR(20) NOT NULL UNIQUE,
    zone VARCHAR(80) NOT NULL,
    floor_level INT NOT NULL DEFAULT 1,
    supported_vehicle_type VARCHAR(50) NOT NULL,
    distance_to_gatea INT NOT NULL,
    distance_to_gateb INT NOT NULL,
    hourly_rate DOUBLE NOT NULL,
    has_ev_charger BOOLEAN NOT NULL DEFAULT FALSE,
    charger_power_kw INT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'AVAILABLE',
    current_reservation_code VARCHAR(50) NULL,
    last_updated DATETIME NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Service Packages Catalog Table
CREATE TABLE IF NOT EXISTS service_packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DOUBLE NOT NULL,
    duration_minutes INT NOT NULL,
    description VARCHAR(500) NULL,
    icon VARCHAR(50) NULL,
    badge VARCHAR(50) NULL,
    image_url VARCHAR(255) NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Reservations Table
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reservation_code VARCHAR(40) NOT NULL UNIQUE,
    vehicle_number VARCHAR(30) NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    driver_phone VARCHAR(20) NULL,
    driver_email VARCHAR(100) NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    slot_id BIGINT NOT NULL,
    preferred_gate VARCHAR(30) DEFAULT 'Gate A',
    start_time DATETIME NOT NULL,
    expected_end_time DATETIME NOT NULL,
    actual_check_in_time DATETIME NULL,
    actual_check_out_time DATETIME NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'CONFIRMED',
    estimated_parking_fee DOUBLE NOT NULL DEFAULT 0.0,
    estimated_services_fee DOUBLE NOT NULL DEFAULT 0.0,
    estimated_total DOUBLE NOT NULL DEFAULT 0.0,
    qr_code_base64 LONGTEXT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_res_slot FOREIGN KEY (slot_id) REFERENCES parking_slots(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Reservation Services Join Table
CREATE TABLE IF NOT EXISTS reservation_services (
    reservation_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    PRIMARY KEY (reservation_id, service_id),
    CONSTRAINT fk_rs_res FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE,
    CONSTRAINT fk_rs_svc FOREIGN KEY (service_id) REFERENCES service_packages(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Invoices & Billing Settlement Table
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(40) NOT NULL UNIQUE,
    reservation_id BIGINT NOT NULL UNIQUE,
    vehicle_number VARCHAR(30) NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    slot_number VARCHAR(20) NOT NULL,
    booked_hours DOUBLE NOT NULL,
    actual_hours DOUBLE NOT NULL,
    parking_fee DOUBLE NOT NULL,
    services_fee DOUBLE NOT NULL,
    overstay_minutes BIGINT NOT NULL DEFAULT 0,
    overstay_penalty DOUBLE NOT NULL DEFAULT 0.0,
    peak_hour_surcharge DOUBLE NOT NULL DEFAULT 0.0,
    subtotal DOUBLE NOT NULL,
    tax DOUBLE NOT NULL,
    grand_total DOUBLE NOT NULL,
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PAID',
    payment_method VARCHAR(50) DEFAULT 'Fastag / Unified Digital Pay',
    issued_at DATETIME NOT NULL,
    CONSTRAINT fk_inv_res FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. ANPR Camera Events Log Table
CREATE TABLE IF NOT EXISTS anpr_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    gate VARCHAR(30) NOT NULL,
    license_plate VARCHAR(30) NOT NULL,
    direction VARCHAR(20) NOT NULL,
    matched_reservation_code VARCHAR(40) NULL,
    slot_number VARCHAR(20) NULL,
    barrier_status VARCHAR(20) NOT NULL,
    confidence_score DOUBLE NOT NULL,
    timestamp DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =====================================================================
-- PRE-POPULATE 21 PARKING SLOTS (AVAILABLE, RESERVED, OCCUPIED)
-- =====================================================================
INSERT INTO parking_slots (id, slot_number, zone, floor_level, supported_vehicle_type, distance_to_gatea, distance_to_gateb, hourly_rate, has_ev_charger, charger_power_kw, status, current_reservation_code, last_updated) VALUES
(1, 'A-01', 'Zone A - Glass Elevator Lobby', 1, 'FOUR_WHEELER_SEDAN', 8, 45, 4.0, FALSE, NULL, 'RESERVED_LOCKED', 'RES-842109', NOW()),
(2, 'A-02', 'Zone A - Glass Elevator Lobby', 1, 'FOUR_WHEELER_SEDAN', 12, 42, 4.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(3, 'A-03', 'Zone A - Glass Elevator Lobby', 1, 'FOUR_WHEELER_SEDAN', 16, 40, 4.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(4, 'A-04', 'Zone A - Extra-Wide Comfort Bay', 1, 'FOUR_WHEELER_SUV', 20, 36, 5.5, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(5, 'A-05', 'Zone A - Extra-Wide Comfort Bay', 1, 'FOUR_WHEELER_SUV', 25, 32, 5.5, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(6, 'A-06', 'Zone A - Level 2 Skybridge', 2, 'FOUR_WHEELER_SEDAN', 30, 50, 3.5, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(7, 'B-01', 'Zone B - EV Charging Salon', 1, 'ELECTRIC_VEHICLE', 18, 25, 4.5, TRUE, 50, 'OCCUPIED', 'RES-109482', NOW()),
(8, 'B-02', 'Zone B - EV Charging Salon', 1, 'ELECTRIC_VEHICLE', 22, 22, 4.5, TRUE, 50, 'AVAILABLE', NULL, NOW()),
(9, 'B-03', 'Zone B - EV Charging Salon', 1, 'ELECTRIC_VEHICLE', 26, 20, 4.5, TRUE, 50, 'AVAILABLE', NULL, NOW()),
(10, 'B-04', 'Zone B - EV Charging Salon', 1, 'ELECTRIC_VEHICLE', 30, 18, 4.5, TRUE, 100, 'AVAILABLE', NULL, NOW()),
(11, 'B-05', 'Zone B - EV Charging Salon', 2, 'ELECTRIC_VEHICLE', 38, 28, 4.0, TRUE, 50, 'AVAILABLE', NULL, NOW()),
(12, 'C-01', 'Zone C - 2W Boutique', 1, 'TWO_WHEELER', 10, 35, 2.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(13, 'C-02', 'Zone C - 2W Boutique', 1, 'TWO_WHEELER', 14, 32, 2.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(14, 'C-03', 'Zone C - 2W Boutique', 1, 'TWO_WHEELER', 18, 28, 2.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(15, 'C-04', 'Zone C - 2W Boutique', 1, 'TWO_WHEELER', 22, 25, 2.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(16, 'C-05', 'Zone C - 2W Boutique', 2, 'TWO_WHEELER', 30, 40, 1.5, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(17, 'C-06', 'Zone C - 2W Boutique', 2, 'TWO_WHEELER', 34, 38, 1.5, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(18, 'D-01', 'Zone D - VIP Detailing Lounge', 1, 'FOUR_WHEELER_SUV', 45, 10, 6.0, TRUE, 50, 'AVAILABLE', NULL, NOW()),
(19, 'D-02', 'Zone D - VIP Detailing Lounge', 1, 'FOUR_WHEELER_SEDAN', 40, 12, 5.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(20, 'D-03', 'Zone D - VIP Detailing Lounge', 1, 'FOUR_WHEELER_SEDAN', 38, 15, 5.0, FALSE, NULL, 'AVAILABLE', NULL, NOW()),
(21, 'D-04', 'Zone D - VIP Detailing Lounge', 1, 'FOUR_WHEELER_SUV', 35, 18, 6.0, FALSE, NULL, 'AVAILABLE', NULL, NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status), current_reservation_code = VALUES(current_reservation_code);

-- =====================================================================
-- PRE-POPULATE 5 AUTO-SPA LUXURY PACKAGES
-- =====================================================================
INSERT INTO service_packages (id, code, name, category, price, duration_minutes, description, icon, badge, image_url, active) VALUES
(1, 'WASH_FOAM', 'Rose Petal Snow Foam Wash & Air Dry', 'CLEANING', 16.0, 25, 'pH-balanced snow foam bath with botanical rose extracts, rim de-ironing, and ultra-plush microfiber towel dry.', 'sparkles', 'FAVORITE 💖', '/images/spa-wash.svg', TRUE),
(2, 'DETAILING_CERAMIC', 'Ceramic Mirror Gloss & Interior Steam', 'CLEANING', 48.0, 60, 'Hydrophobic ceramic seal, deep leather conditioning, steam sanitized air vents, and streak-free mirror glass gloss.', 'diamond', 'LUXE GLAM ✨', '/images/spa-detailing.svg', TRUE),
(3, 'AROMA_STEAM', 'French Rose & Vanilla Aromatherapy Detox', 'MAINTENANCE', 22.0, 30, 'Ultrasonic botanical cabin mist with organic French Damask rose and warm vanilla, removing allergen particles.', 'flower', 'BESPOKE 🌸', '/images/spa-fragrance.svg', TRUE),
(4, 'INSPECT_SAFETY', '360° Safety Diagnostic & Tire Silk Gloss', 'INSPECTION', 24.0, 35, 'Computerized multi-point brake and battery audit, tire pressure balance, and deep satin black tire silk conditioning.', 'shield', 'SAFETY FIRST 🛡️', '/images/service-inspection.svg', TRUE),
(5, 'EV_RAPID_CHARGE', '50kW Rapid EV Charge & Battery Health', 'EV_CHARGING', 19.0, 40, 'Rapid DC fast charge boosting battery level to 80%+ while you shop or dine, plus detailed battery health score.', 'zap', 'ECO RAPID ⚡', '/images/spa-ev.svg', TRUE)
ON DUPLICATE KEY UPDATE price = VALUES(price);

-- =====================================================================
-- DEMO RESERVATIONS
-- =====================================================================
INSERT INTO reservations (id, reservation_code, vehicle_number, driver_name, driver_phone, driver_email, vehicle_type, slot_id, preferred_gate, start_time, expected_end_time, actual_check_in_time, status, estimated_parking_fee, estimated_services_fee, estimated_total, created_at) VALUES
(1, 'RES-109482', 'MH-12-EV-9999', 'Rohan Verma', '+91 98765 43210', 'rohan@example.com', 'ELECTRIC_VEHICLE', 7, 'Gate A', NOW(), DATE_ADD(NOW(), INTERVAL 3 HOUR), NOW(), 'CHECKED_IN', 13.50, 35.00, 48.50, NOW()),
(2, 'RES-842109', 'MH-14-AB-3421', 'Ananya Sharma', '+91 91234 56789', 'ananya@example.com', 'FOUR_WHEELER_SEDAN', 1, 'Gate B', NOW(), DATE_ADD(NOW(), INTERVAL 2 HOUR), NULL, 'CONFIRMED', 8.00, 48.00, 56.00, NOW())
ON DUPLICATE KEY UPDATE status = VALUES(status);

-- View the Summary Breakdown (Counts of each status):
SELECT status, COUNT(*) AS total_count 
FROM parking_slots 
GROUP BY status;

-- View ONLY the Available Slots:
SELECT slot_number, zone, supported_vehicle_type, hourly_rate, status 
FROM parking_slots 
WHERE status = 'AVAILABLE';

-- View ONLY the Occupied Slots:
SELECT slot_number, zone, supported_vehicle_type, current_reservation_code, status 
FROM parking_slots 
WHERE status = 'OCCUPIED';

-- View ONLY the Reserved & Locked Slots:
SELECT slot_number, zone, current_reservation_code, status 
FROM parking_slots 
WHERE status = 'RESERVED_LOCKED';

-- To change a specific bay (e.g. Bay B-01) to Available:
UPDATE parking_slots 
SET status = 'AVAILABLE', current_reservation_code = NULL 
WHERE slot_number = 'A-01';

-- To change ALL Occupied bays to Available at once:
UPDATE parking_slots 
SET status = 'AVAILABLE', current_reservation_code = NULL 
WHERE status = 'OCCUPIED';

--  Verify the Change
SELECT slot_number, status, current_reservation_code 
FROM parking_slots 
WHERE slot_number = 'A-01';

-- Replace 1 with your target ID number:
DELETE FROM smart_parking_db.reservations WHERE id = 3;
COMMIT;

--  If you want to CLEAR ALL reservations and reset the ID counter back to 1
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE smart_parking_db.reservation_services;
TRUNCATE TABLE smart_parking_db.invoices;
TRUNCATE TABLE smart_parking_db.reservations;
-- Reset all parking bays back to AVAILABLE
UPDATE smart_parking_db.parking_slots 
SET status = 'AVAILABLE', current_reservation_code = NULL;
SET FOREIGN_KEY_CHECKS = 1;
SELECT * FROM smart_parking_db.reservations;