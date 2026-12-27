package com.majillo.backend.catalog.web;

import com.majillo.backend.catalog.entity.*;
import com.majillo.backend.catalog.service.CatalogService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal; import java.util.*;

/** API REST del catálogo normalizado e inventario auditable. */
@RestController @RequestMapping("/api/v1")
public class CatalogController {
    private final CatalogService service; public CatalogController(CatalogService service){this.service=service;}
    public record NameRequest(@NotBlank @jakarta.validation.constraints.Size(max=100) String name){}
    public record SizeRequest(@NotBlank String code,@NotBlank String name){}
    public record ColorRequest(@NotBlank String code,@NotBlank String name,@Pattern(regexp="^#[0-9A-Fa-f]{6}$") String hexCode){}
    public record ProductRequest(@NotBlank String name,String reference,String description,UUID categoryId,UUID brandId){}
    public record VariantRequest(@NotNull UUID productId,UUID sizeId,UUID colorId,@NotBlank String sku){}
    public record OfferRequest(@NotNull UUID supplierId,@NotNull UUID variantId,@NotBlank String supplierSku,@NotNull @DecimalMin("0.00") BigDecimal unitCost,String currency){}
    public record WarehouseRequest(@NotBlank String name,@NotBlank String code,String address){}
    public record StockRequest(@NotNull UUID warehouseId,@NotNull UUID variantId,@NotNull Integer delta,@NotBlank String reason,String reference){}
    @PostMapping("/categories") ResponseEntity<Category> category(@Valid @RequestBody NameRequest r){return ResponseEntity.status(201).body(service.category(r.name));}
    @GetMapping("/categories") List<Category> categories(){return service.categories();}
    @PostMapping("/brands") ResponseEntity<Brand> brand(@Valid @RequestBody NameRequest r){return ResponseEntity.status(201).body(service.brand(r.name));}
    @GetMapping("/brands") List<Brand> brands(){return service.brands();}
    @PostMapping("/sizes") ResponseEntity<Size> size(@Valid @RequestBody SizeRequest r){return ResponseEntity.status(201).body(service.size(r.code,r.name));}
    @GetMapping("/sizes") List<Size> sizes(){return service.sizes();}
    @PostMapping("/colors") ResponseEntity<Color> color(@Valid @RequestBody ColorRequest r){return ResponseEntity.status(201).body(service.color(r.code,r.name,r.hexCode));}
    @GetMapping("/colors") List<Color> colors(){return service.colors();}
    @PostMapping("/products") ResponseEntity<Product> product(@Valid @RequestBody ProductRequest r){return ResponseEntity.status(201).body(service.product(r.name,r.reference,r.description,r.categoryId,r.brandId));}
    @GetMapping("/products") List<Product> products(){return service.products();}
    @PostMapping("/variants") ResponseEntity<ProductVariant> variant(@Valid @RequestBody VariantRequest r){return ResponseEntity.status(201).body(service.variant(r.productId,r.sizeId,r.colorId,r.sku));}
    @GetMapping("/products/{productId}/variants") List<ProductVariant> variants(@PathVariable UUID productId){return service.variants(productId);}
    @PostMapping("/supplier-offers") ResponseEntity<SupplierOffer> offer(@Valid @RequestBody OfferRequest r){return ResponseEntity.status(201).body(service.offer(r.supplierId,r.variantId,r.supplierSku,r.unitCost,r.currency));}
    @GetMapping("/variants/{variantId}/supplier-offers") List<SupplierOffer> offers(@PathVariable UUID variantId){return service.offers(variantId);}
    @PostMapping("/warehouses") ResponseEntity<Warehouse> warehouse(@Valid @RequestBody WarehouseRequest r){return ResponseEntity.status(201).body(service.warehouse(r.name,r.code,r.address));}
    @GetMapping("/warehouses") List<Warehouse> warehouses(){return service.warehouses();}
    @PostMapping("/stock/adjustments") ResponseEntity<InventoryStock> adjust(@Valid @RequestBody StockRequest r){return ResponseEntity.ok(service.adjust(r.warehouseId,r.variantId,r.delta,r.reason,r.reference));}
    @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock") InventoryStock stock(@PathVariable UUID warehouseId,@PathVariable UUID variantId){return service.currentStock(warehouseId,variantId);}
    @GetMapping("/warehouses/{warehouseId}/variants/{variantId}/stock-movements") List<InventoryMovement> movements(@PathVariable UUID warehouseId,@PathVariable UUID variantId){return service.movements(warehouseId,variantId);}
}
