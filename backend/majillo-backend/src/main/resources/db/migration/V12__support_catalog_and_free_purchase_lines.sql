ALTER TABLE purchase_items
    ALTER COLUMN offer_id DROP NOT NULL;

ALTER TABLE purchase_items
    ADD COLUMN IF NOT EXISTS variant_id UUID REFERENCES product_variants(id),
    ADD COLUMN IF NOT EXISTS description VARCHAR(255),
    ADD COLUMN IF NOT EXISTS supplier_sku VARCHAR(100),
    ADD COLUMN IF NOT EXISTS internal_use BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS create_product BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE purchase_items
    ADD CONSTRAINT chk_purchase_item_reference
    CHECK (offer_id IS NOT NULL OR variant_id IS NOT NULL OR description IS NOT NULL);
