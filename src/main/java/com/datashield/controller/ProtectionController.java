package com.datashield.controller;

import com.datashield.dto.CpfValidationRequest;
import com.datashield.dto.CpfValidationResponse;
import com.datashield.dto.MaskRequest;
import com.datashield.dto.MaskResponse;
import com.datashield.dto.SecurityScanRequest;
import com.datashield.dto.SecurityScanResponse;
import com.datashield.service.DataShieldService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProtectionController {

    private final DataShieldService dataShieldService;

    public ProtectionController(DataShieldService dataShieldService) {
        this.dataShieldService = dataShieldService;
    }

    @PostMapping("/validate/cpf")
    public CpfValidationResponse validateCpf(
            @Valid @RequestBody CpfValidationRequest request
    ) {
        return dataShieldService.validateCpf(request);
    }

    @PostMapping("/protection/mask")
    public MaskResponse maskData(
            @Valid @RequestBody MaskRequest request
    ) {
        return dataShieldService.maskData(request);
    }

    @PostMapping("/security/scan")
    public SecurityScanResponse scanInput(
            @Valid @RequestBody SecurityScanRequest request
    ) {
        return dataShieldService.scanInput(request);
    }
}
