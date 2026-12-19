-- ============================================================
-- CareFlow ERP - Product Management Schema
-- Step 3.6.3 - PostgreSQL DDL
-- ============================================================

CREATE SCHEMA IF NOT EXISTS product_mgmt;
SET search_path TO product_mgmt, public;

-- product_categories
CREATE TABLE product_categories (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_code VARCHAR(30)  NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    description   VARCHAR(255),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_product_categories_code UNIQUE (category_code)
);

-- units_of_measure
CREATE TABLE units_of_measure (
    id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    uom_code  VARCHAR(10)  NOT NULL,
    uom_name  VARCHAR(50)  NOT NULL,
    is_active BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_uom_code UNIQUE (uom_code)
);

-- products
CREATE TABLE products (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_code   VARCHAR(20)   NOT NULL,
    product_name   VARCHAR(200)  NOT NULL,
    category_id    BIGINT        NOT NULL,
    uom_id         BIGINT        NOT NULL,
    currency_id    BIGINT        NOT NULL,
    sku            VARCHAR(50),
    manufacturer   VARCHAR(150),
    brand          VARCHAR(100),
    hsn_code       VARCHAR(20),
    description    VARCHAR(500),
    list_price     NUMERIC(15,2) NOT NULL DEFAULT 0,
    cost_price     NUMERIC(15,2) NOT NULL DEFAULT 0,
    tax_percentage NUMERIC(5,2)  NOT NULL DEFAULT 0,
    product_status VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by     BIGINT,

    CONSTRAINT uq_products_code UNIQUE (product_code),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES product_categories (id) ON DELETE RESTRICT,
    CONSTRAINT fk_products_uom
        FOREIGN KEY (uom_id) REFERENCES units_of_measure (id) ON DELETE RESTRICT,
    CONSTRAINT fk_products_currency
        FOREIGN KEY (currency_id) REFERENCES customer_mgmt.currencies (id) ON DELETE RESTRICT,
    CONSTRAINT chk_products_status
        CHECK (product_status IN ('ACTIVE', 'INACTIVE', 'DISCONTINUED')),
    CONSTRAINT chk_products_prices CHECK (list_price >= 0 AND cost_price >= 0),
    CONSTRAINT chk_products_tax CHECK (tax_percentage >= 0 AND tax_percentage <= 100)
);

CREATE INDEX idx_products_name     ON products (product_name);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_status   ON products (product_status);
CREATE INDEX idx_products_sku      ON products (sku);

-- Sequence + function for PROD-100001
CREATE SEQUENCE product_number_seq START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_product_number()
RETURNS VARCHAR(20)
LANGUAGE plpgsql
AS $$
DECLARE
    next_val BIGINT;
BEGIN
    next_val := nextval('product_mgmt.product_number_seq');
    RETURN 'PROD-' || next_val::TEXT;
END;
$$;