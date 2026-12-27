package com.majillo.backend.controller;

import com.majillo.backend.api.generated.InventoryApi;
import com.majillo.backend.service.CatalogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST para almacenes, existencias y movimientos de inventario. */
@RestController
@RequestMapping("/api/v1")
public class InventoryController implements InventoryApi {
  private final CatalogService service;

  public InventoryController(CatalogService service) {
    this.service = service;
  }

  public record WarehouseRequest(@NotBlank String name, @NotBlank String code, String address) {}

  public record StockRequest(
      @NotNull UUID warehouseId,
      @NotNull UUID variantId,
      @NotNull Integer delta,
      @NotBlank String reason,
      String reference) {}

  @PostMapping("/warehouses")
  @Override
  public ResponseEntity<Object> createWarehouse(
      @Valid @RequestBody com.majillo.backend.api.dto.WarehouseRequest r) {
    return ResponseEntity.status(201)
        .body(service.warehouse(r.getName(), r.getCode(), r.getAddress()));
  }

  @GetMapping("/warehouses")
  @Override
  public ResponseEntity<Object> listWarehouses() {
    return ResponseEntity.ok(service.warehouses());
  }

  @PutMapping("/warehouses/{warehouseId}")
  @Override
  public ResponseEntity<Object> updateWarehouse(
      @PathVariable UUID warehouseId,
      @Valid @RequestBody com.majillo.backend.api.dto.WarehouseRequest request) {
    return ResponseEntity.ok(
        service.updateWarehouse(
            warehouseId, request.getName(), request.getCode(), request.getAddress()));
  }

  @PostMapping("/stock/adjustments")
  @Override
  public ResponseEntity<Object> adjustStock(
      @Valid @RequestBody com.majillo.backend.api.dto.StockRequest request) {
    return ResponseEntity.ok(
        service.adjust(
            request.getWarehouseId(),
            request.getVariantId(),
            request.getDelta(),
            request.getReason(),
            request.getReference()));
  }

  @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock-movements")
  @Override
  public ResponseEntity<Object> listStockMovements(
      @PathVariable UUID warehouseId, @PathVariable UUID variantId) {
    return ResponseEntity.ok(service.movements(warehouseId, variantId));
  }

  @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock")
  @Override
  public ResponseEntity<Object> getStock(
      @PathVariable UUID warehouseId, @PathVariable UUID variantId) {
    return ResponseEntity.ok(service.currentStock(warehouseId, variantId));
  }
}
