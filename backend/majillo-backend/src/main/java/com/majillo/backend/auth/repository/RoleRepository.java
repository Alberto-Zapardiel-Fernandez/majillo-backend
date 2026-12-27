package com.majillo.backend.auth.repository;

import com.majillo.backend.auth.entity.Role;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso persistente a roles. */
public interface RoleRepository extends JpaRepository<Role, UUID> {

  /**
   * Busca un rol por su código estable.
   *
   * @param code código del rol
   * @return rol encontrado, si existe
   */
  Optional<Role> findByCode(String code);
}
