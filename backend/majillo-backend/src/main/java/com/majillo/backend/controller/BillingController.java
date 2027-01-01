package com.majillo.backend.controller;

import com.majillo.backend.api.generated.BillingApi;
import com.majillo.backend.api.dto.RectificationRequest;
import com.majillo.backend.service.CommerceService;
import com.majillo.backend.service.InvoicePdfService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API REST para tipos impositivos, series de facturación y facturas. */
@RestController
@RequestMapping("/api/v1")
public class BillingController implements BillingApi {
  private final CommerceService service;
  private final InvoicePdfService pdfService;

  public BillingController(CommerceService service, InvoicePdfService pdfService) {
    this.service = service;
    this.pdfService = pdfService;
  }

  @PostMapping("/tax-rates")
  @Override
  public ResponseEntity<Object> createTaxRate(
      @Valid @RequestBody com.majillo.backend.api.dto.TaxRequest r) {
    return ResponseEntity.status(201).body(service.taxRate(r.getCode(), r.getName(), r.getRate()));
  }

  @GetMapping("/tax-rates")
  @Override
  public ResponseEntity<Object> listTaxRates() {
    return ResponseEntity.ok(service.taxRates());
  }

  @PostMapping("/invoice-series")
  @Override
  public ResponseEntity<Object> createInvoiceSeries(
      @Valid @RequestBody com.majillo.backend.api.dto.SeriesRequest r) {
    return ResponseEntity.status(201).body(service.createSeries(r.getCode()));
  }

  @GetMapping("/invoice-series")
  @Override
  public ResponseEntity<List<Object>> listInvoiceSeries() {
    return ResponseEntity.ok(new ArrayList<>(service.invoiceSeries()));
  }

  @PostMapping("/invoices")
  @Override
  public ResponseEntity<Object> issueInvoice(
      @RequestParam UUID seriesId, @RequestParam UUID orderId) {
    return ResponseEntity.status(201).body(service.issueInvoice(seriesId, orderId));
  }

  @GetMapping("/invoices")
  @Override
  public ResponseEntity<Object> listInvoices() {
    return ResponseEntity.ok(service.invoices());
  }

  @GetMapping(value = "/invoices/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
  @Override
  public ResponseEntity<Resource> downloadInvoicePdf(@PathVariable UUID id) {
    byte[] pdf = pdfService.generate(id);
    String filename = "factura-" + id + ".pdf";
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
        .contentType(MediaType.APPLICATION_PDF)
        .body(new ByteArrayResource(pdf));
  }

  @PostMapping("/invoices/{id}/rectify")
  @Override
  public ResponseEntity<Object> rectifyInvoice(
      @PathVariable UUID id,
      @NotNull @RequestParam @Valid UUID seriesId,
      @Valid @RequestBody RectificationRequest request) {
    return ResponseEntity.status(201)
        .body(
            service.rectifyInvoice(
                seriesId,
                id,
                request.getReason(),
                request.getMode() == null ? null : request.getMode().getValue(),
                request.getReturnReference(),
                request.getLines()));
  }
}
