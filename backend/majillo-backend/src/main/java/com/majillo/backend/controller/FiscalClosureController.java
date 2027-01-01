package com.majillo.backend.controller;

import com.majillo.backend.entity.FiscalClosure;
import com.majillo.backend.repository.FiscalClosureRepository;
import com.majillo.backend.service.AuditService;
import com.majillo.backend.service.CostAccountingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Crea y consulta fotografías inmutables de periodos fiscales. */
@RestController
@RequestMapping("/api/v1/fiscal-closures")
public class FiscalClosureController {
  private final FiscalClosureRepository closures;
  private final FiscalSummaryController fiscalSummary;
  private final CostAccountingService costs;
  private final AuditService audit;

  public FiscalClosureController(
      FiscalClosureRepository closures,
      FiscalSummaryController fiscalSummary,
      CostAccountingService costs,
      AuditService audit) {
    this.closures = closures;
    this.fiscalSummary = fiscalSummary;
    this.costs = costs;
    this.audit = audit;
  }

  @GetMapping
  public List<FiscalClosure> list() {
    return closures.findAllByOrderByPeriodFromDesc();
  }

  @PostMapping
  public FiscalClosure close(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
    if (from.isAfter(to)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El periodo no es válido");
    }
    if (closures.existsByPeriodFromAndPeriodTo(from, to)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El periodo ya está cerrado");
    }
    Map<String, Object> summary = fiscalSummary.summary(from, to);
    BigDecimal cogs =
        (BigDecimal) costs.summary(from, to).get("costOfGoodsSold");
    BigDecimal salesBase = amount(summary, "salesBase");
    BigDecimal salesTax = amount(summary, "salesTax");
    BigDecimal purchasesBase = amount(summary, "purchasesBase");
    BigDecimal purchasesTax = amount(summary, "purchasesTax");
    BigDecimal deductibleTax = amount(summary, "deductibleExpensesTax");
    BigDecimal expensesBase = amount(summary, "operatingExpensesBase");
    BigDecimal vat = salesTax.subtract(purchasesTax).subtract(deductibleTax);
    BigDecimal result = salesBase.subtract(cogs).subtract(expensesBase);
    String actor = currentActor();
    FiscalClosure closure =
        closures.save(
            new FiscalClosure(
                from, to, salesBase, salesTax, purchasesBase, purchasesTax, deductibleTax,
                cogs, expensesBase, vat, result, actor));
    audit.record("CLOSE", "FISCAL_PERIOD", closure.getId(), from + " -> " + to);
    return closure;
  }

  private BigDecimal amount(Map<String, Object> values, String key) {
    return (BigDecimal) values.getOrDefault(key, BigDecimal.ZERO);
  }

  private String currentActor() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    return authentication == null ? "system" : authentication.getName();
  }
}
