package com.majillo.backend.auth.repository;

import com.majillo.backend.auth.entity.RefreshSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Acceso persistente a sesiones de refresh.
 */
public interface RefreshSessionRepository extends JpaRepository<RefreshSession, UUID> {

    /**
     * Busca una sesión por el hash del refresh token.
     *
     * @param tokenHash hash del token
     * @return sesión encontrada, si existe
     */
    Optional<RefreshSession> findByTokenHash(String tokenHash);
}
