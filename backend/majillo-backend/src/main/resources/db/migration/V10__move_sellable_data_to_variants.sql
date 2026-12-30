ALTER TABLE product_variants
    ADD COLUMN IF NOT EXISTS sale_price NUMERIC(12, 2),
    ADD COLUMN IF NOT EXISTS tax_rate NUMERIC(5, 2) NOT NULL DEFAULT 21.00,
    ADD COLUMN IF NOT EXISTS supplier_id UUID REFERENCES suppliers(id) ON DELETE RESTRICT,
    ADD COLUMN IF NOT EXISTS default_warehouse_id UUID REFERENCES warehouses(id) ON DELETE RESTRICT,
    ADD COLUMN IF NOT EXISTS active BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE product_variants
    ADD CONSTRAINT chk_product_variants_sale_price_non_negative
    CHECK (sale_price IS NULL OR sale_price >= 0);

ALTER TABLE product_variants
    ADD CONSTRAINT chk_product_variants_tax_rate_valid
    CHECK (tax_rate >= 0 AND tax_rate <= 100);

ALTER TABLE product_images
    ADD COLUMN IF NOT EXISTS color_id UUID REFERENCES product_colors(id) ON DELETE RESTRICT;

CREATE INDEX IF NOT EXISTS idx_product_variants_supplier
    ON product_variants(supplier_id);

CREATE INDEX IF NOT EXISTS idx_product_images_product_color
    ON product_images(product_id, color_id, sort_order);
