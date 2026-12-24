package com.majillo.backend.auth.repository;

import com.majillo.backend.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Acceso persistente a roles.
 */
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Busca un rol por su código estable.
     *
     * @param code código del rol
     * @return rol encontrado, si existe
     */
    Optional<Role> findByCode(String code);
}
