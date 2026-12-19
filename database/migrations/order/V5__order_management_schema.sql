-- ============================================================
-- CareFlow ERP - Order Management Schema
-- Step 3.7.3 - PostgreSQL DDL
-- ============================================================

CREATE SCHEMA IF NOT EXISTS order_mgmt;
SET search_path TO order_mgmt, public;

CREATE TABLE orders (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_number            VARCHAR(20)   NOT NULL,
    customer_id             BIGINT        NOT NULL,
    customer_name           VARCHAR(200)  NOT NULL,
    currency_id             BIGINT        NOT NULL,
    currency_code           CHAR(3)       NOT NULL,
    order_date              DATE          NOT NULL,
    expected_delivery_date  DATE,
    status                  VARCHAR(20)   NOT NULL DEFAULT 'DRAFT',
    subtotal                NUMERIC(15,2) NOT NULL DEFAULT 0,
    tax_total               NUMERIC(15,2) NOT NULL DEFAULT 0,
    discount_total          NUMERIC(15,2) NOT NULL DEFAULT 0,
    grand_total             NUMERIC(15,2) NOT NULL DEFAULT 0,
    notes                   VARCHAR(500),
    created_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by              BIGINT,

    CONSTRAINT uq_orders_number UNIQUE (order_number),
    CONSTRAINT chk_orders_status
        CHECK (status IN ('DRAFT','CONFIRMED','PROCESSING','SHIPPED','DELIVERED','CANCELLED')),
    CONSTRAINT chk_orders_totals
        CHECK (subtotal >= 0 AND tax_total >= 0 AND discount_total >= 0 AND grand_total >= 0)
);

CREATE INDEX idx_orders_customer ON orders (customer_id);
CREATE INDEX idx_orders_status   ON orders (status);
CREATE INDEX idx_orders_date     ON orders (order_date);

CREATE TABLE order_items (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id              BIGINT        NOT NULL,
    product_id            BIGINT        NOT NULL,
    product_code          VARCHAR(20)   NOT NULL,
    product_name          VARCHAR(200)  NOT NULL,
    uom_code              VARCHAR(10),
    quantity              INT           NOT NULL,
    unit_price            NUMERIC(15,2) NOT NULL,
    tax_percentage        NUMERIC(5,2)  NOT NULL DEFAULT 0,
    discount_percentage   NUMERIC(5,2)  NOT NULL DEFAULT 0,
    line_subtotal         NUMERIC(15,2) NOT NULL,
    line_tax              NUMERIC(15,2) NOT NULL,
    line_discount         NUMERIC(15,2) NOT NULL,
    line_total            NUMERIC(15,2) NOT NULL,

    CONSTRAINT fk_items_order
        FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT chk_items_qty     CHECK (quantity > 0),
    CONSTRAINT chk_items_price   CHECK (unit_price >= 0),
    CONSTRAINT chk_items_tax     CHECK (tax_percentage >= 0 AND tax_percentage <= 100),
    CONSTRAINT chk_items_disc    CHECK (discount_percentage >= 0 AND discount_percentage <= 100)
);

CREATE INDEX idx_items_order   ON order_items (order_id);
CREATE INDEX idx_items_product ON order_items (product_id);

CREATE TABLE order_status_history (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id    BIGINT        NOT NULL,
    from_status VARCHAR(20),
    to_status   VARCHAR(20)   NOT NULL,
    remarks     VARCHAR(255),
    changed_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    changed_by  BIGINT,

    CONSTRAINT fk_history_order
        FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
);

CREATE INDEX idx_history_order ON order_status_history (order_id);

CREATE SEQUENCE order_number_seq START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_order_number()
RETURNS VARCHAR(20)
LANGUAGE plpgsql
AS $$
DECLARE
    next_val BIGINT;
BEGIN
    next_val := nextval('order_mgmt.order_number_seq');
    RETURN 'ORD-' || next_val::TEXT;
END;
$$;