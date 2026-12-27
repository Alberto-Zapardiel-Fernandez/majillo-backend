package com.majillo.backend.service;

import com.majillo.backend.entity.Brand;
import com.majillo.backend.entity.Category;
import com.majillo.backend.entity.Color;
import com.majillo.backend.entity.InventoryMovement;
import com.majillo.backend.entity.InventoryStock;
import com.majillo.backend.entity.Product;
import com.majillo.backend.entity.ProductVariant;
import com.majillo.backend.entity.Size;
import com.majillo.backend.entity.SupplierOffer;
import com.majillo.backend.entity.Warehouse;
import com.majillo.backend.repository.BrandRepository;
import com.majillo.backend.repository.CategoryRepository;
import com.majillo.backend.repository.ColorRepository;
import com.majillo.backend.repository.InventoryMovementRepository;
import com.majillo.backend.repository.InventoryStockRepository;
import com.majillo.backend.repository.ProductRepository;
import com.majillo.backend.repository.ProductVariantRepository;
import com.majillo.backend.repository.SizeRepository;
import com.majillo.backend.repository.SupplierOfferRepository;
import com.majillo.backend.repository.SupplierRepository;
import com.majillo.backend.repository.WarehouseRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Casos de uso de catálogo, ofertas e inventario. */
@Service
public class CatalogService {
  private final CategoryRepository categories;
  private final BrandRepository brands;
  private final SizeRepository sizes;
  private final ColorRepository colors;
  private final ProductRepository products;
  private final ProductVariantRepository variants;
  private final SupplierOfferRepository offers;
  private final WarehouseRepository warehouses;
  private final InventoryStockRepository stock;
  private final InventoryMovementRepository movements;
  private final SupplierRepository suppliers;

  public CatalogService(
      CategoryRepository c,
      BrandRepository b,
      SizeRepository s,
      ColorRepository co,
      ProductRepository p,
      ProductVariantRepository v,
      SupplierOfferRepository o,
      WarehouseRepository w,
      InventoryStockRepository st,
      InventoryMovementRepository m,
      SupplierRepository su) {
    categories = c;
    brands = b;
    sizes = s;
    colors = co;
    products = p;
    variants = v;
    offers = o;
    warehouses = w;
    stock = st;
    movements = m;
    suppliers = su;
  }

  @Transactional
  public Category category(String n) {
    return categories.save(new Category(required(n, "name")));
  }

  @Transactional(readOnly = true)
  public List<Category> categories() {
    return categories.findAllByOrderByNameAsc();
  }

  @Transactional
  public Brand brand(String n) {
    return brands.save(new Brand(required(n, "name")));
  }

  @Transactional(readOnly = true)
  public List<Brand> brands() {
    return brands.findAllByOrderByNameAsc();
  }

  @Transactional
  public Size size(String c, String n) {
    return sizes.save(new Size(required(c, "code"), required(n, "name")));
  }

  @Transactional(readOnly = true)
  public List<Size> sizes() {
    return sizes.findAllByOrderByCodeAsc();
  }

  @Transactional
  public Color color(String c, String n, String h) {
    return colors.save(new Color(required(c, "code"), required(n, "name"), h));
  }

  @Transactional(readOnly = true)
  public List<Color> colors() {
    return colors.findAllByOrderByCodeAsc();
  }

  @Transactional
  public Product product(
      String n,
      String r,
      String d,
      UUID c,
      UUID b,
      UUID supplierId,
      UUID defaultWarehouseId,
      BigDecimal costWithoutTax,
      BigDecimal basePrice,
      BigDecimal taxRate,
      int minimumStock,
      String notes) {
    return products.save(
        new Product(
            required(n, "name"),
            r,
            d,
            c == null ? null : find(categories, c),
            b == null ? null : find(brands, b),
            supplierId == null ? null : find(suppliers, supplierId),
            find(warehouses, defaultWarehouseId),
            costWithoutTax,
            basePrice,
            taxRate,
            minimumStock,
            notes));
  }

