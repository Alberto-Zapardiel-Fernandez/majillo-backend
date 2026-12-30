package com.majillo.backend.commerce.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.majillo.backend.entity.Supplier;
import com.majillo.backend.entity.SupplierInvoice;
import com.majillo.backend.entity.SupplierInvoiceItem;
import com.majillo.backend.entity.SupplierInvoiceStatus;
import com.majillo.backend.entity.SupplierInvoicePaymentStatus;
import com.majillo.backend.entity.SupplierPayment;
import com.majillo.backend.entity.SupplierPaymentReconciliationStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class SupplierInvoiceTest {

  @Test
  void snapshotsSupplierInvoiceTotalsAndLocksAfterRecording() {
    Supplier supplier = new Supplier("Proveedor de prueba");
    SupplierInvoice invoice =
        new SupplierInvoice(
            supplier,
            null,
            "FAC-001",
            LocalDate.of(2026, 12, 30),
            null,
            null,
            "EUR",
            null);
    invoice.addItem(
        new SupplierInvoiceItem(
            invoice,
            "Camiseta",
            "CAM-001",
            2,
            new BigDecimal("25.00"),
            new BigDecimal("5.00"),
            new BigDecimal("21.00")));

    invoice.record();

    assertEquals(SupplierInvoiceStatus.RECORDED, invoice.getStatus());
    assertEquals(new BigDecimal("45.00"), invoice.getSubtotal());
    assertEquals(new BigDecimal("9.45"), invoice.getTaxTotal());
    assertEquals(new BigDecimal("54.45"), invoice.getTotal());
    assertThrows(
        IllegalStateException.class,
        () ->
            invoice.addItem(
                new SupplierInvoiceItem(
                    invoice,
                    "Otra línea",
                    "CAM-002",
                    1,
                    new BigDecimal("10.00"),
                    BigDecimal.ZERO,
                    new BigDecimal("21.00"))));
  }

  @Test
  void createsCreditNoteAndTracksPartialPayment() {
    Supplier supplier = new Supplier("Proveedor de prueba");
    SupplierInvoice original =
        new SupplierInvoice(
            supplier, null, "FAC-002", LocalDate.of(2026, 12, 30), null, null, "EUR", null);
    SupplierInvoiceItem originalLine =
        new SupplierInvoiceItem(
            original,
            "Camiseta",
            "CAM-001",
            2,
            new BigDecimal("25.00"),
            BigDecimal.ZERO,
            new BigDecimal("21.00"));
    original.addItem(originalLine);
    original.record();

    SupplierInvoice credit =
        new SupplierInvoice(
            supplier, null, "ABO-001", LocalDate.of(2026, 12, 31), null, null, "EUR", null);
    credit.markAsCreditNote(original, "Devolución de una unidad");
    SupplierInvoiceItem creditLine =
        new SupplierInvoiceItem(
            credit,
            "Camiseta",
            "CAM-001",
            1,
            new BigDecimal("25.00"),
            BigDecimal.ZERO,
            new BigDecimal("21.00"),
            (short) -1);
    creditLine.setSourceInvoiceItem(originalLine);
    credit.addItem(creditLine);
    credit.record();

    original.registerPayment(new BigDecimal("20.00"));

    assertEquals(new BigDecimal("-30.25"), credit.getTotal());
    assertEquals(new BigDecimal("20.00"), original.getPaidAmount());
    assertEquals(SupplierInvoicePaymentStatus.PARTIALLY_PAID, original.getPaymentStatus());
    assertEquals(originalLine, creditLine.getSourceInvoiceItem());
    assertThrows(
        IllegalArgumentException.class,
        () -> original.registerPayment(new BigDecimal("50.00")));

    SupplierPayment payment =
        new SupplierPayment(
            original,
            new BigDecimal("20.00"),
            LocalDate.of(2026, 12, 31),
            "PAY-001",
            null);
    payment.reconcile("BANK-001", "ES00-0000", "Comprobado contra extracto");
    assertEquals(SupplierPaymentReconciliationStatus.RECONCILED, payment.getReconciliationStatus());
    assertEquals("BANK-001", payment.getBankTransactionId());
  }
}
