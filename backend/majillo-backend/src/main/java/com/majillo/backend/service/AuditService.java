package com.majillo.backend.service;

import com.majillo.backend.entity.AuditEvent;
import com.majillo.backend.repository.AuditEventRepository;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/** Registra operaciones sensibles con el actor autenticado. */
@Service
public class AuditService {
  private final AuditEventRepository events;

  public AuditService(AuditEventRepository events) {
    this.events = events;
  }

  public void record(String action, String entityType, UUID entityId, String details) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String actor =
        authentication == null || authentication.getName() == null
            ? "system"
            : authentication.getName();
    events.save(new AuditEvent(actor, action, entityType, entityId, details));
  }
}