  @Transactional
  public Product updateProduct(
      UUID id,
      String n,
      String r,
      String d,
      UUID c,
      UUID b,
      UUID supplierId,
      UUID defaultWarehouseId,
      BigDecimal costWithoutTax,
      BigDecimal basePrice,
      BigDecimal taxRate,
      int minimumStock,
      String notes) {
    Product product = find(products, id);
    product.update(
        required(n, "name"),
        r,
        d,
        c == null ? null : find(categories, c),
        b == null ? null : find(brands, b),
        supplierId == null ? null : find(suppliers, supplierId),
        find(warehouses, defaultWarehouseId),
        costWithoutTax,
        basePrice,
        taxRate,
        minimumStock,
        notes);
    return products.save(product);
  }

  @Transactional
  public Product setProductActive(UUID id, boolean active) {
    Product product = find(products, id);
    product.setActive(active);
    return products.save(product);
  }

  @Transactional(readOnly = true)
  public List<Product> products() {
    return products.findAllByOrderByNameAsc();
  }

  @Transactional
  public ProductVariant variant(UUID p, UUID s, UUID c, String sku) {
    return variants.save(
        new ProductVariant(
            find(products, p),
            s == null ? null : find(sizes, s),
            c == null ? null : find(colors, c),
            required(sku, "sku")));
  }

  @Transactional(readOnly = true)
  public List<ProductVariant> variants(UUID p) {
    return variants.findAllByProductId(p);
  }

  @Transactional
  public SupplierOffer offer(
      UUID supplier, UUID variant, String sku, BigDecimal cost, String currency) {
    if (cost == null || cost.signum() < 0) throw bad("unitCost debe ser >= 0");
    return offers.save(
        new SupplierOffer(
            find(suppliers, supplier),
            find(variants, variant),
            required(sku, "supplierSku"),
            cost,
            currency));
  }

  @Transactional(readOnly = true)
  public List<SupplierOffer> offers(UUID v) {
    return offers.findAllByVariantId(v);
  }

  @Transactional
  public Warehouse warehouse(String n, String code, String address) {
    return warehouses.save(new Warehouse(required(n, "name"), required(code, "code"), address));
  }

  @Transactional(readOnly = true)
  public List<Warehouse> warehouses() {
    return warehouses.findAllByOrderByNameAsc();
  }

  @Transactional
  public InventoryStock adjust(UUID w, UUID v, int delta, String reason, String reference) {
    if (delta == 0 || reason == null || reason.isBlank())
      throw bad("delta distinto de cero y reason obligatorio");
    Warehouse wh = find(warehouses, w);
    ProductVariant pv = find(variants, v);
    InventoryStock current =
        stock.findByWarehouseIdAndVariantId(w, v).orElseGet(() -> new InventoryStock(wh, pv, 0));
    try {
      current.adjust(delta);
    } catch (IllegalArgumentException e) {
      throw bad(e.getMessage());
    }
    InventoryStock saved = stock.save(current);
    movements.save(new InventoryMovement(wh, pv, delta, reason.trim(), reference));
    return saved;
  }

  @Transactional(readOnly = true)
  public List<InventoryMovement> movements(UUID w, UUID v) {
    return movements.findAllByWarehouseIdAndVariantIdOrderByCreatedAtDesc(w, v);
  }

  @Transactional(readOnly = true)
  public InventoryStock currentStock(UUID w, UUID v) {
    return stock
        .findByWarehouseIdAndVariantId(w, v)
        .orElseGet(() -> new InventoryStock(find(warehouses, w), find(variants, v), 0));
  }

  private String required(String s, String f) {
    if (s == null || s.isBlank()) throw bad(f + " es obligatorio");
    return s.trim();
  }

  private ResponseStatusException bad(String m) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, m);
  }

  private <T> T find(org.springframework.data.jpa.repository.JpaRepository<T, UUID> r, UUID id) {
    return r.findById(id)
        .orElseThrow(
            () ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso no encontrado: " + id));
  }
}
