package com.majillo.backend.partner.service;

import com.majillo.backend.api.dto.BusinessPartnerRequest;
import com.majillo.backend.api.dto.Client;
import com.majillo.backend.partner.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Gestiona clientes comerciales.
 */
@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Client> findAll(boolean activeOnly) {
        return (activeOnly
            ? repository.findAllByActiveTrueOrderByNameAsc()
            : repository.findAllByOrderByNameAsc())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public Client create(BusinessPartnerRequest request) {
        com.majillo.backend.partner.entity.Client client =
            new com.majillo.backend.partner.entity.Client(requireName(request.getName()));
        apply(client, request);
        return toResponse(repository.save(client));
    }

    @Transactional(readOnly = true)
    public Client findById(UUID id) {
        return toResponse(getEntity(id));
    }

    @Transactional
    public Client update(UUID id, BusinessPartnerRequest request) {
        com.majillo.backend.partner.entity.Client client = getEntity(id);
        client.update(
            requireName(request.getName()),
            trimToNull(request.getCompanyName()),
            trimToNull(request.getTaxIdentifier()),
            trimToNull(request.getPhone()),
            trimToNull(request.getEmail()),
            trimToNull(request.getAddress()),
            trimToNull(request.getNotes())
        );
        return toResponse(repository.save(client));
    }

    @Transactional
    public void deactivate(UUID id) {
        com.majillo.backend.partner.entity.Client client = getEntity(id);
        client.deactivate();
        repository.save(client);
    }

    private void apply(
        com.majillo.backend.partner.entity.Client client,
        BusinessPartnerRequest request
    ) {
        client.update(
            requireName(request.getName()),
            trimToNull(request.getCompanyName()),
            trimToNull(request.getTaxIdentifier()),
            trimToNull(request.getPhone()),
            trimToNull(request.getEmail()),
            trimToNull(request.getAddress()),
            trimToNull(request.getNotes())
        );
    }

    private com.majillo.backend.partner.entity.Client getEntity(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Cliente no encontrado"
        ));
    }

    private Client toResponse(com.majillo.backend.partner.entity.Client client) {
        return new Client()
            .id(client.getId())
            .name(client.getName())
            .companyName(client.getCompanyName())
            .taxIdentifier(client.getTaxIdentifier())
            .phone(client.getPhone())
            .email(client.getEmail())
            .address(client.getAddress())
            .notes(client.getNotes())
            .active(client.isActive());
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
