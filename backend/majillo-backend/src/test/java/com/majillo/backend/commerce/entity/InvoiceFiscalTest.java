package com.majillo.backend.commerce.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.majillo.backend.entity.Invoice;
import com.majillo.backend.entity.InvoiceItem;
import com.majillo.backend.entity.InvoiceSeries;
import com.majillo.backend.entity.InvoiceStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InvoiceFiscalTest {

  @Test
  void calculatesAndLocksFiscalSnapshotWhenIssued() {
    Invoice invoice = new Invoice(new InvoiceSeries("F"), null);

    invoice.addItem(
        new InvoiceItem(
            invoice,
            "Camiseta",
            "CAM-001",
            2,
            new BigDecimal("25.00"),
            new BigDecimal("5.00"),
            new BigDecimal("21.00")));

    invoice.issue();

    assertEquals(InvoiceStatus.ISSUED, invoice.getStatus());
    assertEquals(new BigDecimal("45.00"), invoice.getSubtotal());
    assertEquals(new BigDecimal("9.45"), invoice.getTaxTotal());
    assertEquals(new BigDecimal("54.45"), invoice.getTotal());
    assertThrows(
        IllegalStateException.class,
        () ->
            invoice.addItem(
                new InvoiceItem(
                    invoice,
                    "Otra línea",
                    "CAM-002",
                    1,
                    new BigDecimal("10.00"),
                    BigDecimal.ZERO,
                    new BigDecimal("21.00"))));
  }

  @Test
  void createsNegativeRectificationWithoutChangingOriginal() {
    Invoice original = new Invoice(new InvoiceSeries("F"), null);
    original.addItem(
        new InvoiceItem(
            original,
            "Camiseta",
            "CAM-001",
            1,
            new BigDecimal("25.00"),
            BigDecimal.ZERO,
            new BigDecimal("21.00")));
    original.snapshotIssuer("Majillo", "PENDING", "Pendiente", "SPAIN_MAINLAND");
    original.issue();

    Invoice rectification = new Invoice(new InvoiceSeries("R"), null);
    rectification.markAsRectification(original, "Devolución completa");
    rectification.addRectificationItem(
        new InvoiceItem(
            rectification,
            "Camiseta",
            "CAM-001",
            1,
            new BigDecimal("25.00"),
            BigDecimal.ZERO,
            new BigDecimal("21.00"),
            (short) -1));
    rectification.issue();

    assertEquals(new BigDecimal("30.25"), original.getTotal());
    assertEquals(new BigDecimal("-30.25"), rectification.getTotal());
    assertEquals(InvoiceStatus.ISSUED, rectification.getStatus());
    assertEquals("RECTIFYING_INVOICE", rectification.getDocumentType());
    assertEquals("Devolución completa", rectification.getRectificationReason());
  }

  @Test
  void supportsPartialRectificationModeAndReturnReference() {
    Invoice original = new Invoice(new InvoiceSeries("F"), null);
    original.addItem(
        new InvoiceItem(
            original,
            "Camiseta",
            "CAM-001",
            3,
            new BigDecimal("25.00"),
            new BigDecimal("6.00"),
            new BigDecimal("21.00")));
    original.issue();

    Invoice rectification = new Invoice(new InvoiceSeries("R"), null);
    rectification.markAsRectification(
        original, "Devolución parcial", "PARTIAL", "DEV-2025-001");
    InvoiceItem rectifiedLine =
        new InvoiceItem(
            rectification,
            "Camiseta",
            "CAM-001",
            1,
            new BigDecimal("25.00"),
            new BigDecimal("2.00"),
            new BigDecimal("21.00"),
            (short) -1);
    rectifiedLine.setSourceInvoiceItem(original.getItems().get(0));
    rectification.addRectificationItem(rectifiedLine);
    rectification.issue();

    assertEquals("PARTIAL", rectification.getRectificationMode());
    assertEquals("DEV-2025-001", rectification.getRectificationReference());
    assertEquals(original.getItems().get(0), rectifiedLine.getSourceInvoiceItem());
    assertEquals(new BigDecimal("-27.83"), rectification.getTotal());
  }
}
