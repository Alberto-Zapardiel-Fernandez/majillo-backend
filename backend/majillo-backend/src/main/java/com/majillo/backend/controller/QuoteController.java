package com.majillo.backend.controller;

import com.majillo.backend.api.generated.QuotesApi;
import com.majillo.backend.entity.QuoteStatus;
import com.majillo.backend.service.CommerceService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API REST para presupuestos y su conversión en pedidos. */
@RestController
@RequestMapping("/api/v1")
public class QuoteController implements QuotesApi {
  private final CommerceService service;

  public QuoteController(CommerceService service) {
    this.service = service;
  }

  @PostMapping("/quotes")
  @Override
  public ResponseEntity<Object> createQuote(
      @Valid @RequestBody com.majillo.backend.api.dto.QuoteRequest r) {
    return ResponseEntity.status(201).body(service.createQuote(r.getClientId()));
  }

  @GetMapping("/quotes")
  @Override
  public ResponseEntity<Object> listQuotes() {
    return ResponseEntity.ok(service.quotes());
  }

  @GetMapping("/quotes/{id}")
  @Override
  public ResponseEntity<Object> getQuote(@PathVariable UUID id) {
    return ResponseEntity.ok(service.quote(id));
  }

  @PostMapping("/quotes/{id}/items")
  @Override
  public ResponseEntity<Object> addQuoteItem(
      @PathVariable UUID id, @Valid @RequestBody com.majillo.backend.api.dto.QuoteLine r) {
    return ResponseEntity.status(201)
        .body(
            service.addQuoteItem(
                id, r.getVariantId(), r.getQuantity(), r.getUnitPrice(), r.getDiscount()));
  }

  @PostMapping("/quotes/{id}/status")
  @Override
  public ResponseEntity<Object> changeQuoteStatus(
      @PathVariable UUID id, @Valid @RequestBody com.majillo.backend.api.dto.QuoteStatusRequest r) {
    return ResponseEntity.ok(
        service.changeQuoteStatus(id, QuoteStatus.valueOf(r.getStatus().getValue())));
  }

  @PostMapping("/quotes/{id}/convert-to-order")
  @Override
  public ResponseEntity<Object> convertQuoteToOrder(
      @PathVariable UUID id, @RequestParam UUID warehouseId) {
    return ResponseEntity.ok(service.convertQuote(id, warehouseId));
  }
}
