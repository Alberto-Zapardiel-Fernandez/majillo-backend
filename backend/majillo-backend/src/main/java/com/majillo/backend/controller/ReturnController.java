package com.majillo.backend.controller;

import com.majillo.backend.api.dto.CustomerReturnRequest;
import com.majillo.backend.api.generated.ReturnsApi;
import com.majillo.backend.service.CommerceService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API REST para registrar devoluciones y recibir mercancía devuelta. */
@RestController
@RequestMapping("/api/v1")
public class ReturnController implements ReturnsApi {
  private final CommerceService service;

  public ReturnController(CommerceService service) {
    this.service = service;
  }

  @GetMapping("/returns")
  public ResponseEntity<Object> listCustomerReturns() {
    return ResponseEntity.ok(service.listCustomerReturns());
  }

  @PostMapping("/returns")
  @Override
  public ResponseEntity<Object> createCustomerReturn(
      @Valid @RequestBody CustomerReturnRequest request) {
    return ResponseEntity.status(201)
        .body(
            service.createCustomerReturn(
                request.getOrderId(),
                request.getInvoiceId(),
                request.getWarehouseId(),
                request.getReason(),
                request.getReference(),
                request.getItems()));
  }

  @PostMapping("/returns/{id}/receive")
  @Override
  public ResponseEntity<Object> receiveCustomerReturn(@PathVariable UUID id) {
    return ResponseEntity.ok(service.receiveCustomerReturn(id));
  }
}
