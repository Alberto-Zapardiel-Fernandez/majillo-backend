package com.majillo.backend.repository;

import com.majillo.backend.entity.Purchase;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de compras. */
public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {}
