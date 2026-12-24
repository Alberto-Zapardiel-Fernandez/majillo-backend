package com.majillo.backend.company.web;

import com.majillo.backend.api.dto.CompanySettings;
import com.majillo.backend.api.dto.CompanySettingsRequest;
import com.majillo.backend.api.generated.CompanySettingsApi;
import com.majillo.backend.company.service.CompanySettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API de configuración de la empresa.
 */
@RestController
@RequestMapping("/api/v1")
public class CompanySettingsController implements CompanySettingsApi {

    private final CompanySettingsService service;

    public CompanySettingsController(CompanySettingsService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<CompanySettings> getCompanySettings() {
        return ResponseEntity.ok(service.get());
    }

    @Override
    public ResponseEntity<CompanySettings> saveCompanySettings(CompanySettingsRequest request) {
        return ResponseEntity.ok(service.save(request));
    }
}
