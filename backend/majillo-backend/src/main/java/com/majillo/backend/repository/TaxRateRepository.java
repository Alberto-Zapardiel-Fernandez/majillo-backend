package com.majillo.backend.repository;

import com.majillo.backend.entity.TaxRate;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de tipos impositivos. */
public interface TaxRateRepository extends JpaRepository<TaxRate, UUID> {}
