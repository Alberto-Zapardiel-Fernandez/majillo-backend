package com.majillo.backend.partner.repository;

import com.majillo.backend.partner.entity.Supplier;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso persistente a proveedores. */
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

  /**
   * Busca proveedores activos ordenados por nombre.
   *
   * @return proveedores activos
   */
  List<Supplier> findAllByActiveTrueOrderByNameAsc();

  /**
   * Busca todos los proveedores ordenados por nombre.
   *
   * @return todos los proveedores
   */
  List<Supplier> findAllByOrderByNameAsc();
}
