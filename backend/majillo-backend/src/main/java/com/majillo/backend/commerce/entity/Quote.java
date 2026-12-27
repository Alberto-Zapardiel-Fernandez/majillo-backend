package com.majillo.backend.commerce.entity;

import com.majillo.backend.partner.entity.Client;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "quotes")
public class Quote {
  @Id @GeneratedValue UUID id;

  @ManyToOne
  @JoinColumn(name = "client_id")
  Client client;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  QuoteStatus status = QuoteStatus.DRAFT;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal discount = BigDecimal.ZERO;

  @ManyToOne
  @JoinColumn(name = "tax_rate_id")
  TaxRate taxRate;

  @Column(nullable = false)
  Instant createdAt = Instant.now();

  LocalDate validUntil;

  Quote(Client c) {
    client = c;
  }

  public void transition(QuoteStatus next) {
    if (next == null) throw new IllegalArgumentException("Estado obligatorio");
    boolean valid =
        (status == QuoteStatus.DRAFT && (next == QuoteStatus.SENT || next == QuoteStatus.REJECTED))
            || (status == QuoteStatus.SENT
                && (next == QuoteStatus.ACCEPTED
                    || next == QuoteStatus.REJECTED
                    || next == QuoteStatus.EXPIRED));
    if (!valid) throw new IllegalStateException("Transición de presupuesto no válida");
    status = next;
  }
}
