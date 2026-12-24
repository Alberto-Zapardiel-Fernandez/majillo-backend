-- Catálogo reutilizable, ofertas por proveedor e inventario auditable.
-- Todas las sentencias son aditivas para conservar V1/V2 y sus datos.
CREATE TABLE IF NOT EXISTS supplier_offers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID NOT NULL REFERENCES suppliers(id) ON DELETE RESTRICT,
    variant_id UUID NOT NULL REFERENCES product_variants(id) ON DELETE CASCADE,
    supplier_sku VARCHAR(100) NOT NULL,
    unit_cost NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_supplier_offer_supplier_sku UNIQUE (supplier_id, supplier_sku),
    CONSTRAINT uq_supplier_offer_variant_supplier UNIQUE (variant_id, supplier_id),
    CONSTRAINT chk_supplier_offer_cost_non_negative CHECK (unit_cost >= 0)
);

CREATE TABLE IF NOT EXISTS warehouses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    code VARCHAR(30) NOT NULL UNIQUE,
    address TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_warehouses_name_not_blank CHECK (length(trim(name)) > 0)
);

CREATE TABLE IF NOT EXISTS inventory_stock (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    variant_id UUID NOT NULL REFERENCES product_variants(id) ON DELETE RESTRICT,
    quantity INTEGER NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_inventory_stock_warehouse_variant UNIQUE (warehouse_id, variant_id),
    CONSTRAINT chk_inventory_stock_quantity_non_negative CHECK (quantity >= 0)
);

CREATE TABLE IF NOT EXISTS inventory_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id) ON DELETE RESTRICT,
    variant_id UUID NOT NULL REFERENCES product_variants(id) ON DELETE RESTRICT,
    quantity_delta INTEGER NOT NULL,
    reason VARCHAR(100) NOT NULL,
    reference VARCHAR(150),
    created_by UUID REFERENCES app_users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_inventory_movement_delta_nonzero CHECK (quantity_delta <> 0),
    CONSTRAINT chk_inventory_movement_reason_not_blank CHECK (length(trim(reason)) > 0)
);

CREATE INDEX IF NOT EXISTS idx_supplier_offers_variant ON supplier_offers(variant_id);
CREATE INDEX IF NOT EXISTS idx_inventory_movements_lookup ON inventory_movements(warehouse_id, variant_id, created_at);
