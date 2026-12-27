package com.majillo.backend.catalog.web;

import com.majillo.backend.catalog.entity.Brand;
import com.majillo.backend.catalog.entity.Category;
import com.majillo.backend.catalog.entity.Color;
import com.majillo.backend.catalog.entity.InventoryMovement;
import com.majillo.backend.catalog.entity.InventoryStock;
import com.majillo.backend.catalog.entity.Product;
import com.majillo.backend.catalog.entity.ProductImage;
import com.majillo.backend.catalog.entity.ProductVariant;
import com.majillo.backend.catalog.entity.Size;
import com.majillo.backend.catalog.entity.SupplierOffer;
import com.majillo.backend.catalog.entity.Warehouse;
import com.majillo.backend.catalog.service.CatalogService;
import com.majillo.backend.catalog.service.ProductImageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** API REST del catálogo normalizado e inventario auditable. */
@RestController
@RequestMapping("/api/v1")
public class CatalogController {
  private final CatalogService service;
  private final ProductImageService productImages;

  public CatalogController(CatalogService service, ProductImageService productImages) {
    this.service = service;
    this.productImages = productImages;
  }

  public record ImageResponse(
      UUID id,
      String publicUrl,
      String altText,
      int sortOrder,
      boolean primary,
      String mimeType,
      long fileSize) {
    static ImageResponse from(ProductImage image) {
      return new ImageResponse(
          image.getId(),
          image.getPublicUrl(),
          image.getAltText(),
          image.getSortOrder(),
          image.isPrimary(),
          image.getMimeType(),
          image.getFileSize());
    }
  }

  public record NameRequest(
      @NotBlank @jakarta.validation.constraints.Size(max = 100) String name) {}

  public record SizeRequest(@NotBlank String code, @NotBlank String name) {}

  public record ColorRequest(
      @NotBlank String code,
      @NotBlank String name,
      @Pattern(regexp = "^#[0-9A-Fa-f]{6}$") String hexCode) {}

  public record ProductRequest(
      @NotBlank String name, String reference, String description, UUID categoryId, UUID brandId) {}

  public record VariantRequest(
      @NotNull UUID productId, UUID sizeId, UUID colorId, @NotBlank String sku) {}

  public record OfferRequest(
      @NotNull UUID supplierId,
      @NotNull UUID variantId,
      @NotBlank String supplierSku,
      @NotNull @DecimalMin("0.00") BigDecimal unitCost,
      String currency) {}

  public record WarehouseRequest(@NotBlank String name, @NotBlank String code, String address) {}

  public record StockRequest(
      @NotNull UUID warehouseId,
      @NotNull UUID variantId,
      @NotNull Integer delta,
      @NotBlank String reason,
      String reference) {}

  public record ProductStatusRequest(@NotNull Boolean active) {}

  public record ImageOrderRequest(@NotNull List<UUID> imageIds) {}

  @PostMapping("/categories")
  ResponseEntity<Category> category(@Valid @RequestBody NameRequest r) {
    return ResponseEntity.status(201).body(service.category(r.name));
  }

  @GetMapping("/categories")
  List<Category> categories() {
    return service.categories();
  }

  @PostMapping("/brands")
  ResponseEntity<Brand> brand(@Valid @RequestBody NameRequest r) {
    return ResponseEntity.status(201).body(service.brand(r.name));
  }

  @GetMapping("/brands")
  List<Brand> brands() {
    return service.brands();
  }

  @PostMapping("/sizes")
  ResponseEntity<Size> size(@Valid @RequestBody SizeRequest r) {
    return ResponseEntity.status(201).body(service.size(r.code, r.name));
  }

  @GetMapping("/sizes")
  List<Size> sizes() {
    return service.sizes();
  }

  @PostMapping("/colors")
  ResponseEntity<Color> color(@Valid @RequestBody ColorRequest r) {
    return ResponseEntity.status(201).body(service.color(r.code, r.name, r.hexCode));
  }

