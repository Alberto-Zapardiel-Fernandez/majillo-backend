package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Evento inmutable de auditoría de una operación administrativa sensible. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "audit_events")
public class AuditEvent {
  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 320)
  private String actor;

  @Column(nullable = false, length = 80)
  private String action;

  @Column(name = "entity_type", nullable = false, length = 80)
  private String entityType;

  @Column(name = "entity_id")
  private UUID entityId;

  @Column(columnDefinition = "TEXT")
  private String details;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  public AuditEvent(String actor, String action, String entityType, UUID entityId, String details) {
    this.actor = actor;
    this.action = action;
    this.entityType = entityType;
    this.entityId = entityId;
    this.details = details;
  }
}
