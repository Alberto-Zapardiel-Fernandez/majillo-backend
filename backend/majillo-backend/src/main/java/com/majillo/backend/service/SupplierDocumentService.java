package com.majillo.backend.service;

import com.majillo.backend.entity.SupplierDocumentAttachment;
import com.majillo.backend.entity.SupplierInvoice;
import com.majillo.backend.entity.SupplierPayment;
import com.majillo.backend.repository.SupplierDocumentAttachmentRepository;
import com.majillo.backend.repository.SupplierInvoiceRepository;
import com.majillo.backend.repository.SupplierPaymentRepository;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Gestiona justificantes privados de facturas y pagos de proveedores. */
@Service
public class SupplierDocumentService {
  private static final long MAX_FILE_SIZE = 20 * 1024 * 1024;
  private static final List<String> ALLOWED_TYPES =
      List.of("application/pdf", "image/jpeg", "image/png");

  private final SupplierInvoiceRepository invoices;
  private final SupplierPaymentRepository payments;
  private final SupplierDocumentAttachmentRepository attachments;
  private final HttpClient httpClient = HttpClient.newHttpClient();
  private final String supabaseUrl;
  private final String serviceRoleKey;
  private final String bucket;

  public SupplierDocumentService(
      SupplierInvoiceRepository invoices,
      SupplierPaymentRepository payments,
      SupplierDocumentAttachmentRepository attachments,
      @Value("${application.storage.supabase-url:}") String supabaseUrl,
      @Value("${application.storage.supabase-service-role-key:}") String serviceRoleKey,
      @Value("${application.storage.supplier-documents-bucket:supplier-documents}")
          String bucket) {
    this.invoices = invoices;
    this.payments = payments;
    this.attachments = attachments;
    this.supabaseUrl = supabaseUrl.replaceAll("/$", "");
    this.serviceRoleKey = serviceRoleKey;
    this.bucket = bucket;
  }

  @Transactional(readOnly = true)
  public List<SupplierDocumentAttachment> list(UUID invoiceId) {
    requireInvoice(invoiceId);
    return attachments.findAllBySupplierInvoiceIdOrderByCreatedAtAsc(invoiceId);
  }

  /** Generates a short-lived URL for a private supplier document. */
  @Transactional(readOnly = true)
  public Map<String, Object> signedDownloadUrl(UUID invoiceId, UUID attachmentId) {
    requireInvoice(invoiceId);
    SupplierDocumentAttachment attachment =
        attachments
            .findById(attachmentId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
    if (!invoiceId.equals(attachment.getSupplierInvoice().getId()))
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado");
    String url = createSignedUrl(attachment.getStoragePath());
    return Map.of("url", url, "expiresIn", 300);
  }

  @Transactional
  public SupplierDocumentAttachment upload(
      UUID invoiceId, UUID paymentId, String documentType, MultipartFile file) {
    SupplierInvoice invoice = requireInvoice(invoiceId);
    SupplierPayment payment = null;
    if (paymentId != null) {
      payment =
          payments
              .findById(paymentId)
              .orElseThrow(
                  () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pago no encontrado"));
      if (!invoiceId.equals(payment.getSupplierInvoice().getId()))
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST, "El pago no pertenece a la factura");
    }
    validate(file, documentType);
    byte[] content = read(file);
    String hash = sha256(content);
    String path = invoiceId + "/" + UUID.randomUUID() + extension(file.getContentType());
    uploadToStorage(path, file, content);
    return attachments.save(
        new SupplierDocumentAttachment(
            invoice,
            payment,
            documentType.trim().toUpperCase(),
            file.getOriginalFilename() == null ? "documento" : file.getOriginalFilename(),
            path,
            file.getContentType(),
            file.getSize(),
            hash));
  }

  private SupplierInvoice requireInvoice(UUID invoiceId) {
    return invoices
        .findById(invoiceId)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Factura no encontrada"));
  }

  private void validate(MultipartFile file, String documentType) {
    if (file == null || file.isEmpty())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El documento es obligatorio");
    if (file.getSize() > MAX_FILE_SIZE)
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El documento no puede superar 20 MB");
    if (!ALLOWED_TYPES.contains(file.getContentType()))
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Solo se permiten PDF, JPG y PNG");
    if (documentType == null || documentType.isBlank())
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "El tipo de documento es obligatorio");
  }

  private byte[] read(MultipartFile file) {
    try {
      return file.getBytes();
    } catch (IOException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "No se pudo leer el documento", exception);
    }
  }

  private String sha256(byte[] content) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 no está disponible", exception);
    }
  }

  private String extension(String contentType) {
    return switch (contentType) {
      case "application/pdf" -> ".pdf";
      case "image/jpeg" -> ".jpg";
      case "image/png" -> ".png";
      default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato no permitido");
    };
  }

  private void uploadToStorage(String path, MultipartFile file, byte[] content) {
    if (supabaseUrl.isBlank() || serviceRoleKey.isBlank())
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "El almacenamiento documental no está configurado");
    try {
      HttpRequest request =
          HttpRequest.newBuilder(
                  URI.create(supabaseUrl + "/storage/v1/object/" + bucket + "/" + path))
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceRoleKey)
              .header("apikey", serviceRoleKey)
              .header("x-upsert", "false")
              .header(HttpHeaders.CONTENT_TYPE, file.getContentType())
              .PUT(HttpRequest.BodyPublishers.ofByteArray(content))
              .build();
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300)
        throw new ResponseStatusException(
            HttpStatus.BAD_GATEWAY, "El almacenamiento rechazó el documento");
    } catch (IOException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "No se pudo subir el documento", exception);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La subida fue interrumpida", exception);
    }
  }

  private String createSignedUrl(String path) {
    if (supabaseUrl.isBlank() || serviceRoleKey.isBlank())
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "El almacenamiento documental no está configurado");
    try {
      HttpRequest request =
          HttpRequest.newBuilder(
                  URI.create(supabaseUrl + "/storage/v1/object/sign/" + bucket + "/" + path))
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceRoleKey)
              .header("apikey", serviceRoleKey)
              .header(HttpHeaders.CONTENT_TYPE, "application/json")
              .POST(HttpRequest.BodyPublishers.ofString("{\"expiresIn\":300}"))
              .build();
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300)
        throw new ResponseStatusException(
            HttpStatus.BAD_GATEWAY, "El almacenamiento rechazó la URL firmada");
      String signedPath = extractSignedPath(response.body());
      return signedPath.startsWith("http")
          ? signedPath
          : supabaseUrl
              + "/storage/v1"
              + (signedPath.startsWith("/") ? signedPath : "/" + signedPath);
    } catch (IOException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "No se pudo generar la URL firmada", exception);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La generación de la URL fue interrumpida", exception);
    }
  }

  private String extractSignedPath(String responseBody) {
    String marker = "\"signedURL\":\"";
    int start = responseBody.indexOf(marker);
    if (start < 0)
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La respuesta de Storage no contiene una URL firmada");
    int valueStart = start + marker.length();
    int valueEnd = responseBody.indexOf('"', valueStart);
    if (valueEnd < 0)
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La respuesta de Storage contiene una URL inválida");
    return responseBody.substring(valueStart, valueEnd).replace("\\/", "/");
  }
}
