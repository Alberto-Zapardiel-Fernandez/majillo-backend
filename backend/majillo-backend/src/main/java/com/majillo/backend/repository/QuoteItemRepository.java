package com.majillo.backend.repository;

import com.majillo.backend.entity.QuoteItem;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Repositorio de líneas de presupuesto. */
public interface QuoteItemRepository extends JpaRepository<QuoteItem, UUID> {
  List<QuoteItem> findAllByQuoteId(UUID id);
}
