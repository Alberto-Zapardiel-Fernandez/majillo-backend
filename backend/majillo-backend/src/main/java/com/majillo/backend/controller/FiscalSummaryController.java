package com.majillo.backend.controller;

import com.majillo.backend.entity.Invoice;
import com.majillo.backend.entity.InvoiceStatus;
import com.majillo.backend.entity.SupplierInvoice;
import com.majillo.backend.entity.SupplierInvoiceStatus;
import com.majillo.backend.entity.OperatingExpense;
import com.majillo.backend.repository.OperatingExpenseRepository;
import com.majillo.backend.service.CommerceService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Resumen fiscal y de gestión para facilitar los cierres periódicos. */
@RestController
@RequestMapping("/api/v1")
public class FiscalSummaryController {
  private final CommerceService commerceService;
  private final OperatingExpenseRepository expenseRepository;

  public FiscalSummaryController(
      CommerceService commerceService, OperatingExpenseRepository expenseRepository) {
    this.commerceService = commerceService;
    this.expenseRepository = expenseRepository;
  }

  /**
   * Calcula el resumen del periodo solicitado a partir de documentos emitidos y recibidos.
   *
   * <p>El resultado bruto no es un beneficio contable: no incluye gastos generales, nóminas,
   * amortizaciones ni valoración exacta del coste de mercancía vendida.
   */
  @GetMapping("/fiscal-summary")
  public Map<String, Object> summary(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
          LocalDate to) {
    LocalDate periodEnd = to == null ? LocalDate.now() : to;
    LocalDate periodStart =
        from == null
            ? LocalDate.of(
                periodEnd.getYear(), ((periodEnd.getMonthValue() - 1) / 3) * 3 + 1, 1)
            : from;
    if (periodStart.isAfter(periodEnd)) {
      throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
    }

    BigDecimal salesBase = BigDecimal.ZERO;
    BigDecimal salesTax = BigDecimal.ZERO;
    BigDecimal salesTotal = BigDecimal.ZERO;
    for (Invoice invoice : commerceService.invoices()) {
      if (invoice.getStatus() != InvoiceStatus.ISSUED
          || invoice.getIssuedAt() == null
          || !inPeriod(invoice.getIssuedAt(), periodStart, periodEnd)) {
        continue;
      }
      salesBase = salesBase.add(invoice.getSubtotal());
      salesTax = salesTax.add(invoice.getTaxTotal());
      salesTotal = salesTotal.add(invoice.getTotal());
    }

    BigDecimal purchasesBase = BigDecimal.ZERO;
    BigDecimal purchasesTax = BigDecimal.ZERO;
    BigDecimal purchasesTotal = BigDecimal.ZERO;
    for (SupplierInvoice invoice : commerceService.supplierInvoices()) {
      if (invoice.getStatus() != SupplierInvoiceStatus.RECORDED
          || invoice.getIssueDate() == null
          || invoice.getIssueDate().isBefore(periodStart)
          || invoice.getIssueDate().isAfter(periodEnd)) {
        continue;
      }
      purchasesBase = purchasesBase.add(invoice.getSubtotal());
      purchasesTax = purchasesTax.add(invoice.getTaxTotal());
      purchasesTotal = purchasesTotal.add(invoice.getTotal());
    }

    BigDecimal operatingExpensesBase = BigDecimal.ZERO;
    BigDecimal operatingExpensesTax = BigDecimal.ZERO;
    BigDecimal deductibleExpensesTax = BigDecimal.ZERO;
    BigDecimal operatingExpensesTotal = BigDecimal.ZERO;
    for (OperatingExpense expense :
        expenseRepository.findAllByExpenseDateBetweenOrderByExpenseDateDesc(
            periodStart, periodEnd)) {
      operatingExpensesBase = operatingExpensesBase.add(expense.getNetAmount());
      operatingExpensesTax = operatingExpensesTax.add(expense.getTaxAmount());
      operatingExpensesTotal = operatingExpensesTotal.add(expense.getTotal());
      if (expense.isDeductible()) deductibleExpensesTax = deductibleExpensesTax.add(expense.getTaxAmount());
    }

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("from", periodStart);
    result.put("to", periodEnd);
    result.put("salesBase", salesBase);
    result.put("salesTax", salesTax);
    result.put("salesTotal", salesTotal);
    result.put("purchasesBase", purchasesBase);
    result.put("purchasesTax", purchasesTax);
    result.put("purchasesTotal", purchasesTotal);
    result.put("operatingExpensesBase", operatingExpensesBase);
    result.put("operatingExpensesTax", operatingExpensesTax);
    result.put("deductibleExpensesTax", deductibleExpensesTax);
    result.put("operatingExpensesTotal", operatingExpensesTotal);
    result.put("vatPayableEstimate", salesTax.subtract(purchasesTax).subtract(deductibleExpensesTax));
    result.put("grossResultEstimate", salesBase.subtract(purchasesBase));
    result.put(
        "resultAfterOperatingExpensesEstimate",
        salesBase.subtract(purchasesBase).subtract(operatingExpensesBase));
    result.put(
        "warning",
        "Estimación de gestión. El resultado no sustituye una cuenta de resultados ni una liquidación oficial; faltan coste exacto de mercancía vendida, amortizaciones, nóminas y otros ajustes.");
    return result;
  }

  private boolean inPeriod(Instant value, LocalDate from, LocalDate to) {
    LocalDate date = value.atZone(ZoneOffset.UTC).toLocalDate();
    return !date.isBefore(from) && !date.isAfter(to);
  }
}
