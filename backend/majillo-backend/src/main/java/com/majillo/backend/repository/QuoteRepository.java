package com.majillo.backend.repository;

import com.majillo.backend.entity.Quote;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de presupuestos. */
public interface QuoteRepository extends JpaRepository<Quote, UUID> {}
