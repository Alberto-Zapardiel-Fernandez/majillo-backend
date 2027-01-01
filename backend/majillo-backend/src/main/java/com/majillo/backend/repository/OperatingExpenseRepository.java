package com.majillo.backend.repository;

import com.majillo.backend.entity.OperatingExpense;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a gastos operativos. */
public interface OperatingExpenseRepository extends JpaRepository<OperatingExpense, UUID> {
  List<OperatingExpense> findAllByExpenseDateBetweenOrderByExpenseDateDesc(
      LocalDate from, LocalDate to);
}