  @GetMapping("/colors")
  List<Color> colors() {
    return service.colors();
  }

  @PostMapping("/products")
  ResponseEntity<Product> product(@Valid @RequestBody ProductRequest r) {
    return ResponseEntity.status(201)
        .body(service.product(r.name, r.reference, r.description, r.categoryId, r.brandId));
  }

  @GetMapping("/products")
  List<Product> products() {
    return service.products();
  }

  @PutMapping("/products/{productId}")
  Product updateProduct(@PathVariable UUID productId, @Valid @RequestBody ProductRequest r) {
    return service.updateProduct(
        productId, r.name, r.reference, r.description, r.categoryId, r.brandId);
  }

  @PatchMapping("/products/{productId}/status")
  Product productStatus(@PathVariable UUID productId, @Valid @RequestBody ProductStatusRequest r) {
    return service.setProductActive(productId, r.active);
  }

  @GetMapping("/products/{productId}/images")
  List<ImageResponse> images(@PathVariable UUID productId) {
    return productImages.list(productId).stream().map(ImageResponse::from).toList();
  }

  @PostMapping(
      value = "/products/{productId}/images",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  ResponseEntity<ImageResponse> uploadImage(
      @PathVariable UUID productId,
      @RequestPart("file") MultipartFile file,
      @RequestPart(value = "altText", required = false) String altText) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ImageResponse.from(productImages.upload(productId, file, altText)));
  }

  @DeleteMapping("/product-images/{imageId}")
  ResponseEntity<Void> deleteImage(@PathVariable UUID imageId) {
    productImages.delete(imageId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/product-images/{imageId}/primary")
  ImageResponse primaryImage(@PathVariable UUID imageId) {
    return ImageResponse.from(productImages.setPrimary(imageId));
  }

  @PutMapping("/products/{productId}/images/order")
  List<ImageResponse> reorderImages(
      @PathVariable UUID productId, @Valid @RequestBody ImageOrderRequest request) {
    return productImages.reorder(productId, request.imageIds()).stream()
        .map(ImageResponse::from)
        .toList();
  }

  @PostMapping("/variants")
  ResponseEntity<ProductVariant> variant(@Valid @RequestBody VariantRequest r) {
    return ResponseEntity.status(201)
        .body(service.variant(r.productId, r.sizeId, r.colorId, r.sku));
  }

  @GetMapping("/products/{productId}/variants")
  List<ProductVariant> variants(@PathVariable UUID productId) {
    return service.variants(productId);
  }

  @PostMapping("/supplier-offers")
  ResponseEntity<SupplierOffer> offer(@Valid @RequestBody OfferRequest r) {
    return ResponseEntity.status(201)
        .body(service.offer(r.supplierId, r.variantId, r.supplierSku, r.unitCost, r.currency));
  }

  @GetMapping("/variants/{variantId}/supplier-offers")
  List<SupplierOffer> offers(@PathVariable UUID variantId) {
    return service.offers(variantId);
  }

  @PostMapping("/warehouses")
  ResponseEntity<Warehouse> warehouse(@Valid @RequestBody WarehouseRequest r) {
    return ResponseEntity.status(201).body(service.warehouse(r.name, r.code, r.address));
  }

  @GetMapping("/warehouses")
  List<Warehouse> warehouses() {
    return service.warehouses();
  }

  @PostMapping("/stock/adjustments")
  ResponseEntity<InventoryStock> adjust(@Valid @RequestBody StockRequest r) {
    return ResponseEntity.ok(
        service.adjust(r.warehouseId, r.variantId, r.delta, r.reason, r.reference));
  }

  @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock")
  InventoryStock stock(@PathVariable UUID warehouseId, @PathVariable UUID variantId) {
    return service.currentStock(warehouseId, variantId);
  }

  @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock-movements")
  List<InventoryMovement> movements(@PathVariable UUID warehouseId, @PathVariable UUID variantId) {
    return service.movements(warehouseId, variantId);
  }
}
