package com.majillo.backend.partner.web;

import com.majillo.backend.api.dto.Supplier;
import com.majillo.backend.api.dto.SupplierRequest;
import com.majillo.backend.api.generated.SuppliersApi;
import com.majillo.backend.partner.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API de proveedores.
 */
@RestController
@RequestMapping("/api/v1")
public class SupplierController implements SuppliersApi {

    private final SupplierService service;

    public SupplierController(SupplierService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<Supplier>> listSuppliers(Boolean activeOnly) {
        return ResponseEntity.ok(service.findAll(activeOnly == null || activeOnly));
    }

    @Override
    public ResponseEntity<Supplier> createSupplier(SupplierRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }

    @Override
    public ResponseEntity<Supplier> getSupplier(UUID supplierId) {
        return ResponseEntity.ok(service.findById(supplierId));
    }

    @Override
    public ResponseEntity<Supplier> updateSupplier(UUID supplierId, SupplierRequest request) {
        return ResponseEntity.ok(service.update(supplierId, request));
    }

    @Override
    public ResponseEntity<Void> deactivateSupplier(UUID supplierId) {
        service.deactivate(supplierId);
        return ResponseEntity.noContent().build();
    }
}
