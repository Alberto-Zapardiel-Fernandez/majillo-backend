package com.majillo.backend.repository;

import com.majillo.backend.entity.AuditEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a eventos de auditoría. */
public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
  List<AuditEvent> findTop100ByOrderByCreatedAtDesc();
}
