package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Gasto operativo registrado para control financiero y fiscal. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "operating_expenses")
public class OperatingExpense {
  @Id @GeneratedValue UUID id;

  @Column(name = "expense_date", nullable = false)
  LocalDate expenseDate;

  @Column(nullable = false, length = 80)
  String category;

  @Column(nullable = false, length = 500)
  String description;

  @Column(name = "supplier_name", length = 200)
  String supplierName;

  @Column(name = "net_amount", nullable = false, precision = 12, scale = 2)
  BigDecimal netAmount;

  @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
  BigDecimal taxRate;

  @Column(name = "tax_amount", nullable = false, precision = 12, scale = 2)
  BigDecimal taxAmount;

  @Column(nullable = false, precision = 12, scale = 2)
  BigDecimal total;

  @Column(nullable = false)
  boolean deductible;

  @Column(name = "created_at", nullable = false)
  Instant createdAt = Instant.now();

  public OperatingExpense(
      LocalDate expenseDate,
      String category,
      String description,
      String supplierName,
      BigDecimal netAmount,
      BigDecimal taxRate,
      boolean deductible) {
    if (expenseDate == null
        || category == null
        || category.isBlank()
        || description == null
        || description.isBlank()
        || netAmount == null
        || netAmount.signum() < 0
        || taxRate == null
        || taxRate.signum() < 0
        || taxRate.compareTo(BigDecimal.valueOf(100)) > 0) {
      throw new IllegalArgumentException("Datos de gasto no válidos");
    }
    this.expenseDate = expenseDate;
    this.category = category.trim();
    this.description = description.trim();
    this.supplierName = supplierName == null || supplierName.isBlank() ? null : supplierName.trim();
    this.netAmount = scale(netAmount);
    this.taxRate = scale(taxRate);
    this.taxAmount = scale(this.netAmount.multiply(this.taxRate).movePointLeft(2));
    this.total = this.netAmount.add(this.taxAmount).setScale(2, RoundingMode.HALF_UP);
    this.deductible = deductible;
  }

  private BigDecimal scale(BigDecimal value) {
    return value.setScale(2, RoundingMode.HALF_UP);
  }
}
