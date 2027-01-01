package com.majillo.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Fotografía inmutable de un periodo fiscal cerrado. */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "fiscal_closures")
public class FiscalClosure {
  @Id @GeneratedValue private UUID id;

  @Column(name = "period_from", nullable = false)
  private LocalDate periodFrom;

  @Column(name = "period_to", nullable = false)
  private LocalDate periodTo;

  @Column(name = "sales_base", nullable = false, precision = 12, scale = 2)
  private BigDecimal salesBase;

  @Column(name = "sales_tax", nullable = false, precision = 12, scale = 2)
  private BigDecimal salesTax;

  @Column(name = "purchases_base", nullable = false, precision = 12, scale = 2)
  private BigDecimal purchasesBase;

  @Column(name = "purchases_tax", nullable = false, precision = 12, scale = 2)
  private BigDecimal purchasesTax;

  @Column(name = "deductible_expenses_tax", nullable = false, precision = 12, scale = 2)
  private BigDecimal deductibleExpensesTax;

  @Column(name = "cost_of_goods_sold", nullable = false, precision = 12, scale = 2)
  private BigDecimal costOfGoodsSold;

  @Column(name = "operating_expenses_base", nullable = false, precision = 12, scale = 2)
  private BigDecimal operatingExpensesBase;

  @Column(name = "vat_payable_estimate", nullable = false, precision = 12, scale = 2)
  private BigDecimal vatPayableEstimate;

  @Column(name = "result_after_expenses", nullable = false, precision = 12, scale = 2)
  private BigDecimal resultAfterExpenses;

  @Column(name = "closed_at", nullable = false)
  private Instant closedAt;

  @Column(name = "closed_by", nullable = false, length = 320)
  private String closedBy;

  public FiscalClosure(
      LocalDate from, LocalDate to, BigDecimal salesBase, BigDecimal salesTax,
      BigDecimal purchasesBase, BigDecimal purchasesTax, BigDecimal deductibleExpensesTax,
      BigDecimal cogs, BigDecimal expensesBase, BigDecimal vat, BigDecimal result,
      String actor) {
    periodFrom = from;
    periodTo = to;
    this.salesBase = salesBase;
    this.salesTax = salesTax;
    this.purchasesBase = purchasesBase;
    this.purchasesTax = purchasesTax;
    this.deductibleExpensesTax = deductibleExpensesTax;
    costOfGoodsSold = cogs;
    operatingExpensesBase = expensesBase;
    vatPayableEstimate = vat;
    resultAfterExpenses = result;
    closedAt = Instant.now();
    closedBy = actor;
  }
}
