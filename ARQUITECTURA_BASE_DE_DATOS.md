# Arquitectura de la base de datos de Majillo

Documento de consulta del esquema PostgreSQL actual, sus relaciones y responsabilidades. La fuente ejecutable es Flyway.

## 1. Configuración y migraciones

| Elemento | Valor |
|---|---|
| Base de datos | PostgreSQL `majillo` |
| Esquema | `public` |
| ORM | Hibernate/JPA en modo validación |
| Migraciones | Flyway |
| Migraciones actuales | V1 core, V2 sesiones, V3 catálogo e inventario, V4 compras/comercio/facturación, V5 compatibilidad de colores, V6 compatibilidad de IVA |
| Claves | UUID |

Hibernate no crea ni modifica tablas. Toda modificación del esquema debe hacerse mediante una nueva migración Flyway.

## 2. Límites funcionales y relaciones

```text
app_users -> roles -> permissions
app_users -> refresh_sessions

product_categories -> products -> product_variants
brands -> products
product_sizes -> product_variants
product_colors -> product_variants
suppliers -> supplier_offers -> product_variants

warehouses -> inventory_stock -> product_variants
warehouses -> inventory_movements -> product_variants
warehouses -> stock_reservations -> product_variants

suppliers -> purchases -> purchase_items -> supplier_offers
clients -> quotes -> quote_items -> product_variants
clients -> orders -> order_items -> product_variants
orders -> stock_reservations
invoice_series -> invoices -> orders
tax_rates -> quotes
tax_rates -> orders
```

## 3. Tablas por módulo

### Seguridad

| Tabla | Responsabilidad |
|---|---|
| `app_users` | Usuarios internos del panel |
| `roles` | Roles funcionales |
| `permissions` | Permisos atómicos |
| `user_roles` | Relación usuario-rol |
| `role_permissions` | Relación rol-permiso |
| `refresh_sessions` | Hashes de refresh tokens revocables |

### Configuración y partners

| Tabla | Responsabilidad |
|---|---|
| `company_settings` | Configuración de Majillo |
| `clients` | Clientes |
| `suppliers` | Proveedores |
| `tax_rates` | Tipos de IVA configurables |

### Catálogo e inventario

| Tabla | Responsabilidad |
|---|---|
| `product_categories` | Categorías |
| `brands` | Marcas |
| `products` | Producto lógico |
| `product_sizes` | Tallas reutilizables |
| `product_colors` | Colores reutilizables |
| `product_variants` | Unidad vendible por SKU, talla y color |
| `supplier_offers` | Relación proveedor-variante, SKU y coste |
| `warehouses` | Almacenes |
| `inventory_stock` | Existencia física por almacén y variante |
| `inventory_movements` | Historial auditable de entradas y salidas |
| `stock_reservations` | Unidades apartadas para pedidos |

### Comercio y facturación

| Tabla | Responsabilidad |
|---|---|
| `purchases` / `purchase_items` | Compras y sus líneas |
| `quotes` / `quote_items` | Presupuestos y sus líneas |
| `orders` / `order_items` | Pedidos y sus líneas |
| `invoice_series` | Numeración por serie |
| `invoices` | Facturas base |

## 4. Reglas críticas de stock

```text
Compra RECEIVED
  -> movimiento PURCHASE positivo
  -> aumenta inventory_stock

Pedido CONFIRMED
  -> crea stock_reservations ACTIVE
  -> no reduce inventory_stock

Pedido FULFILLED
  -> movimiento DISPATCH negativo
  -> reduce inventory_stock
  -> cambia reservas a CONSUMED

Pedido CANCELLED
  -> cambia reservas ACTIVE a RELEASED
  -> no modifica stock físico
```

El stock físico nunca puede ser negativo. Las operaciones de stock se ejecutan dentro de transacciones y el repositorio bloquea la fila de stock para evitar actualizaciones concurrentes inconsistentes.

## 5. Índices y restricciones relevantes

- SKU de variante único.
- Una oferta por proveedor y variante.
- Una existencia por almacén y variante.
- Cantidades de compras, líneas y reservas positivas.
- Movimientos con delta distinto de cero.
- Stock físico no negativo.
- Numeración única por serie de factura.
- Claves foráneas con borrado restrictivo en stock y proveedores.

## 6. Datos sensibles

| Datos | Tablas | Clasificación | Controles |
|---|---|---|---|
| Contraseñas | `app_users` | Credencial | Argon2id |
| Refresh tokens | `refresh_sessions` | Credencial de sesión | Hash y cookie HttpOnly |
| Nombre, email, teléfono y dirección | `clients`, `suppliers`, `company_settings` | PII | API autenticada; sin cifrado de campo |
| Tarjetas bancarias | Ninguna | PCI | No se almacenan |

Para producción quedan pendientes cifrado en reposo del servicio, copias de seguridad y auditoría de accesos.

## 7. Consultas para DBeaver

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

```sql
SELECT
    tc.table_name,
    kcu.column_name,
    ccu.table_name AS referenced_table,
    ccu.column_name AS referenced_column
FROM information_schema.table_constraints AS tc
JOIN information_schema.key_column_usage AS kcu
  ON tc.constraint_name = kcu.constraint_name
 AND tc.table_schema = kcu.table_schema
JOIN information_schema.constraint_column_usage AS ccu
  ON ccu.constraint_name = tc.constraint_name
 AND ccu.table_schema = tc.table_schema
WHERE tc.constraint_type = 'FOREIGN KEY'
  AND tc.table_schema = 'public'
ORDER BY tc.table_name, kcu.column_name;
```
