package com.majillo.backend.commerce.web;

import com.majillo.backend.commerce.entity.CommerceService;
import com.majillo.backend.commerce.entity.QuoteStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API REST de compras, reservas, pedidos, IVA y facturación preparada. */
@RestController
@RequestMapping("/api/v1")
public class CommerceController {
  private final CommerceService service;

  public CommerceController(CommerceService s) {
    service = s;
  }

  public record PurchaseRequest(@NotNull UUID supplierId, @NotNull UUID warehouseId) {}

  public record PurchaseLine(@NotNull UUID offerId, @Positive int quantity) {}

  public record ReservationRequest(
      @NotNull UUID warehouseId,
      @NotNull UUID variantId,
      @Positive int quantity,
      String reference) {}

  public record OrderRequest(UUID clientId, @NotNull UUID warehouseId) {}

  public record OrderLine(
      @NotNull UUID variantId,
      @Positive int quantity,
      @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
      @DecimalMin("0.00") BigDecimal discount) {}

  public record TaxRequest(
      @NotBlank String code,
      @NotBlank String name,
      @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal rate) {}

  public record SeriesRequest(@NotBlank String code) {}

  public record QuoteRequest(UUID clientId) {}

  public record QuoteLine(
      @NotNull UUID variantId,
      @Positive int quantity,
      @NotNull @DecimalMin("0.00") BigDecimal unitPrice,
      @DecimalMin("0.00") BigDecimal discount) {}

  public record QuoteStatusRequest(@NotNull QuoteStatus status) {}

  @PostMapping("/purchases")
  ResponseEntity<?> purchase(@Valid @RequestBody PurchaseRequest r) {
    return ResponseEntity.status(201).body(service.createPurchase(r.supplierId, r.warehouseId));
  }

  @GetMapping("/purchases")
  Object purchases() {
    return service.purchases();
  }

  @GetMapping("/purchases/{id}")
  Object purchase(@PathVariable UUID id) {
    return service.purchase(id);
  }

  @PostMapping("/purchases/{id}/items")
  ResponseEntity<?> purchaseItem(@PathVariable UUID id, @Valid @RequestBody PurchaseLine r) {
    return ResponseEntity.status(201).body(service.addPurchaseItem(id, r.offerId, r.quantity));
  }

  @PostMapping("/purchases/{id}/order")
  ResponseEntity<?> orderPurchase(@PathVariable UUID id) {
    return ResponseEntity.ok(service.orderPurchase(id));
  }

  @PostMapping("/purchases/{id}/receive")
  ResponseEntity<?> receive(@PathVariable UUID id) {
    return ResponseEntity.ok(service.receivePurchase(id));
  }

  @PostMapping("/stock/reservations")
  ResponseEntity<?> reserve(@Valid @RequestBody ReservationRequest r) {
    return ResponseEntity.status(201)
        .body(service.reserve(r.warehouseId, r.variantId, r.quantity, r.reference));
  }

  @PostMapping("/orders")
  ResponseEntity<?> order(@Valid @RequestBody OrderRequest r) {
    return ResponseEntity.status(201).body(service.createOrder(r.clientId, r.warehouseId));
  }

  @GetMapping("/orders")
  Object orders() {
    return service.orders();
  }

  @GetMapping("/orders/{id}")
  Object order(@PathVariable UUID id) {
    return service.order(id);
  }

  @PostMapping("/orders/{id}/items")
  ResponseEntity<?> orderItem(@PathVariable UUID id, @Valid @RequestBody OrderLine r) {
    return ResponseEntity.status(201)
        .body(service.addOrderItem(id, r.variantId, r.quantity, r.unitPrice, r.discount));
  }

  @PostMapping("/orders/{id}/confirm")
  ResponseEntity<?> confirm(@PathVariable UUID id) {
    return ResponseEntity.ok(service.confirmOrder(id));
  }

  @PostMapping("/orders/{id}/cancel")
  ResponseEntity<?> cancel(@PathVariable UUID id) {
    return ResponseEntity.ok(service.cancelOrder(id));
  }

  @PostMapping("/orders/{id}/dispatch")
  ResponseEntity<?> dispatch(@PathVariable UUID id) {
    return ResponseEntity.ok(service.dispatchOrder(id));
  }

  @PostMapping("/quotes")
  ResponseEntity<?> quote(@Valid @RequestBody QuoteRequest r) {
    return ResponseEntity.status(201).body(service.createQuote(r.clientId));
  }

  @GetMapping("/quotes")
  Object quotes() {
    return service.quotes();
  }

  @GetMapping("/quotes/{id}")
  Object quote(@PathVariable UUID id) {
    return service.quote(id);
  }

  @PostMapping("/quotes/{id}/items")
  ResponseEntity<?> quoteItem(@PathVariable UUID id, @Valid @RequestBody QuoteLine r) {
    return ResponseEntity.status(201)
        .body(service.addQuoteItem(id, r.variantId, r.quantity, r.unitPrice, r.discount));
  }

  @PostMapping("/quotes/{id}/status")
  Object quoteStatus(@PathVariable UUID id, @Valid @RequestBody QuoteStatusRequest r) {
    return service.changeQuoteStatus(id, r.status);
  }

  @PostMapping("/quotes/{id}/convert-to-order")
  Object convertQuote(@PathVariable UUID id, @RequestParam UUID warehouseId) {
    return service.convertQuote(id, warehouseId);
  }

  @PostMapping("/tax-rates")
  ResponseEntity<?> tax(@Valid @RequestBody TaxRequest r) {
    return ResponseEntity.status(201).body(service.taxRate(r.code, r.name, r.rate));
  }

  @GetMapping("/tax-rates")
  Object taxes() {
    return service.taxRates();
  }

  @PostMapping("/invoice-series")
  ResponseEntity<?> series(@Valid @RequestBody SeriesRequest r) {
    return ResponseEntity.status(201).body(service.createSeries(r.code));
  }

  @PostMapping("/invoices")
  ResponseEntity<?> invoice(@RequestParam UUID seriesId, @RequestParam UUID orderId) {
    return ResponseEntity.status(201).body(service.issueInvoice(seriesId, orderId));
  }

  @GetMapping("/invoices")
  Object invoices() {
    return service.invoices();
  }
}
