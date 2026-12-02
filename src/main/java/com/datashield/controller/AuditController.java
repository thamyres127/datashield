package com.datashield.controller;

import com.datashield.entity.SecurityEvent;
import com.datashield.entity.SecurityIncident;
import com.datashield.service.DataShieldService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuditController {

    private final DataShieldService dataShieldService;

    public AuditController(DataShieldService dataShieldService) {
        this.dataShieldService = dataShieldService;
    }

    @GetMapping("/events")
    public List<SecurityEvent> getEvents() {
        return dataShieldService.getEvents();
    }

    @GetMapping("/incidents")
    public List<SecurityIncident> getIncidents() {
        return dataShieldService.getIncidents();
    }
}
