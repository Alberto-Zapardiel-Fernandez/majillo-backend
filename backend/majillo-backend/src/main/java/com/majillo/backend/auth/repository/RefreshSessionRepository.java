package com.majillo.backend.auth.repository;

import com.majillo.backend.auth.entity.RefreshSession;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso persistente a sesiones de refresh. */
public interface RefreshSessionRepository extends JpaRepository<RefreshSession, UUID> {

  /**
   * Busca una sesión por el hash del refresh token.
   *
   * @param tokenHash hash del token
   * @return sesión encontrada, si existe
   */
  Optional<RefreshSession> findByTokenHash(String tokenHash);
}
