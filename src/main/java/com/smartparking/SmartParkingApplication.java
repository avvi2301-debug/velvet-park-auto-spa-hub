package com.smartparking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartParkingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartParkingApplication.class, args);
        System.out.println("==================================================================");
        System.out.println(">>> Smart Reservation Parking & Vehicle Service System is RUNNING!");
        System.out.println(">>> Open your web browser at: http://localhost:8081");
        System.out.println("==================================================================");
    }
}
