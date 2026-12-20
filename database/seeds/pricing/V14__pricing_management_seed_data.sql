-- ============================================================
-- CareFlow ERP - Pricing Management Seed Data
-- ============================================================

SET search_path TO pricing_mgmt, public;

INSERT INTO price_books (book_code, book_name, description, is_default) VALUES
    ('STD',   'Standard Price Book',    'Default pricing for all customers', TRUE),
    ('HOSP',  'Hospital Price Book',    'Pricing for hospitals',            FALSE),
    ('DIST',  'Distributor Price Book', 'Pricing for distributors',         FALSE),
    ('CLINIC','Clinic Price Book',      'Pricing for clinics',              FALSE);

SELECT setval('pricing_mgmt.price_book_seq', 5, false);