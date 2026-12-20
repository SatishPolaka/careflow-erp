-- ============================================================
-- CareFlow ERP - Pricing Management Schema
-- Step 3.11.3
-- ============================================================

CREATE SCHEMA IF NOT EXISTS pricing_mgmt;
SET search_path TO pricing_mgmt, public;

CREATE TABLE price_books (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    book_code   VARCHAR(20)   NOT NULL,
    book_name   VARCHAR(100)  NOT NULL,
    description VARCHAR(255),
    is_default  BOOLEAN       NOT NULL DEFAULT FALSE,
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_price_books_code UNIQUE (book_code)
);

CREATE TABLE price_rules (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    rule_code            VARCHAR(20)   NOT NULL,
    price_book_id        BIGINT        NOT NULL,
    product_id           BIGINT        NOT NULL,
    product_code         VARCHAR(20)   NOT NULL,
    product_name         VARCHAR(200)  NOT NULL,
    customer_id          BIGINT,
    unit_price           NUMERIC(15,2) NOT NULL,
    discount_percentage  NUMERIC(5,2)  NOT NULL DEFAULT 0,
    effective_from       DATE          NOT NULL,
    effective_to         DATE,
    is_active            BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ   NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_price_rules_code UNIQUE (rule_code),
    CONSTRAINT fk_pr_book FOREIGN KEY (price_book_id) REFERENCES price_books (id) ON DELETE RESTRICT,
    CONSTRAINT chk_pr_price CHECK (unit_price >= 0),
    CONSTRAINT chk_pr_discount CHECK (discount_percentage >= 0 AND discount_percentage <= 100),
    CONSTRAINT chk_pr_dates CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

CREATE UNIQUE INDEX uq_price_rules_book_product_customer
    ON price_rules (price_book_id, product_id, COALESCE(customer_id, 0));

CREATE INDEX idx_pr_book     ON price_rules (price_book_id);
CREATE INDEX idx_pr_product  ON price_rules (product_id);
CREATE INDEX idx_pr_customer ON price_rules (customer_id);

CREATE TABLE price_history (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    price_rule_id    BIGINT        NOT NULL,
    old_unit_price   NUMERIC(15,2),
    new_unit_price   NUMERIC(15,2),
    old_discount     NUMERIC(5,2),
    new_discount     NUMERIC(5,2),
    reason           VARCHAR(255),
    changed_at       TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    changed_by       BIGINT,

    CONSTRAINT fk_ph_rule FOREIGN KEY (price_rule_id) REFERENCES price_rules (id) ON DELETE CASCADE
);

CREATE INDEX idx_ph_rule ON price_history (price_rule_id);

CREATE SEQUENCE price_book_seq START WITH 1      INCREMENT BY 1;
CREATE SEQUENCE price_rule_seq START WITH 100001 INCREMENT BY 1;

CREATE OR REPLACE FUNCTION next_price_book_code() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('pricing_mgmt.price_book_seq'); RETURN 'PB-' || LPAD(n::TEXT, 3, '0'); END; $$;

CREATE OR REPLACE FUNCTION next_price_rule_code() RETURNS VARCHAR(20) LANGUAGE plpgsql AS $$
DECLARE n BIGINT; BEGIN n := nextval('pricing_mgmt.price_rule_seq'); RETURN 'PR-' || n::TEXT; END; $$;