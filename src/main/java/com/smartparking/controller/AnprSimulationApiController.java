package com.smartparking.controller;

import com.smartparking.dto.SimulationAnprDto;
import com.smartparking.model.AnprEvent;
import com.smartparking.service.AnprSimulationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/anpr")
@CrossOrigin(origins = "*")
public class AnprSimulationApiController {

    private final AnprSimulationService anprSimulationService;

    public AnprSimulationApiController(AnprSimulationService anprSimulationService) {
        this.anprSimulationService = anprSimulationService;
    }

    @PostMapping("/scan")
    public ResponseEntity<Map<String, Object>> simulateScan(@RequestBody SimulationAnprDto dto) {
        return ResponseEntity.ok(anprSimulationService.processAnprScan(dto));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<AnprEvent>> getRecentLogs() {
        return ResponseEntity.ok(anprSimulationService.getRecentEvents());
    }
}
