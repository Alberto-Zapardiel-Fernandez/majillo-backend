CREATE TABLE IF NOT EXISTS product_images (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    storage_path VARCHAR(500) NOT NULL UNIQUE,
    public_url VARCHAR(1000) NOT NULL,
    alt_text VARCHAR(300),
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    mime_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_product_image_sort_order_non_negative CHECK (sort_order >= 0),
    CONSTRAINT chk_product_image_file_size_positive CHECK (file_size > 0)
);

CREATE INDEX IF NOT EXISTS idx_product_images_product_order
    ON product_images(product_id, sort_order, created_at);

CREATE UNIQUE INDEX IF NOT EXISTS uq_product_images_primary
    ON product_images(product_id)
    WHERE is_primary = TRUE;
