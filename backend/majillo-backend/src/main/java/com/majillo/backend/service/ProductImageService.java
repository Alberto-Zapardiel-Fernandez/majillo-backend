package com.majillo.backend.service;

import com.majillo.backend.entity.Product;
import com.majillo.backend.entity.ProductImage;
import com.majillo.backend.entity.Color;
import com.majillo.backend.repository.ColorRepository;
import com.majillo.backend.repository.ProductImageRepository;
import com.majillo.backend.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Gestiona la subida y el ciclo de vida de imágenes en Supabase Storage. */
@Service
public class ProductImageService {

  private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
  private static final List<String> ALLOWED_TYPES =
      List.of("image/jpeg", "image/png", "image/webp");

  private final ProductRepository products;
  private final ProductImageRepository images;
  private final ColorRepository colors;
  private final HttpClient httpClient;
  private final EntityManager entityManager;
  private final String supabaseUrl;
  private final String serviceRoleKey;
  private final String bucket;

  public ProductImageService(
      ProductRepository products,
      ProductImageRepository images,
      ColorRepository colors,
      EntityManager entityManager,
      @Value("${application.storage.supabase-url:}") String supabaseUrl,
      @Value("${application.storage.supabase-service-role-key:}") String serviceRoleKey,
      @Value("${application.storage.product-images-bucket:product-images}") String bucket) {
    this.products = products;
    this.images = images;
    this.colors = colors;
    this.entityManager = entityManager;
    this.httpClient = HttpClient.newHttpClient();
    this.supabaseUrl = supabaseUrl.replaceAll("/$", "");
    this.serviceRoleKey = serviceRoleKey;
    this.bucket = bucket;
  }

  /** Devuelve las imágenes ordenadas de un producto. */
  @Transactional(readOnly = true)
  public List<ProductImage> list(UUID productId) {
    requireProduct(productId);
    return images.findAllByProductIdOrderBySortOrderAscCreatedAtAsc(productId);
  }

  /** Sube una imagen a Supabase y persiste sus metadatos. */
  @Transactional
  public ProductImage upload(UUID productId, MultipartFile file, String altText, UUID colorId) {
    Product product = requireProduct(productId);
    Color color = colorId == null ? null : colors.findById(colorId).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Color no encontrado"));
    validateConfiguration();
    validateFile(file);

    String extension = extension(file.getContentType());
    String path = productId + "/" + UUID.randomUUID() + extension;
    uploadToSupabase(path, file);

    List<ProductImage> current =
        images.findAllByProductIdOrderBySortOrderAscCreatedAtAsc(productId);
    boolean primary = current.isEmpty();
    String publicUrl = supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + path;
    return images.save(
        new ProductImage(
            product,
            color,
            path,
            publicUrl,
            altText == null || altText.isBlank() ? product.getName() : altText.trim(),
            current.size(),
            primary,
            file.getContentType(),
            file.getSize()));
  }

  /** Elimina una imagen de Storage y de la base de datos. */
  @Transactional
  public void delete(UUID imageId) {
    ProductImage image =
        images
            .findById(imageId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada"));
    validateConfiguration();
    deleteFromSupabase(image.getStoragePath());
    images.delete(image);
    if (image.isPrimary()) {
      images.findAllByProductIdOrderBySortOrderAscCreatedAtAsc(image.getProduct().getId()).stream()
          .findFirst()
          .ifPresent(
              next -> {
                next.markPrimary(true);
                images.save(next);
              });
    }
  }

  /** Marca una imagen como principal y desmarca la anterior. */
  @Transactional
  public ProductImage setPrimary(UUID imageId) {
    ProductImage selected =
        images
            .findById(imageId)
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada"));
    List<ProductImage> productImages =
        images.findAllByProductIdOrderBySortOrderAsc(selected.getProduct().getId());
    productImages.forEach(image -> image.markPrimary(image.getId().equals(imageId)));
    images.saveAll(productImages);
    entityManager.flush();
    return selected;
  }

  /** Reordena las imágenes de un producto. */
  @Transactional
  public List<ProductImage> reorder(UUID productId, List<UUID> orderedIds) {
    requireProduct(productId);
    List<ProductImage> productImages = images.findAllByProductIdOrderBySortOrderAsc(productId);
    if (productImages.size() != orderedIds.size()
        || productImages.stream()
            .map(ProductImage::getId)
            .anyMatch(id -> !orderedIds.contains(id))) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "La lista de imágenes no coincide con el producto");
    }
    for (int index = 0; index < orderedIds.size(); index++) {
      UUID imageId = orderedIds.get(index);
      productImages.stream()
          .filter(image -> image.getId().equals(imageId))
          .findFirst()
          .orElseThrow()
          .moveTo(index);
    }
    return images.saveAll(productImages);
  }

  private Product requireProduct(UUID productId) {
    return products
        .findById(productId)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
  }

  private void validateConfiguration() {
    if (supabaseUrl.isBlank() || serviceRoleKey.isBlank()) {
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "El almacenamiento de imágenes no está configurado");
    }
  }

  private void validateFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen es obligatoria");
    }
    if (file.getSize() > MAX_FILE_SIZE) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen no puede superar 10 MB");
    }
    if (!ALLOWED_TYPES.contains(file.getContentType())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solo se permiten JPG, PNG o WebP");
    }
  }

  private String extension(String contentType) {
    return switch (contentType) {
      case "image/jpeg" -> ".jpg";
      case "image/png" -> ".png";
      case "image/webp" -> ".webp";
      default ->
          throw new ResponseStatusException(
              HttpStatus.BAD_REQUEST, "Formato de imagen no permitido");
    };
  }

  private void uploadToSupabase(String path, MultipartFile file) {
    try {
      HttpRequest request =
          HttpRequest.newBuilder(storageUri(path))
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceRoleKey)
              .header("apikey", serviceRoleKey)
              .header("x-upsert", "false")
              .header(HttpHeaders.CONTENT_TYPE, file.getContentType())
              .PUT(HttpRequest.BodyPublishers.ofByteArray(file.getBytes()))
              .build();
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Supabase rechazó la imagen");
      }
    } catch (IOException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "No se pudo leer la imagen", exception);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La subida de imagen fue interrumpida", exception);
    }
  }

  private void deleteFromSupabase(String path) {
    try {
      HttpRequest request =
          HttpRequest.newBuilder(storageUri(path))
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + serviceRoleKey)
              .header("apikey", serviceRoleKey)
              .DELETE()
              .build();
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new ResponseStatusException(
            HttpStatus.BAD_GATEWAY, "Supabase no pudo eliminar la imagen");
      }
    } catch (IOException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "No se pudo eliminar la imagen", exception);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new ResponseStatusException(
          HttpStatus.BAD_GATEWAY, "La eliminación fue interrumpida", exception);
    }
  }

  private URI storageUri(String path) {
    return URI.create(supabaseUrl + "/storage/v1/object/" + bucket + "/" + path);
  }
}
