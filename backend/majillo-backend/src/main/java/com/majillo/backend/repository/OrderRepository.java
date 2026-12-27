package com.majillo.backend.repository;

import com.majillo.backend.entity.Order;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de pedidos. */
public interface OrderRepository extends JpaRepository<Order, UUID> {}
