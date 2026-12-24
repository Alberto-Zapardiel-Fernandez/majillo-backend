package com.majillo.backend.partner.service;

import com.majillo.backend.api.dto.Supplier;
import com.majillo.backend.api.dto.SupplierRequest;
import com.majillo.backend.partner.repository.SupplierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Gestiona proveedores de Majillo.
 */
@Service
public class SupplierService {

    private final SupplierRepository repository;

    public SupplierService(SupplierRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Supplier> findAll(boolean activeOnly) {
        return (activeOnly
            ? repository.findAllByActiveTrueOrderByNameAsc()
            : repository.findAllByOrderByNameAsc())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public Supplier create(SupplierRequest request) {
        com.majillo.backend.partner.entity.Supplier supplier =
            new com.majillo.backend.partner.entity.Supplier(requireName(request.getName()));
        apply(supplier, request);
        return toResponse(repository.save(supplier));
    }

    @Transactional(readOnly = true)
    public Supplier findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public Supplier update(UUID id, SupplierRequest request) {
        com.majillo.backend.partner.entity.Supplier supplier = getEntity(id);
        apply(supplier, request);
        return toResponse(repository.save(supplier));
    }

    @Transactional
    public void deactivate(UUID id) {
        com.majillo.backend.partner.entity.Supplier supplier = getEntity(id);
        supplier.deactivate();
        repository.save(supplier);
    }

    private void apply(
        com.majillo.backend.partner.entity.Supplier supplier,
        SupplierRequest request
    ) {
        supplier.update(
            requireName(request.getName()),
            trimToNull(request.getTaxIdentifier()),
            trimToNull(request.getPhone()),
            trimToNull(request.getEmail()),
            trimToNull(request.getWebsite()),
            trimToNull(request.getNotes())
        );
    }

    private com.majillo.backend.partner.entity.Supplier getEntity(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Proveedor no encontrado"
        ));
    }

    private Supplier toResponse(com.majillo.backend.partner.entity.Supplier supplier) {
        return new Supplier()
            .id(supplier.getId())
            .name(supplier.getName())
            .taxIdentifier(supplier.getTaxIdentifier())
            .phone(supplier.getPhone())
            .email(supplier.getEmail())
            .website(supplier.getWebsite())
            .notes(supplier.getNotes())
            .active(supplier.isActive());
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String requireName(String value) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name no puede estar vacío");
        }
        return value.trim();
    }
}
