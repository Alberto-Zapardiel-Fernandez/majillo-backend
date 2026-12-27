package com.majillo.backend.commerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "invoice_series")
public class InvoiceSeries {
  @Id @GeneratedValue UUID id;

  @Column(nullable = false, unique = true)
  String code;

  @Column(name = "next_number", nullable = false)
  long nextNumber = 1;

  @Column(nullable = false)
  boolean active = true;

  InvoiceSeries(String c) {
    code = c;
  }

  long allocate() {
    return nextNumber++;
  }
}
