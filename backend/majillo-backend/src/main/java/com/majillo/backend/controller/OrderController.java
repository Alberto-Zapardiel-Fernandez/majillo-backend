package com.majillo.backend.controller;

import com.majillo.backend.api.generated.OrdersApi;
import com.majillo.backend.service.CommerceService;
import com.majillo.backend.service.AuditService;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST para la gestión de pedidos y sus reservas de stock. */
@RestController
@RequestMapping("/api/v1")
public class OrderController implements OrdersApi {
  private final CommerceService service;
  private final AuditService audit;

  public OrderController(CommerceService service, AuditService audit) {
    this.service = service;
    this.audit = audit;
  }

  @PostMapping("/stock/reservations")
  @Override
  public ResponseEntity<Object> reserveStock(
      @Valid @RequestBody com.majillo.backend.api.dto.ReservationRequest r) {
    return ResponseEntity.status(201)
        .body(
            service.reserve(
                r.getWarehouseId(), r.getVariantId(), r.getQuantity(), r.getReference()));
  }

  @PostMapping("/orders")
  @Override
  public ResponseEntity<Object> createOrder(
      @Valid @RequestBody com.majillo.backend.api.dto.OrderRequest r) {
    return ResponseEntity.status(201)
        .body(service.createOrder(r.getClientId(), r.getWarehouseId()));
  }

  @GetMapping("/orders")
  @Override
  public ResponseEntity<Object> listOrders() {
    return ResponseEntity.ok(service.orders());
  }

  @GetMapping("/orders/{id}")
  @Override
  public ResponseEntity<Object> getOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(service.order(id));
  }

  @org.springframework.web.bind.annotation.DeleteMapping("/orders/{id}")
  public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {
    service.deleteOrder(id);
    audit.record("DELETE", "ORDER", id, "DRAFT order deleted");
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/orders/{id}/items")
  @Override
  public ResponseEntity<Object> addOrderItem(
      @PathVariable UUID id, @Valid @RequestBody com.majillo.backend.api.dto.OrderLine r) {
    return ResponseEntity.status(201)
        .body(
            service.addOrderItem(
                id, r.getVariantId(), r.getQuantity(), r.getUnitPrice(), r.getDiscount()));
  }

  @GetMapping("/orders/{id}/items")
  @Override
  public ResponseEntity<List<Object>> listOrderItems(
      @PathVariable UUID id) {
    return ResponseEntity.ok(new ArrayList<>(service.orderItems(id)));
  }

  @org.springframework.web.bind.annotation.DeleteMapping("/orders/{id}/items/{itemId}")
  public ResponseEntity<Void> deleteOrderItem(
      @PathVariable UUID id, @PathVariable UUID itemId) {
    service.deleteOrderItem(id, itemId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/orders/{id}/confirm")
  @Override
  public ResponseEntity<Object> confirmOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(service.confirmOrder(id));
  }

  @PostMapping("/orders/{id}/cancel")
  @Override
  public ResponseEntity<Object> cancelOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(service.cancelOrder(id));
  }

  @PostMapping("/orders/{id}/dispatch")
  @Override
  public ResponseEntity<Object> dispatchOrder(@PathVariable UUID id) {
    return ResponseEntity.ok(service.dispatchOrder(id));
  }
}
