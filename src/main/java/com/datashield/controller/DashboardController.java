package com.datashield.controller;

import com.datashield.dto.DashboardMetricsResponse;
import com.datashield.service.DataShieldService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DataShieldService dataShieldService;

    public DashboardController(DataShieldService dataShieldService) {
        this.dataShieldService = dataShieldService;
    }

    @GetMapping("/metrics")
    public DashboardMetricsResponse getMetrics() {
        return dataShieldService.getDashboardMetrics();
    }
}
