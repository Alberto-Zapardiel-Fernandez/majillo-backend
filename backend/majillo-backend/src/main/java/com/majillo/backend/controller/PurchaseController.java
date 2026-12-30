package com.majillo.backend.controller;

import com.majillo.backend.api.generated.PurchasesApi;
import com.majillo.backend.api.dto.ReceivePurchaseRequest;
import com.majillo.backend.service.CommerceService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST para compras y recepción de mercancía. */
@RestController
@RequestMapping("/api/v1")
public class PurchaseController implements PurchasesApi {
  private final CommerceService service;

  public PurchaseController(CommerceService service) {
    this.service = service;
  }

  @PostMapping("/purchases")
  @Override
  public ResponseEntity<Object> createPurchase(
      @Valid @RequestBody com.majillo.backend.api.dto.PurchaseRequest r) {
    return ResponseEntity.status(201)
        .body(service.createPurchase(r.getSupplierId(), r.getWarehouseId()));
  }

  @GetMapping("/purchases")
  @Override
  public ResponseEntity<Object> listPurchases() {
    return ResponseEntity.ok(service.purchases());
  }

  @GetMapping("/purchases/{id}")
  @Override
  public ResponseEntity<Object> getPurchase(@PathVariable UUID id) {
    return ResponseEntity.ok(service.purchase(id));
  }

  @PostMapping("/purchases/{id}/items")
  @Override
  public ResponseEntity<Object> addPurchaseItem(
      @PathVariable UUID id, @Valid @RequestBody com.majillo.backend.api.dto.PurchaseLine r) {
    return ResponseEntity.status(201)
        .body(service.addPurchaseItem(id, r.getOfferId(), r.getVariantId(), r.getDescription(),
            r.getSupplierSku(), r.getUnitCost(), r.getQuantity(),
            Boolean.TRUE.equals(r.getInternalUse()), Boolean.TRUE.equals(r.getCreateProduct())));
  }

  @GetMapping("/purchases/{id}/items")
  @Override
  public ResponseEntity<Object> listPurchaseItems(@PathVariable UUID id) {
    return ResponseEntity.ok(service.purchaseItems(id));
  }

  @DeleteMapping("/purchases/{id}/items/{itemId}")
  public ResponseEntity<Void> deletePurchaseItem(
      @PathVariable UUID id, @PathVariable UUID itemId) {
    service.deletePurchaseItem(id, itemId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/purchases/{id}/order")
  @Override
  public ResponseEntity<Object> orderPurchase(@PathVariable UUID id) {
    return ResponseEntity.ok(service.orderPurchase(id));
  }

  @PostMapping("/purchases/{id}/receive")
  @Override
  public ResponseEntity<Object> receivePurchase(
      @PathVariable UUID id,
      @Valid @RequestBody(required = false) ReceivePurchaseRequest request) {
    return ResponseEntity.ok(
        service.receivePurchase(id, request == null ? null : request.getQuantities()));
  }

  @PostMapping("/purchases/{id}/archive")
  public ResponseEntity<Object> archivePurchase(@PathVariable UUID id) {
    return ResponseEntity.ok(service.archivePurchase(id));
  }

  @PostMapping("/purchases/{id}/unarchive")
  public ResponseEntity<Object> unarchivePurchase(@PathVariable UUID id) {
    return ResponseEntity.ok(service.unarchivePurchase(id));
  }
}
