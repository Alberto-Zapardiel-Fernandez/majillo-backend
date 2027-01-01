package com.majillo.backend.service;

import com.majillo.backend.entity.InventoryMovement;
import com.majillo.backend.repository.InventoryMovementRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Calcula el coste de mercancía vendida a partir de movimientos con coste trazable. */
@Service
public class CostAccountingService {
  private final InventoryMovementRepository movements;

  public CostAccountingService(InventoryMovementRepository movements) {
    this.movements = movements;
  }

  public Map<String, Object> summary(LocalDate from, LocalDate to) {
    Instant start = from.atStartOfDay().toInstant(ZoneOffset.UTC);
    Instant end = to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
    BigDecimal cogs = BigDecimal.ZERO;
    int units = 0;
    int movementsWithoutCost = 0;
    List<InventoryMovement> dispatches =
        movements.findAllByReasonAndCreatedAtBetween("DISPATCH", start, end);
    for (InventoryMovement movement : dispatches) {
      int quantity = Math.abs(movement.getQuantityDelta());
      units += quantity;
      if (movement.getUnitCost() == null) {
        movementsWithoutCost++;
      } else {
        cogs =
            cogs.add(
                movement
                    .getUnitCost()
                    .multiply(BigDecimal.valueOf(quantity))
                    .setScale(2, RoundingMode.HALF_UP));
      }
    }
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("from", from);
    result.put("to", to);
    result.put("unitsDispatched", units);
    result.put("costOfGoodsSold", cogs);
    result.put("movementsWithoutCost", movementsWithoutCost);
    result.put(
        "warning",
        movementsWithoutCost == 0
            ? "Coste calculado desde movimientos de despacho con coste trazable."
            : "Hay movimientos históricos sin coste unitario; el coste mostrado es parcial.");
    return result;
  }
}
