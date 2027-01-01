package com.majillo.backend.service;

import com.majillo.backend.entity.Invoice;
import com.majillo.backend.entity.InvoiceItem;
import com.majillo.backend.repository.InvoiceRepository;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Genera PDFs fiscales desde snapshots persistidos, sin aceptar HTML del cliente. */
@Service
public class InvoicePdfService {
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  private final InvoiceRepository invoices;

  public InvoicePdfService(InvoiceRepository invoices) {
    this.invoices = invoices;
  }

  /** Genera el PDF de una factura emitida o rectificativa. */
  @Transactional(readOnly = true)
  public byte[] generate(java.util.UUID id) {
    Invoice invoice =
        invoices
            .findForPdfById(id)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Factura no encontrada"));
    if (invoice.getIssuedAt() == null) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden descargar facturas emitidas");
    }

    String html = render(invoice);
    try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      new PdfRendererBuilder()
          .useFastMode()
          .withHtmlContent(html, null)
          .toStream(output)
          .run();
      return output.toByteArray();
    } catch (Exception exception) {
      throw new IllegalStateException("No se pudo generar el PDF fiscal", exception);
    }
  }

  private String render(Invoice invoice) {
    boolean rectifying = "RECTIFYING_INVOICE".equals(invoice.getDocumentType());
    String title = rectifying ? "FACTURA RECTIFICATIVA" : "FACTURA";
    String number = safe(invoice.getSeriesCode()) + "-" + invoice.getNumber();
    String issuerName = valueOrPending(invoice.getIssuerLegalName());
    String issuerTaxIdentifier = valueOrPending(invoice.getIssuerTaxIdentifier());
    String issuerAddress = valueOrPending(invoice.getIssuerAddress());
    String recipientName =
        valueOrPending(firstNonBlank(invoice.getRecipientCompanyName(), invoice.getRecipientName()));
    String recipientTaxIdentifier = valueOrPending(invoice.getRecipientTaxIdentifier());
    String recipientAddress = valueOrPending(invoice.getRecipientAddress());
    StringBuilder rows = new StringBuilder();
    Map<BigDecimal, BigDecimal[]> taxBreakdown = new LinkedHashMap<>();
    for (InvoiceItem item : invoice.getItems()) {
      rows.append("<tr><td>").append(escape(item.getDescription())).append("<small>")
          .append(escape(item.getSku())).append("</small></td><td class=\"num\">")
          .append(item.getQuantity()).append("</td><td class=\"num\">")
          .append(money(item.getUnitPrice())).append("</td><td class=\"num\">")
          .append(money(item.getTaxableBase())).append("</td><td class=\"num\">")
          .append(money(item.getTaxAmount())).append("</td><td class=\"num\">")
          .append(money(item.getTotal())).append("</td></tr>");
      BigDecimal[] values = taxBreakdown.computeIfAbsent(item.getTaxRate(), ignored -> new BigDecimal[] {BigDecimal.ZERO, BigDecimal.ZERO});
      values[0] = values[0].add(item.getTaxableBase());
      values[1] = values[1].add(item.getTaxAmount());
    }
    StringBuilder taxes = new StringBuilder();
    taxBreakdown.forEach((rate, values) -> taxes.append("<tr><td>IVA ").append(money(rate))
        .append(" %</td><td class=\"num\">").append(money(values[0]))
        .append("</td><td class=\"num\">").append(money(values[1])).append("</td></tr>"));
    return """
        <html xmlns="http://www.w3.org/1999/xhtml"><head><meta charset="UTF-8" /><style>
        @page { size: A4; margin: 18mm 16mm 18mm 16mm; }
        * { box-sizing: border-box; } body { font-family: Arial, sans-serif; color: #172235; font-size: 10px; }
        h1 { font-size: 25px; margin: 0; color: #1557a0; } h2 { font-size: 12px; margin: 0 0 7px; }
        .top { display:table; width:100%%; border-bottom:3px solid #1557a0; padding-bottom:14px; }
        .top > div { display:table-cell; vertical-align:top; } .meta { text-align:right; }
        .meta strong { font-size:15px; display:block; }
        .parties { display:table; width:100%%; margin:20px 0; border-spacing:10px 0; }
        .parties .box { display:table-cell; width:50%%; vertical-align:top; }
        .box { border:1px solid #d4e2f0; border-radius:6px; padding:10px; min-height:90px; }
        .label { color:#53677e; font-size:8px; text-transform:uppercase; font-weight:bold; }
        .line { display:block; margin-top:4px; } table { width:100%%; border-collapse:collapse; }
        th { background:#eaf3fc; color:#10233b; text-align:left; font-size:8px; text-transform:uppercase; }
        th, td { padding:7px 6px; border-bottom:1px solid #d4e2f0; } .num { text-align:right; white-space:nowrap; }
        small { display:block; color:#53677e; margin-top:3px; } .summary { margin:18px 0 0 auto; width:45%%; }
        .summary td { border:0; padding:4px 0; } .summary .total td { border-top:2px solid #1557a0; font-size:14px; font-weight:bold; padding-top:8px; }
        .taxes { margin-top:18px; width:55%%; } .notice { margin-top:22px; padding:10px; background:#eaf3fc; border-left:3px solid #1557a0; }
        footer { position:fixed; bottom:0; left:0; right:0; color:#53677e; font-size:8px; text-align:center; }
        .brand-message { color:#1557a0; font-weight:bold; margin-right:8px; }
        </style></head><body>
        <div class="top"><div><h1>MAJILLO</h1><span>Documento fiscal</span></div>
        <div class="meta"><span class="label">%s</span><strong>%s</strong><span>Emisión: %s</span></div></div>
        <div class="parties"><div class="box"><span class="label">Emisor</span><strong class="line">%s</strong><span class="line">NIF/CIF: %s</span><span class="line">%s</span></div>
        <div class="box"><span class="label">Destinatario</span><strong class="line">%s</strong><span class="line">NIF/CIF: %s</span><span class="line">%s</span></div></div>
        <div class="box"><span class="label">Datos del documento</span><span class="line">Fecha de operación: %s · Moneda: %s · Territorio: %s</span>%s</div>
        <table style="margin-top:18px"><thead><tr><th>Concepto</th><th class="num">Cant.</th><th class="num">Precio ud.</th><th class="num">Base</th><th class="num">IVA</th><th class="num">Total</th></tr></thead><tbody>%s</tbody></table>
        <table class="taxes"><thead><tr><th>Desglose fiscal</th><th class="num">Base</th><th class="num">Cuota</th></tr></thead><tbody>%s</tbody></table>
        <table class="summary"><tr><td>Base imponible</td><td class="num">%s %s</td></tr><tr><td>Descuentos</td><td class="num">%s %s</td></tr><tr><td>Impuestos</td><td class="num">%s %s</td></tr><tr class="total"><td>TOTAL</td><td class="num">%s %s</td></tr></table>
        %s<footer><span class="brand-message">Gracias por confiar en Majillo · Cada pedido cuenta.</span>
        Documento generado desde datos fiscales persistidos · Conservar según normativa aplicable</footer></body></html>
        """.formatted(
            title, escape(number), date(invoice), escape(issuerName),
            escape(issuerTaxIdentifier), escape(issuerAddress),
            escape(recipientName), escape(recipientTaxIdentifier), escape(recipientAddress),
            invoice.getOperationDate() == null ? "—" : DATE.format(invoice.getOperationDate()),
            escape(invoice.getCurrencyCode()), escape(territoryLabel(invoice.getFiscalTerritory())),
            rectificationNotice(invoice, rectifying) + fiscalDataWarning(invoice), rows, taxes,
            money(invoice.getSubtotal()),
            escape(invoice.getCurrencyCode()), money(invoice.getDiscountTotal()),
            escape(invoice.getCurrencyCode()), money(invoice.getTaxTotal()),
            escape(invoice.getCurrencyCode()), money(invoice.getTotal()),
            escape(invoice.getCurrencyCode()),
            rectifying
                ? "<div class=\"notice\"><strong>Motivo de rectificación:</strong> "
                    + escape(invoice.getRectificationReason()) + "</div>"
                : "");
  }

  private String rectificationNotice(Invoice invoice, boolean rectifying) {
    if (!rectifying || invoice.getRectifiedInvoice() == null) return "";
    Invoice original = invoice.getRectifiedInvoice();
    String originalNumber = safe(original.getSeriesCode()) + "-" + original.getNumber();
    return "<span class=\"line\"><strong>Rectifica a:</strong> factura "
        + escape(originalNumber)
        + "</span>";
  }

  private String date(Invoice invoice) {
    return invoice.getIssuedAt() == null ? "—" : DATE.format(invoice.getIssuedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
  }

  private String fiscalDataWarning(Invoice invoice) {
    if (hasText(invoice.getIssuerTaxIdentifier()) && hasText(invoice.getIssuerAddress())) return "";
    return "<span class=\"line notice\"><strong>Perfil fiscal provisional:</strong> faltan datos "
        + "obligatorios del emisor. No usar como factura fiscal definitiva.</span>";
  }

  private String territoryLabel(String territory) {
    return switch (territory == null ? "" : territory) {
      case "SPAIN_MAINLAND" -> "España peninsular y Baleares";
      case "CANARY_ISLANDS" -> "Canarias";
      case "EU" -> "Unión Europea";
      case "OUTSIDE_EU" -> "Fuera de la Unión Europea";
      default -> valueOrPending(territory);
    };
  }

  private String valueOrPending(String value) {
    return hasText(value) ? value : "Pendiente de completar";
  }

  private boolean hasText(String value) {
    return value != null && !value.isBlank();
  }

  private String money(BigDecimal value) {
    return value == null ? "—" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
  }

  private String firstNonBlank(String first, String second) {
    return first != null && !first.isBlank() ? first : second;
  }

  private String safe(String value) {
    return value == null || value.isBlank() ? "SIN-SERIE" : value;
  }

  private String escape(String value) {
    if (value == null) return "—";
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&#39;");
  }
}
