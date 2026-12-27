package com.majillo.backend.service;

import com.majillo.backend.entity.Brand;
import com.majillo.backend.entity.Category;
import com.majillo.backend.entity.Product;
import com.majillo.backend.entity.Warehouse;
import com.majillo.backend.repository.BrandRepository;
import com.majillo.backend.repository.CategoryRepository;
import com.majillo.backend.repository.ProductRepository;
import com.majillo.backend.repository.WarehouseRepository;
import com.majillo.backend.entity.Supplier;
import com.majillo.backend.repository.SupplierRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Importa productos desde una plantilla XLSX validando las referencias maestras existentes. */
@Service
public class ProductImportService {
  private static final List<String> REQUIRED_HEADERS =
      List.of("name", "defaultWarehouse", "reference", "description", "category", "brand",
          "supplier", "costWithoutTax", "basePrice", "taxRate", "minimumStock", "notes");
  private static final List<String> DISPLAY_HEADERS =
      List.of("nombre", "almacenPorDefecto", "referencia", "descripcion", "categoria", "marca",
          "proveedor", "costeSinIva", "precioBase", "tipoIva", "stockMinimo", "notas");
  private static final Map<String, String> HEADER_ALIASES = createHeaderAliases();

  private final ProductRepository products;
  private final CategoryRepository categories;
  private final BrandRepository brands;
  private final SupplierRepository suppliers;
  private final WarehouseRepository warehouses;

  public ProductImportService(
      ProductRepository products,
      CategoryRepository categories,
      BrandRepository brands,
      SupplierRepository suppliers,
      WarehouseRepository warehouses) {
    this.products = products;
    this.categories = categories;
    this.brands = brands;
    this.suppliers = suppliers;
    this.warehouses = warehouses;
  }

