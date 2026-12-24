package com.majillo.backend.auth.repository;

import com.majillo.backend.auth.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Acceso persistente a usuarios internos.
 */
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    /**
     * Busca un usuario por email ignorando diferencias de mayúsculas.
     *
     * @param email email normalizado
     * @return usuario encontrado, si existe
     */
    Optional<AppUser> findByEmailIgnoreCase(String email);
}
