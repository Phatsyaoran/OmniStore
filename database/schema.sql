-- ============================================================================
-- OmniStore - Multi-Purpose Customizable E-Commerce Platform (Round 2)
-- PostgreSQL Schema (Compatible with Neon.tech & Local PostgreSQL 15+)
-- ============================================================================

-- 1. Store Configuration Table
CREATE TABLE IF NOT EXISTS store_configs (
    id              BIGSERIAL PRIMARY KEY,
    config_key      VARCHAR(64)  NOT NULL UNIQUE DEFAULT 'default',
    shop_name       VARCHAR(160) NOT NULL,
    slogan          VARCHAR(255),
    logo_url        TEXT,
    active_preset   VARCHAR(32)  NOT NULL DEFAULT 'FASHION',
    theme_config    JSONB        NOT NULL DEFAULT '{}'::jsonb,
    hero_banners    JSONB        NOT NULL DEFAULT '[]'::jsonb,
    contact_info    JSONB        NOT NULL DEFAULT '{}'::jsonb,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- 2. Categories Table (with dynamic attribute_schema JSONB per category)
CREATE TABLE IF NOT EXISTS categories (
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR(120) NOT NULL,
    slug              VARCHAR(140) NOT NULL UNIQUE,
    description       TEXT,
    icon              VARCHAR(64),
    display_order     INTEGER      NOT NULL DEFAULT 0,
    attribute_schema  JSONB        NOT NULL DEFAULT '[]'::jsonb,
    is_active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_categories_active_order
    ON categories (is_active, display_order);

-- 3. Products Table
CREATE TABLE IF NOT EXISTS products (
    id              BIGSERIAL PRIMARY KEY,
    category_id     BIGINT         NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    name            VARCHAR(200)   NOT NULL,
    slug            VARCHAR(220)   NOT NULL UNIQUE,
    description     TEXT,
    price           NUMERIC(15, 2) NOT NULL CHECK (price >= 0),
    original_price  NUMERIC(15, 2) CHECK (original_price IS NULL OR original_price >= 0),
    currency        VARCHAR(10)    NOT NULL DEFAULT 'VND',
    thumbnail_url   TEXT,
    gallery         JSONB          NOT NULL DEFAULT '[]'::jsonb,
    attributes      JSONB          NOT NULL DEFAULT '{}'::jsonb,
    stock_quantity  INTEGER        NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    is_featured     BOOLEAN        NOT NULL DEFAULT FALSE,
    is_active       BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_products_category_active
    ON products (category_id, is_active);

CREATE INDEX IF NOT EXISTS idx_products_featured
    ON products (is_featured) WHERE is_active = TRUE;

CREATE INDEX IF NOT EXISTS idx_products_attributes_gin
    ON products USING GIN (attributes jsonb_path_ops);

-- 4. Orders & Order Items Tables
CREATE TABLE IF NOT EXISTS orders (
    id                BIGSERIAL PRIMARY KEY,
    order_code        VARCHAR(40)    NOT NULL UNIQUE,
    customer_name     VARCHAR(160)   NOT NULL,
    customer_phone    VARCHAR(40)    NOT NULL,
    shipping_address  TEXT           NOT NULL,
    note              TEXT,
    status            VARCHAR(32)    NOT NULL DEFAULT 'PENDING',
    total_amount      NUMERIC(15, 2) NOT NULL CHECK (total_amount >= 0),
    currency          VARCHAR(10)    NOT NULL DEFAULT 'VND',
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders (status);

CREATE TABLE IF NOT EXISTS order_items (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT         NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id          BIGINT         REFERENCES products(id) ON DELETE SET NULL,
    product_name        VARCHAR(200)   NOT NULL,
    thumbnail_url       TEXT,
    unit_price          NUMERIC(15, 2) NOT NULL CHECK (unit_price >= 0),
    quantity            INTEGER        NOT NULL CHECK (quantity > 0),
    selected_attributes JSONB          NOT NULL DEFAULT '{}'::jsonb
);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items (order_id);

-- 5. Admin Users Table
CREATE TABLE IF NOT EXISTS admin_users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(120) NOT NULL,
    role          VARCHAR(32)  NOT NULL DEFAULT 'ADMIN',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
