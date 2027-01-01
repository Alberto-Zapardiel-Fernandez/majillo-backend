package com.majillo.backend.controller;

import com.majillo.backend.entity.OperatingExpense;
import com.majillo.backend.repository.OperatingExpenseRepository;
import com.majillo.backend.service.AuditService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Gestión administrativa de gastos operativos. */
@RestController
@RequestMapping("/api/v1/operating-expenses")
public class OperatingExpenseController {
  private final OperatingExpenseRepository repository;
  private final AuditService audit;

  public OperatingExpenseController(
      OperatingExpenseRepository repository, AuditService audit) {
    this.repository = repository;
    this.audit = audit;
  }

  @GetMapping
  public List<OperatingExpense> list() {
    return repository.findAll();
  }

  @PostMapping
  public ResponseEntity<OperatingExpense> create(
      @Valid @RequestBody ExpenseRequest request) {
    OperatingExpense saved =
        repository.save(
            new OperatingExpense(
                request.expenseDate(),
                request.category(),
                request.description(),
                request.supplierName(),
                request.netAmount(),
                request.taxRate(),
                request.deductible()));
    audit.record("CREATE", "OPERATING_EXPENSE", saved.getId(), saved.getDescription());
    return ResponseEntity.status(201).body(saved);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable java.util.UUID id) {
    if (!repository.existsById(id)) return ResponseEntity.notFound().build();
    OperatingExpense expense = repository.findById(id).orElseThrow();
    repository.delete(expense);
    audit.record("DELETE", "OPERATING_EXPENSE", id, expense.getDescription());
    return ResponseEntity.noContent().build();
  }

  public record ExpenseRequest(
      @NotNull LocalDate expenseDate,
      @NotBlank String category,
      @NotBlank String description,
      String supplierName,
      @NotNull @DecimalMin("0.00") BigDecimal netAmount,
      @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal taxRate,
      boolean deductible) {}
}
