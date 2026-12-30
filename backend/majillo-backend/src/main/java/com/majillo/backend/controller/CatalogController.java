package com.majillo.backend.controller;

import com.majillo.backend.entity.Brand;
import com.majillo.backend.entity.Category;
import com.majillo.backend.entity.Color;
import com.majillo.backend.entity.Product;
import com.majillo.backend.entity.ProductImage;
import com.majillo.backend.entity.ProductVariant;
import com.majillo.backend.entity.Size;
import com.majillo.backend.entity.SupplierOffer;
import com.majillo.backend.service.CatalogService;
import com.majillo.backend.service.ProductImportService;
import com.majillo.backend.service.ProductImageService;
import com.majillo.backend.api.generated.CatalogApi;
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
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** API REST del catálogo normalizado e inventario auditable. */
@RestController
@RequestMapping("/api/v1")
public class CatalogController implements CatalogApi {
  private final CatalogService service;
  private final ProductImageService productImages;
  private final ProductImportService productImport;

  public CatalogController(
      CatalogService service,
      ProductImageService productImages,
      ProductImportService productImport) {
    this.service = service;
    this.productImages = productImages;
    this.productImport = productImport;
  }

  public record ImageResponse(
      UUID id,
      String publicUrl,
      String altText,
      UUID colorId,
      String colorName,
      int sortOrder,
      boolean primary,
      String mimeType,
      long fileSize) {
    static ImageResponse from(ProductImage image) {
      return new ImageResponse(
          image.getId(),
          image.getPublicUrl(),
          image.getAltText(),
          image.getColor() == null ? null : image.getColor().getId(),
          image.getColor() == null ? null : image.getColor().getName(),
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
      @NotBlank String name,
      String reference,
      String description,
      UUID categoryId,
      UUID brandId,
      UUID supplierId,
      @NotNull UUID defaultWarehouseId,
      @DecimalMin("0.00") BigDecimal costWithoutTax,
      @DecimalMin("0.00") BigDecimal basePrice,
      @DecimalMin("0.00") @jakarta.validation.constraints.DecimalMax("100.00")
          BigDecimal taxRate,
      @jakarta.validation.constraints.PositiveOrZero Integer minimumStock,
      String notes) {}

  public record VariantRequest(
      @NotNull UUID productId,
      UUID sizeId,
      UUID colorId,
      @NotBlank String sku,
      @DecimalMin("0.00") BigDecimal salePrice,
      @DecimalMin("0.00") @jakarta.validation.constraints.DecimalMax("100.00")
          BigDecimal taxRate,
      UUID supplierId,
      UUID defaultWarehouseId,
      @jakarta.validation.constraints.PositiveOrZero Integer stockMinimum) {}

  public record OfferRequest(
      @NotNull UUID supplierId,
      @NotNull UUID variantId,
      @NotBlank String supplierSku,
      @NotNull @DecimalMin("0.00") BigDecimal unitCost,
      String currency) {}

  public record ProductStatusRequest(@NotNull Boolean active) {}

  public record ImageOrderRequest(@NotNull List<UUID> imageIds) {}

  @PostMapping("/categories")
  @Override public ResponseEntity<Object> createCategory(@Valid @RequestBody com.majillo.backend.api.dto.NameRequest r) {
    return ResponseEntity.status(201).body(service.category(r.getName()));
  }

  @GetMapping("/categories")
  @Override public ResponseEntity<Object> listCategories() {
    return ResponseEntity.ok(service.categories());
  }

  @PutMapping("/categories/{categoryId}")
  @Override
  public ResponseEntity<Object> updateCategory(
      @PathVariable UUID categoryId,
      @Valid @RequestBody com.majillo.backend.api.dto.NameRequest request) {
    return ResponseEntity.ok(service.updateCategory(categoryId, request.getName()));
  }

  @DeleteMapping("/categories/{categoryId}")
  @Override
  public ResponseEntity<Void> deleteCategory(@PathVariable UUID categoryId) {
    service.deleteCategory(categoryId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/brands")
  @Override public ResponseEntity<Object> createBrand(@Valid @RequestBody com.majillo.backend.api.dto.NameRequest r) {
    return ResponseEntity.status(201).body(service.brand(r.getName()));
  }

  @GetMapping("/brands")
  @Override public ResponseEntity<Object> listBrands() {
    return ResponseEntity.ok(service.brands());
  }

  @PutMapping("/brands/{brandId}")
  @Override
  public ResponseEntity<Object> updateBrand(
      @PathVariable UUID brandId,
      @Valid @RequestBody com.majillo.backend.api.dto.NameRequest request) {
    return ResponseEntity.ok(service.updateBrand(brandId, request.getName()));
  }

  @DeleteMapping("/brands/{brandId}")
  @Override
  public ResponseEntity<Void> deleteBrand(@PathVariable UUID brandId) {
    service.deleteBrand(brandId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/sizes")
  @Override public ResponseEntity<Object> createSize(@Valid @RequestBody com.majillo.backend.api.dto.SizeRequest r) {
    return ResponseEntity.status(201).body(service.size(r.getCode(), r.getName()));
  }

  @GetMapping("/sizes")
  @Override public ResponseEntity<Object> listSizes() {
    return ResponseEntity.ok(service.sizes());
  }

  @PutMapping("/sizes/{sizeId}")
  @Override
  public ResponseEntity<Object> updateSize(
      @PathVariable UUID sizeId,
      @Valid @RequestBody com.majillo.backend.api.dto.SizeRequest request) {
    return ResponseEntity.ok(service.updateSize(sizeId, request.getCode(), request.getName()));
  }

  @DeleteMapping("/sizes/{sizeId}")
  @Override
  public ResponseEntity<Void> deleteSize(@PathVariable UUID sizeId) {
    service.deleteSize(sizeId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/colors")
  @Override public ResponseEntity<Object> createColor(@Valid @RequestBody com.majillo.backend.api.dto.ColorRequest r) {
    return ResponseEntity.status(201).body(service.color(r.getCode(), r.getName(), r.getHexCode()));
  }

  @GetMapping("/colors")
  @Override public ResponseEntity<Object> listColors() {
    return ResponseEntity.ok(service.colors());
  }

  @PutMapping("/colors/{colorId}")
  @Override
  public ResponseEntity<Object> updateColor(
      @PathVariable UUID colorId,
      @Valid @RequestBody com.majillo.backend.api.dto.ColorRequest request) {
    return ResponseEntity.ok(
        service.updateColor(colorId, request.getCode(), request.getName(), request.getHexCode()));
  }

  @DeleteMapping("/colors/{colorId}")
  @Override
  public ResponseEntity<Void> deleteColor(@PathVariable UUID colorId) {
    service.deleteColor(colorId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/products")
  @Override public ResponseEntity<Object> createProduct(@Valid @RequestBody com.majillo.backend.api.dto.ProductRequest r) {
    return ResponseEntity.status(201)
        .body(
            service.product(
                r.getName(),
                r.getReference(),
                r.getDescription(),
                r.getCategoryId(),
                r.getBrandId(),
                r.getSupplierId(),
                r.getDefaultWarehouseId(),
                r.getCostWithoutTax(),
                r.getBasePrice(),
                r.getTaxRate(),
                r.getMinimumStock() == null ? 0 : r.getMinimumStock(),
                r.getNotes()));
  }

  @GetMapping("/products")
  @Override public ResponseEntity<Object> listProducts() {
    return ResponseEntity.ok(service.products());
  }

  @PostMapping(
      value = "/products/import",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Object> importProducts(@RequestPart("file") MultipartFile file) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(new ImportResponse(productImport.importProducts(file)));
  }

  public record ImportResponse(int imported) {}

  @GetMapping("/products/import/template")
  public ResponseEntity<org.springframework.core.io.Resource> downloadProductImportTemplate() {
    return ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=productos-importacion.xlsx")
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(new ByteArrayResource(productImport.createTemplate()));
  }

  @PutMapping("/products/{productId}")
  @Override public ResponseEntity<Object> updateProduct(@PathVariable UUID productId, @Valid @RequestBody com.majillo.backend.api.dto.ProductRequest r) {
    return ResponseEntity.ok(service.updateProduct(
        productId,
        r.getName(),
        r.getReference(),
        r.getDescription(),
        r.getCategoryId(),
        r.getBrandId(),
        r.getSupplierId(),
        r.getDefaultWarehouseId(),
        r.getCostWithoutTax(),
        r.getBasePrice(),
        r.getTaxRate(),
        r.getMinimumStock() == null ? 0 : r.getMinimumStock(),
        r.getNotes()));
  }

  @PatchMapping("/products/{productId}/status")
  @Override public ResponseEntity<Object> updateProductStatus(@PathVariable UUID productId, @Valid @RequestBody com.majillo.backend.api.dto.ProductStatusRequest r) {
    return ResponseEntity.ok(service.setProductActive(productId, r.getActive()));
  }

  @GetMapping("/products/{productId}/images")
  @Override public ResponseEntity<Object> listProductImages(@PathVariable UUID productId) {
    return ResponseEntity.ok(productImages.list(productId).stream().map(ImageResponse::from).toList());
  }

  @PostMapping(
      value = "/products/{productId}/images",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Override public ResponseEntity<Object> uploadProductImage(
      @PathVariable UUID productId,
      @RequestPart("file") MultipartFile file,
      @RequestParam(value = "altText", required = false) String altText,
      @RequestParam(value = "colorId", required = false) UUID colorId) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ImageResponse.from(productImages.upload(productId, file, altText, colorId)));
  }

  @DeleteMapping("/product-images/{imageId}")
  @Override public ResponseEntity<Void> deleteProductImage(@PathVariable UUID imageId) {
    productImages.delete(imageId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/product-images/{imageId}/primary")
  @Override public ResponseEntity<Object> setPrimaryProductImage(@PathVariable UUID imageId) {
    return ResponseEntity.ok(ImageResponse.from(productImages.setPrimary(imageId)));
  }

  @PutMapping("/products/{productId}/images/order")
  @Override public ResponseEntity<Object> reorderProductImages(
      @PathVariable UUID productId,
      @Valid @RequestBody com.majillo.backend.api.dto.ImageOrderRequest request) {
    return ResponseEntity.ok(productImages.reorder(productId, request.getImageIds()).stream()
        .map(ImageResponse::from)
        .toList());
  }

  @PostMapping("/variants")
  @Override public ResponseEntity<Object> createVariant(@Valid @RequestBody com.majillo.backend.api.dto.VariantRequest r) {
    return ResponseEntity.status(201)
        .body(service.variant(
            r.getProductId(),
            r.getSizeId(),
            r.getColorId(),
            r.getSku(),
            r.getSalePrice(),
            r.getTaxRate(),
            r.getSupplierId(),
            r.getDefaultWarehouseId(),
            r.getStockMinimum() == null ? 0 : r.getStockMinimum(),
            true));
  }

  @GetMapping("/products/{productId}/variants")
  @Override public ResponseEntity<Object> listVariants(@PathVariable UUID productId) {
    return ResponseEntity.ok(service.variants(productId));
  }

  @PutMapping("/variants/{variantId}")
  @Override public ResponseEntity<Object> updateVariant(
      @PathVariable UUID variantId,
      @Valid @RequestBody com.majillo.backend.api.dto.VariantRequest r) {
    return ResponseEntity.ok(service.updateVariant(
        variantId,
        r.getProductId(),
        r.getSizeId(),
        r.getColorId(),
        r.getSku(),
        r.getSalePrice(),
        r.getTaxRate(),
        r.getSupplierId(),
        r.getDefaultWarehouseId(),
        r.getStockMinimum() == null ? 0 : r.getStockMinimum(),
        r.getActive() == null || r.getActive()));
  }

  @PostMapping("/supplier-offers")
  @Override public ResponseEntity<Object> createSupplierOffer(@Valid @RequestBody com.majillo.backend.api.dto.OfferRequest r) {
    return ResponseEntity.status(201)
        .body(service.offer(r.getSupplierId(), r.getVariantId(), r.getSupplierSku(), r.getUnitCost(), r.getCurrency()));
  }

  @GetMapping("/variants/{variantId}/supplier-offers")
  @Override public ResponseEntity<Object> listSupplierOffers(@PathVariable UUID variantId) {
    return ResponseEntity.ok(service.offers(variantId));
  }


}
