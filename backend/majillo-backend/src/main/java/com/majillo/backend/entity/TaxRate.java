package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Tipo impositivo configurable de la aplicación. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "tax_rates")
public class TaxRate {
  @Id @GeneratedValue UUID id;

  @Column(nullable = false, unique = true)
  String code;

  @Column(nullable = false)
  String name;

  @Column(nullable = false, precision = 5, scale = 2)
  BigDecimal rate;

  @Column(nullable = false)
  boolean active = true;

  public TaxRate(String c, String n, BigDecimal r) {
    code = c;
    name = n;
    rate = r;
  }
}
