ALTER TABLE products
    ADD COLUMN IF NOT EXISTS base_price NUMERIC(12, 2);

ALTER TABLE products
    ADD CONSTRAINT chk_products_base_price_non_negative
    CHECK (base_price IS NULL OR base_price >= 0);
