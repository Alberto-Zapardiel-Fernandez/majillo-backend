package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Factura emitida a partir de un pedido. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice {
  @Id @GeneratedValue UUID id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "series_id")
  InvoiceSeries series;

  @Column(nullable = false)
  long number;

  @ManyToOne
  @JoinColumn(name = "order_id")
  Order order;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  InvoiceStatus status = InvoiceStatus.DRAFT;

  Instant issuedAt;

  public Invoice(InvoiceSeries s, Order o) {
    series = s;
    order = o;
    number = s.allocate();
  }

  public void issue() {
    if (status != InvoiceStatus.DRAFT) throw new IllegalStateException("Factura no editable");
    status = InvoiceStatus.ISSUED;
    issuedAt = Instant.now();
  }
}
