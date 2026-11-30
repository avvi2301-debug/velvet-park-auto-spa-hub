package com.smartparking.controller;

import com.smartparking.model.ServicePackage;
import com.smartparking.repository.ServicePackageRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class ServicePackageApiController {

    private final ServicePackageRepository servicePackageRepository;

    public ServicePackageApiController(ServicePackageRepository servicePackageRepository) {
        this.servicePackageRepository = servicePackageRepository;
    }

    @GetMapping
    public ResponseEntity<List<ServicePackage>> getAllServices() {
        return ResponseEntity.ok(servicePackageRepository.findByActiveTrueOrderByPriceAsc());
    }
}
