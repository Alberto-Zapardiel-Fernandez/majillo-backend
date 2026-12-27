package com.majillo.backend.repository;

import com.majillo.backend.entity.OrderItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de líneas de pedido. */
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
  List<OrderItem> findAllByOrderId(UUID id);
}
