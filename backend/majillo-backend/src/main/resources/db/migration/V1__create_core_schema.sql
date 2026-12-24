CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE app_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_app_users_email UNIQUE (email),
    CONSTRAINT chk_app_users_email_not_blank CHECK (length(trim(email)) > 0),
    CONSTRAINT chk_app_users_password_hash_not_blank CHECK (length(trim(password_hash)) > 0)
);

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT uq_roles_code UNIQUE (code)
);

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL,
    name VARCHAR(150) NOT NULL,
    CONSTRAINT uq_permissions_code UNIQUE (code)
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE company_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    legal_name VARCHAR(200) NOT NULL,
    trade_name VARCHAR(200) NOT NULL,
    tax_identifier VARCHAR(30),
    email VARCHAR(320),
    phone VARCHAR(50),
    website VARCHAR(500),
    address TEXT,
    logo_path VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_company_settings_singleton CHECK (id = '00000000-0000-0000-0000-000000000001')
);

CREATE TABLE clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(200) NOT NULL,
    company_name VARCHAR(200),
    tax_identifier VARCHAR(30),
    phone VARCHAR(50),
    email VARCHAR(320),
    address TEXT,
    notes TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_clients_name_not_blank CHECK (length(trim(name)) > 0)
);

CREATE TABLE suppliers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(200) NOT NULL,
    tax_identifier VARCHAR(30),
    phone VARCHAR(50),
    email VARCHAR(320),
    website VARCHAR(500),
    notes TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_suppliers_name_not_blank CHECK (length(trim(name)) > 0)
);

CREATE TABLE product_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_product_categories_name UNIQUE (name)
);

CREATE TABLE brands (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_brands_name UNIQUE (name)
);

CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID REFERENCES product_categories(id) ON DELETE RESTRICT,
    brand_id UUID REFERENCES brands(id) ON DELETE RESTRICT,
    supplier_id UUID REFERENCES suppliers(id) ON DELETE RESTRICT,
    name VARCHAR(200) NOT NULL,
    reference VARCHAR(100),
    description TEXT,
    cost_without_tax NUMERIC(12, 2) NOT NULL DEFAULT 0,
    tax_rate NUMERIC(5, 2) NOT NULL DEFAULT 21.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    minimum_stock INTEGER NOT NULL DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_products_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT chk_products_cost_non_negative CHECK (cost_without_tax >= 0),
    CONSTRAINT chk_products_tax_rate_valid CHECK (tax_rate >= 0 AND tax_rate <= 100),
    CONSTRAINT chk_products_minimum_stock_non_negative CHECK (minimum_stock >= 0)
);

CREATE TABLE product_sizes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL,
    CONSTRAINT uq_product_sizes_code UNIQUE (code)
);

CREATE TABLE product_colors (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL,
    hex_code CHAR(7),
    CONSTRAINT uq_product_colors_code UNIQUE (code),
    CONSTRAINT chk_product_colors_hex_code CHECK (hex_code IS NULL OR hex_code ~ '^#[0-9A-Fa-f]{6}$')
);

CREATE TABLE product_variants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    size_id UUID REFERENCES product_sizes(id) ON DELETE RESTRICT,
    color_id UUID REFERENCES product_colors(id) ON DELETE RESTRICT,
    sku VARCHAR(100),
    stock_minimum INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_product_variants_sku UNIQUE (sku),
    CONSTRAINT uq_product_variants_combination UNIQUE (product_id, size_id, color_id),
    CONSTRAINT chk_product_variants_stock_minimum_non_negative CHECK (stock_minimum >= 0)
);

CREATE TABLE tax_rates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    percentage NUMERIC(5, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    valid_from DATE NOT NULL,
    valid_until DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_tax_rates_percentage_valid CHECK (percentage >= 0 AND percentage <= 100),
    CONSTRAINT chk_tax_rates_dates_valid CHECK (valid_until IS NULL OR valid_until >= valid_from)
);

CREATE TABLE cost_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL,
    name VARCHAR(150) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    unit VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_cost_rules_code UNIQUE (code),
    CONSTRAINT chk_cost_rules_amount_non_negative CHECK (amount >= 0),
    CONSTRAINT chk_cost_rules_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT chk_cost_rules_unit_not_blank CHECK (length(trim(unit)) > 0)
);

CREATE INDEX idx_clients_name ON clients (name);
CREATE INDEX idx_clients_email ON clients (email);
CREATE INDEX idx_products_name ON products (name);
CREATE INDEX idx_products_reference ON products (reference);
CREATE INDEX idx_product_variants_product_id ON product_variants (product_id);
CREATE INDEX idx_tax_rates_active ON tax_rates (active);
CREATE INDEX idx_cost_rules_active ON cost_rules (active);

INSERT INTO roles (code, name) VALUES
    ('ADMIN', 'Administrador'),
    ('USER', 'Usuario');

INSERT INTO tax_rates (name, percentage, valid_from)
VALUES ('IVA general', 21.00, CURRENT_DATE);

INSERT INTO cost_rules (code, name, amount, unit) VALUES
    ('DTF_LINEAR_METER', 'Coste DTF por metro lineal', 0, 'METRO_LINEAL'),
    ('DTF_SHEET', 'Coste del pliego DTF', 0, 'PLIEGO'),
    ('CHEST_BADGE', 'Coste de escudo de pecho', 0, 'UNIDAD'),
    ('BACK_NUMBER', 'Coste de dorsal', 0, 'UNIDAD'),
    ('NAME', 'Coste de nombre', 0, 'UNIDAD'),
    ('SPONSOR', 'Coste de patrocinador', 0, 'UNIDAD'),
    ('PRINTING', 'Coste de impresión', 0, 'UNIDAD'),
    ('PACKAGING', 'Coste de embalaje', 0, 'UNIDAD'),
    ('TRANSPORT', 'Coste de transporte', 0, 'PEDIDO'),
    ('WASTE', 'Coste de merma', 0, 'PORCENTAJE');
