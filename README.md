# Smart Reservation Parking & Vehicle Service System

An enterprise-grade, integrated backend engine and aesthetic web platform combining real-time parking slot allocation with scheduled vehicle care services.

> **Java Mini Project**  
> **Authors**:  
> - **Surbhi Kokate** — *Java Backend & Algorithm Engineer*  
> - **Avanti Bitla** — *App UI/UX & API Architect*  
> **Inquiries**: `parkingsytem@gmail.com`

---

## 🌟 Key Features

1. **Dual Utility Engine**:
   - Reserve guaranteed parking bays and bundle vehicle care services (Touchless Foam Wash, Interior Detailing, OBD-II Safety Check, Synthetic Oil Service, EV Rapid Charging) during the vehicle's parked stay.
2. **Nearest-Bay Best-Fit Allocation**:
   - Object-Oriented algorithm that scores available bays based on vehicle dimension compatibility (2W, 4W Sedan/SUV, EV), proximity to destination gates (Gate A / Gate B), and floor levels.
   - Concurrency locking with `ReentrantLock` guarantees thread-safe, race-free bay allocation.
3. **Dynamic Fee Engine**:
   - Calculates base hourly rates, service add-ons, and peak-hour rush surcharge multipliers (1.25x).
   - Accurately tracks check-in and check-out timestamps to calculate overstay penalty fees with a 10-minute grace window.
4. **Digital Pass & QR Code Engine**:
   - Generates scannable, cryptographically verifiable Base64 QR code passes for automatic gate check-in.
5. **ANPR Camera Gate Simulator**:
   - Simulates Automatic License Plate Recognition camera scans at entry/exit gates with laser sweep HUD, confidence scoring, and automated barrier arm lifting.
6. **Digital Twin Interactive Bay Map**:
   - Visual 2D live telemetry floor plan showing real-time occupancy (Green = Available, Purple = Reserved, Red = Occupied, Blue = EV 50kW Charger).
7. **Built-In Academic Presentation Showcase**:
   - Interactive slide viewer rendering all 8 presentation slides directly inside the application.

---

## 🛠️ Technology Stack

- **Backend**: Java 25 (LTS), Spring Boot 3.5.16, Spring Data JPA, Hibernate ORM
- **Database**: MySQL 8.0 (with automated embedded fallback mode)
- **Barcodes/Passes**: ZXing QR Code Core & JavaSE
- **Frontend**: HTML5, Modern CSS3 (Cubic-bezier transitions, cyber-luminescent glassmorphism), Vanilla JavaScript ES6+
- **Testing**: JUnit 5, Mockito
- **Build**: Apache Maven

---

## 🚀 How to Run the Project

### Option 1: Double-Click Batch File (Windows)
Double-click `run.bat` in this folder:
```cmd
run.bat
```

### Option 2: Run via Maven
Open terminal/PowerShell in this directory:
```bash
mvn spring-boot:run
```

Once started, open your web browser at:
👉 **`http://localhost:8081`**

---

## 🐬 MySQL Database Configuration

The application is pre-configured to connect to MySQL 8.0 on `localhost:3306`:
- Database: `smart_parking_db` (automatically created if not present)
- Username: `root`
- Password: Set in `src/main/resources/application.properties` or provide via environment variable:
  ```cmd
  set MYSQL_PASSWORD=your_password
  mvn spring-boot:run
  ```
- Standalone SQL scripts are also provided in `schema.sql` for inspection in MySQL Workbench.

*(Note: If MySQL root credentials are not yet entered, the engine automatically activates a resilient embedded in-memory database so the website boots up and runs immediately!)*

---

## 🧪 Running Automated Unit Tests

To run the JUnit 5 test suite verifying algorithm allocation and fee engine calculations:
```bash
mvn test
```
