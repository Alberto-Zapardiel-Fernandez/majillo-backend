package com.majillo.backend.partner.web;

import com.majillo.backend.api.dto.BusinessPartnerRequest;
import com.majillo.backend.api.dto.Client;
import com.majillo.backend.api.generated.ClientsApi;
import com.majillo.backend.partner.service.ClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API de clientes comerciales.
 */
@RestController
@RequestMapping("/api/v1")
public class ClientController implements ClientsApi {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<Client>> listClients(Boolean activeOnly) {
        return ResponseEntity.ok(service.findAll(activeOnly == null || activeOnly));
    }

    @Override
    public ResponseEntity<Client> createClient(BusinessPartnerRequest request) {
        return ResponseEntity.status(201).body(service.create(request));
    }

    @Override
    public ResponseEntity<Client> getClient(UUID clientId) {
        return ResponseEntity.ok(service.findById(clientId));
    }

    @Override
    public ResponseEntity<Client> updateClient(UUID clientId, BusinessPartnerRequest request) {
        return ResponseEntity.ok(service.update(clientId, request));
    }

    @Override
    public ResponseEntity<Void> deactivateClient(UUID clientId) {
        service.deactivate(clientId);
        return ResponseEntity.noContent().build();
    }
}
