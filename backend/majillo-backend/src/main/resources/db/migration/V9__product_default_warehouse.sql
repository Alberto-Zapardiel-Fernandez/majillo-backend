ALTER TABLE products
    ADD COLUMN IF NOT EXISTS default_warehouse_id UUID REFERENCES warehouses(id) ON DELETE RESTRICT;
