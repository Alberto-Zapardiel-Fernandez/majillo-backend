package com.majillo.backend.controller;

import com.majillo.backend.entity.AuditEvent;
import com.majillo.backend.repository.AuditEventRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Consulta administrativa de los últimos eventos auditables. */
@RestController
@RequestMapping("/api/v1/audit-events")
public class AuditController {
  private final AuditEventRepository events;

  public AuditController(AuditEventRepository events) {
    this.events = events;
  }

  @GetMapping
  public List<AuditEvent> list() {
    return events.findTop100ByOrderByCreatedAtDesc();
  }
}
