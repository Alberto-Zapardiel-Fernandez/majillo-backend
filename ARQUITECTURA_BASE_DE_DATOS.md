# Arquitectura de la base de datos de Majillo

Documento de consulta rápida sobre el esquema PostgreSQL actual, sus relaciones y la responsabilidad de cada tabla. La fuente ejecutable del esquema son las migraciones Flyway:

- `backend/majillo-backend/src/main/resources/db/migration/V1__create_core_schema.sql`
- `backend/majillo-backend/src/main/resources/db/migration/V2__create_auth_sessions.sql`

## 1. Resumen

La base de datos `majillo` usa PostgreSQL. Flyway crea y versiona el esquema; Hibernate únicamente valida que las entidades coincidan con la estructura existente. El modelo inicial está dividido en cuatro áreas:

| Área | Responsabilidad |
|---|---|
| Seguridad | Usuarios internos, roles, permisos y sesiones de refresh token |
| Configuración | Datos de empresa, impuestos y reglas de costes |
| Catálogo | Productos, marcas, categorías, proveedores, tallas, colores y variantes |
| Relación comercial | Clientes |

## 2. Diagrama de relaciones

<!-- mermaid-checked: every attribute is `<type> <name> [<key>] ["<description>"]` with at most one of PK/FK/UK, no \n in descriptions, no {} in descriptions, every relationship label is double-quoted -->
~~~mermaid
erDiagram
    APP_USERS ||--o{ USER_ROLES : "has"
    ROLES ||--o{ USER_ROLES : "assigned through"
    ROLES ||--o{ ROLE_PERMISSIONS : "grants"
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : "included through"
    APP_USERS ||--o{ REFRESH_SESSIONS : "owns"
    PRODUCT_CATEGORIES ||--o{ PRODUCTS : "groups"
    BRANDS ||--o{ PRODUCTS : "identifies"
    SUPPLIERS ||--o{ PRODUCTS : "supplies"
    PRODUCTS ||--o{ PRODUCT_VARIANTS : "has"
    PRODUCT_SIZES ||--o{ PRODUCT_VARIANTS : "sizes"
    PRODUCT_COLORS ||--o{ PRODUCT_VARIANTS : "colors"
    APP_USERS {
        uuid id PK
        string email UK
        string passwordHash
        boolean active
    }
    ROLES {
        uuid id PK
        string code UK
        string name
    }
    PERMISSIONS {
        uuid id PK
        string code UK
        string name
    }
    USER_ROLES {
        uuid userId PK "also FK to APP_USERS"
        uuid roleId PK "also FK to ROLES"
    }
    ROLE_PERMISSIONS {
        uuid roleId PK "also FK to ROLES"
        uuid permissionId PK "also FK to PERMISSIONS"
    }
    REFRESH_SESSIONS {
        uuid id PK
        uuid userId FK
        string tokenHash UK
        datetime expiresAt
    }
    COMPANY_SETTINGS {
        uuid id PK
        string legalName
        string taxIdentifier
        string email
    }
    CLIENTS {
        uuid id PK
        string name
        string email
        boolean active
    }
    SUPPLIERS {
        uuid id PK
        string name
        string email
        boolean active
    }
    PRODUCT_CATEGORIES {
        uuid id PK
        string name UK
        boolean active
    }
    BRANDS {
        uuid id PK
        string name UK
        boolean active
    }
    PRODUCTS {
        uuid id PK
        uuid categoryId FK
        uuid brandId FK
        uuid supplierId FK
        string name
        decimal costWithoutTax
        decimal taxRate
    }
    PRODUCT_SIZES {
        uuid id PK
        string code UK
        string name
    }
    PRODUCT_COLORS {
        uuid id PK
        string code UK
        string hexCode
    }
    PRODUCT_VARIANTS {
        uuid id PK
        uuid productId FK
        uuid sizeId FK
        uuid colorId FK
        string sku UK
        integer stockMinimum
    }
    TAX_RATES {
        uuid id PK
        string name
        decimal percentage
        date validFrom
    }
    COST_RULES {
        uuid id PK
        string code UK
        decimal amount
        string unit
        boolean active
    }
~~~

`USER_ROLES` y `ROLE_PERMISSIONS` son tablas de unión con claves primarias compuestas. `COMPANY_SETTINGS` está preparada como singleton mediante una restricción que fija su identificador.

## 3. Descripción de las tablas

### Seguridad y acceso

| Tabla | Qué representa | Uso previsto |
|---|---|---|
| `app_users` | Usuarios internos del panel administrativo | Administradores y futuros usuarios del equipo |
| `roles` | Roles funcionales | Por ejemplo, `ADMIN` y `USER` |
| `permissions` | Permisos atómicos | Preparados para autorización granular futura |
| `user_roles` | Relación usuario-rol | Un usuario puede tener varios roles |
| `role_permissions` | Relación rol-permiso | Un rol puede agrupar varios permisos |
| `refresh_sessions` | Sesiones persistentes de refresh token | Guarda únicamente el hash del token, nunca el token original |

Las contraseñas se almacenan mediante Argon2id y los refresh tokens mediante SHA-256. Los access tokens JWT no se persisten en la base de datos.

### Configuración y fiscalidad

| Tabla | Qué representa | Uso previsto |
|---|---|---|
| `company_settings` | Configuración de la empresa Majillo | Razón social, nombre comercial, datos fiscales y contacto |
| `tax_rates` | Historial de tipos de IVA | Permite mantener el 21 % inicial y cambiarlo sin modificar código |
| `cost_rules` | Costes configurables de producción y operación | DTF, impresión, embalaje, transporte, merma y conceptos similares |

El margen comercial no está fijado en estas tablas: debe calcularse por presupuesto, pedido o cliente según las reglas de negocio que se implementen posteriormente.

### Catálogo

| Tabla | Qué representa | Uso previsto |
|---|---|---|
| `product_categories` | Categorías de productos | Camisetas, sudaderas, accesorios, etc. |
| `brands` | Marcas de las prendas | Marca del proveedor o del producto |
| `suppliers` | Proveedores | Proveedores de prendas, materiales y servicios |
| `products` | Producto base | Define nombre, referencia, coste base e IVA |
| `product_sizes` | Tallas reutilizables | S, M, L, XL, etc. |
| `product_colors` | Colores reutilizables | Código interno, nombre y color hexadecimal |
| `product_variants` | Combinación vendible de producto, talla y color | SKU y mínimo de stock por variante |

Un producto puede tener varias variantes. La combinación `(product_id, size_id, color_id)` no puede repetirse y el SKU, cuando existe, es único.

### Relación comercial

| Tabla | Qué representa | Uso previsto |
|---|---|---|
| `clients` | Clientes de Majillo | Personas, clubes, empresas y otros compradores |

Los pedidos, presupuestos, pagos, facturas y movimientos de stock todavía no forman parte de estas primeras migraciones. Se añadirán mediante nuevas migraciones Flyway sin modificar destructivamente las tablas existentes.

## 4. Datos iniciales

La migración inicial inserta:

- Roles `ADMIN` y `USER`.
- Tipo de IVA general del 21 %.
- Reglas base de costes DTF, impresión, embalaje, transporte y merma.

El primer administrador no se inserta en una migración. Se crea mediante el bootstrap controlado de la aplicación usando configuración local.

## 5. Reglas de persistencia

- Flyway es la única fuente de cambios de esquema.
- Hibernate usa validación del esquema, no generación automática.
- Las claves principales son UUID.
- Las relaciones usan claves foráneas con restricciones explícitas.
- Las eliminaciones en cascada solo están previstas para relaciones de pertenencia clara, como variantes de producto y tablas de unión.
- El esquema usa índices iniciales para búsquedas por nombre, email, referencia, producto, IVA activo y reglas de coste activas.

## 6. Datos sensibles y controles

| Datos | Tablas | Clasificación | Controles actuales |
|---|---|---|---|
| Contraseñas | `app_users` | Credencial | Hash Argon2id; no se almacena texto plano |
| Tokens de sesión | `refresh_sessions` | Credencial de sesión | Hash SHA-256; token original solo en cookie HttpOnly |
| Nombre, email, teléfono y dirección | `clients`, `suppliers`, `company_settings` | PII | Protección mediante autenticación de aplicación; no hay cifrado de campo implementado |
| Datos de tarjeta bancaria | Ninguna | PCI | No se almacenan datos de tarjeta en esta fase |

Para producción se deberá añadir una política de copias de seguridad, cifrado en reposo del servicio PostgreSQL y auditoría de accesos al panel.

## 7. Consulta rápida en DBeaver

Conectarse a la base `majillo` y usar el esquema `public`.

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

Para inspeccionar claves foráneas:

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