  /**
   * Importa todas las filas válidas del libro. Si alguna fila falla, no se persiste ninguna.
   *
   * @param file libro XLSX con la plantilla de productos
   * @return número de productos creados
   */
  @Transactional
  public int importProducts(MultipartFile file) {
    if (file == null || file.isEmpty() || !isXlsx(file.getOriginalFilename())) {
      throw bad("Debes seleccionar un archivo .xlsx no vacío");
    }

    try (InputStream input = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(input)) {
      Sheet sheet = workbook.getSheetAt(0);
      if (sheet.getPhysicalNumberOfRows() < 2) {
        throw bad("El Excel debe incluir cabecera y al menos una fila");
      }

      Map<String, Integer> headers = readHeaders(sheet.getRow(0));
      List<String> errors = new ArrayList<>();
      List<Product> imported = new ArrayList<>();
      DataFormatter formatter = new DataFormatter();

      for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
        Row row = sheet.getRow(rowIndex);
        if (row == null || isBlank(row, headers.get("name"), formatter)) {
          continue;
        }
        try {
          imported.add(toProduct(row, headers, formatter));
        } catch (ResponseStatusException exception) {
          errors.add("Fila " + (rowIndex + 1) + ": " + exception.getReason());
        }
      }

      if (!errors.isEmpty()) {
        throw bad("Importación cancelada: " + String.join(" | ", errors));
      }
      products.saveAll(imported);
      return imported.size();
    } catch (IOException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer el Excel", exception);
    }
  }

  /** Genera la plantilla oficial para cargas masivas de productos. */
  public byte[] createTemplate() {
    try (Workbook workbook = new XSSFWorkbook();
        ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      Sheet sheet = workbook.createSheet("Productos");
      Row headers = sheet.createRow(0);
      for (int index = 0; index < DISPLAY_HEADERS.size(); index++) {
        headers.createCell(index).setCellValue(DISPLAY_HEADERS.get(index));
      }
      Row example = sheet.createRow(1);
      example.createCell(0).setCellValue("Camiseta ejemplo");
      example.createCell(1).setCellValue("Casa");
      example.createCell(2).setCellValue("CAM-EJ-001");
      example.createCell(3).setCellValue("Descripción opcional");
      example.createCell(4).setCellValue("Camisetas");
      example.createCell(5).setCellValue("Marca ejemplo");
      example.createCell(6).setCellValue("Proveedor ejemplo");
      example.createCell(7).setCellValue(5.0);
      example.createCell(8).setCellValue(12.0);
      example.createCell(9).setCellValue(21.0);
      example.createCell(10).setCellValue(0);
      example.createCell(11).setCellValue("Notas internas opcionales");
      for (int index = 0; index < REQUIRED_HEADERS.size(); index++) {
        sheet.autoSizeColumn(index);
      }
      Sheet instructions = workbook.createSheet("Instrucciones");
      String[][] descriptions = {
          {"Columna", "Descripción"},
          {"nombre", "Nombre visible del producto. Obligatorio."},
          {"almacenPorDefecto", "Almacén propio donde se guardará inicialmente. Obligatorio."},
          {"referencia", "Referencia interna o código del producto."},
          {"descripcion", "Descripción comercial del producto."},
          {"categoria", "Nombre exacto de una categoría existente."},
          {"marca", "Nombre exacto de una marca existente."},
          {"proveedor", "Nombre exacto de un proveedor existente."},
          {"costeSinIva", "Coste de compra sin IVA. Usa números positivos."},
          {"precioBase", "Precio base de venta sin aplicar descuentos."},
          {"tipoIva", "Porcentaje de IVA, normalmente 21."},
          {"stockMinimo", "Cantidad mínima de aviso de stock."},
          {"notas", "Notas internas no visibles para clientes."}
      };
      for (int rowIndex = 0; rowIndex < descriptions.length; rowIndex++) {
        Row row = instructions.createRow(rowIndex);
        row.createCell(0).setCellValue(descriptions[rowIndex][0]);
        row.createCell(1).setCellValue(descriptions[rowIndex][1]);
      }
      instructions.autoSizeColumn(0);
      instructions.autoSizeColumn(1);
      workbook.write(output);
      return output.toByteArray();
    } catch (IOException exception) {
      throw new IllegalStateException("No se pudo generar la plantilla de productos", exception);
    }
  }

  private Product toProduct(Row row, Map<String, Integer> headers, DataFormatter formatter) {
    String name = required(value(row, headers, "name", formatter), "name");
    Warehouse warehouse =
        findByName(warehouses.findAll(), value(row, headers, "defaultWarehouse", formatter), "almacén");
    Category category =
        optionalByName(categories.findAll(), value(row, headers, "category", formatter), "categoría");
    Brand brand =
        optionalByName(brands.findAll(), value(row, headers, "brand", formatter), "marca");
    Supplier supplier =
        optionalByName(suppliers.findAll(), value(row, headers, "supplier", formatter), "proveedor");

    return new Product(
        name,
        blankToNull(value(row, headers, "reference", formatter)),
        blankToNull(value(row, headers, "description", formatter)),
        category,
        brand,
        supplier,
        warehouse,
        decimal(value(row, headers, "costWithoutTax", formatter), "costWithoutTax", BigDecimal.ZERO),
        optionalDecimal(value(row, headers, "basePrice", formatter), "basePrice"),
        decimal(value(row, headers, "taxRate", formatter), "taxRate", BigDecimal.valueOf(21)),
        integer(value(row, headers, "minimumStock", formatter), "minimumStock"),
        blankToNull(value(row, headers, "notes", formatter)));
  }

  private Map<String, Integer> readHeaders(Row row) {
    Map<String, Integer> headers = new HashMap<>();
    for (int index = 0; index < row.getLastCellNum(); index++) {
      String header = row.getCell(index) == null ? "" : row.getCell(index).getStringCellValue();
      String canonicalHeader = HEADER_ALIASES.get(normalizeHeader(header));
      if (canonicalHeader != null) {
        headers.put(canonicalHeader, index);
      }
    }
    List<String> missing = REQUIRED_HEADERS.stream().filter(header -> !headers.containsKey(header)).toList();
    if (!missing.isEmpty()) {
      throw bad("Faltan columnas obligatorias: " + String.join(", ", missing));
    }

    return headers;
  }

  private static Map<String, String> createHeaderAliases() {
    Map<String, String> aliases = new HashMap<>();
    for (int index = 0; index < REQUIRED_HEADERS.size(); index++) {
      aliases.put(normalizeHeader(REQUIRED_HEADERS.get(index)), REQUIRED_HEADERS.get(index));
      aliases.put(normalizeHeader(DISPLAY_HEADERS.get(index)), REQUIRED_HEADERS.get(index));
    }
    return Map.copyOf(aliases);
  }

  private static String normalizeHeader(String header) {
    return header == null
        ? ""
        : header.trim().toLowerCase(Locale.ROOT).replace(" ", "").replace("_", "");
  }

  private String value(Row row, Map<String, Integer> headers, String header, DataFormatter formatter) {
    return formatter.formatCellValue(row.getCell(headers.get(header))).trim();
  }

  private boolean isBlank(Row row, Integer column, DataFormatter formatter) {
    return column == null || row.getCell(column) == null || formatter.formatCellValue(row.getCell(column)).isBlank();
  }

  private String required(String value, String field) {
    if (value == null || value.isBlank()) {
      throw bad(field + " es obligatorio");
    }
    return value.trim();
  }

  private String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private BigDecimal optionalDecimal(String value, String field) {
    return value.isBlank() ? null : decimal(value, field, null);
  }

  private BigDecimal decimal(String value, String field, BigDecimal defaultValue) {
    if (value.isBlank()) {
      return defaultValue;
    }
    try {
      BigDecimal number = new BigDecimal(value.replace(',', '.'));
      if (number.signum() < 0) {
        throw bad(field + " no puede ser negativo");
      }
      return number;
    } catch (NumberFormatException exception) {
      throw bad(field + " debe ser numérico");
    }
  }

  private int integer(String value, String field) {
    if (value.isBlank()) {
      return 0;
    }
    try {
      int number = Integer.parseInt(value);
      if (number < 0) {
        throw bad(field + " no puede ser negativo");
      }
      return number;
    } catch (NumberFormatException exception) {
      throw bad(field + " debe ser un entero");
    }
  }

  private <T> T findByName(List<T> values, String name, String label) {
    String requiredName = required(name, label);
    return values.stream()
        .filter(value -> nameOf(value).equalsIgnoreCase(requiredName))
        .findFirst()
        .orElseThrow(() -> bad(label + " no encontrado: " + requiredName));
  }

  private <T> T optionalByName(List<T> values, String name, String label) {
    return name.isBlank() ? null : findByName(values, name, label);
  }

  private String nameOf(Object value) {
    if (value instanceof Category category) return category.getName();
    if (value instanceof Brand brand) return brand.getName();
    if (value instanceof Supplier supplier) return supplier.getName();
    if (value instanceof Warehouse warehouse) return warehouse.getName();
    throw new IllegalArgumentException("Tipo no soportado");
  }

  private boolean isXlsx(String filename) {
    return filename != null && filename.toLowerCase(Locale.ROOT).endsWith(".xlsx");
  }

  private ResponseStatusException bad(String message) {
    return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
  }
}
