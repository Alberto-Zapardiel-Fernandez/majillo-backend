CREATE TABLE IF NOT EXISTS customer_returns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id UUID NOT NULL REFERENCES orders(id),
    invoice_id UUID REFERENCES invoices(id),
    warehouse_id UUID NOT NULL REFERENCES warehouses(id),
    status VARCHAR(30) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    reference VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS customer_return_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    return_id UUID NOT NULL REFERENCES customer_returns(id) ON DELETE CASCADE,
    order_item_id UUID NOT NULL REFERENCES order_items(id),
    quantity INTEGER NOT NULL,
    restock BOOLEAN NOT NULL DEFAULT FALSE,
    stock_adjusted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT chk_customer_return_items_quantity CHECK (quantity > 0)
);

CREATE INDEX IF NOT EXISTS idx_customer_returns_order_id ON customer_returns(order_id);
CREATE INDEX IF NOT EXISTS idx_customer_return_items_return_id ON customer_return_items(return_id);
