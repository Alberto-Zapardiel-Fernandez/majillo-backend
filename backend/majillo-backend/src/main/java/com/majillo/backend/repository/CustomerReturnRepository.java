package com.majillo.backend.repository;

import com.majillo.backend.entity.CustomerReturn;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de devoluciones de clientes. */
public interface CustomerReturnRepository extends JpaRepository<CustomerReturn, UUID> {
  List<CustomerReturn> findAllByOrderId(UUID orderId);

  List<CustomerReturn> findAllByOrderByCreatedAtDesc();
}
