package com.majillo.backend.controller;

import com.majillo.backend.service.CostAccountingService;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de valoración del coste de mercancía vendida. */
@RestController
@RequestMapping("/api/v1")
public class CostAccountingController {
  private final CostAccountingService costs;

  public CostAccountingController(CostAccountingService costs) {
    this.costs = costs;
  }

  @GetMapping("/cost-summary")
  public Map<String, Object> summary(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
    if (from.isAfter(to)) {
      throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
    }
    return costs.summary(from, to);
  }
}
