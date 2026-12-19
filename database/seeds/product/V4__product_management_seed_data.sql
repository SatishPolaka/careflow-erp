-- ============================================================
-- CareFlow ERP - Product Management Seed Data
-- ============================================================

SET search_path TO product_mgmt, public;

INSERT INTO product_categories (category_code, category_name, description) VALUES
    ('MEDICAL_SUPPLIES', 'Medical Supplies', 'General medical supplies'),
    ('SURGICAL',         'Surgical Instruments', 'Surgical tools and instruments'),
    ('PHARMA',           'Pharmaceuticals', 'Pharmaceutical products'),
    ('PPE',              'Personal Protective Equipment', 'PPE items'),
    ('DIAGNOSTICS',      'Diagnostics', 'Diagnostic equipment and consumables'),
    ('OTHER',            'Other Healthcare Products', 'Miscellaneous healthcare products');

INSERT INTO units_of_measure (uom_code, uom_name) VALUES
    ('EA',     'Each'),
    ('BOX',    'Box'),
    ('CASE',   'Case'),
    ('PACK',   'Pack'),
    ('BOTTLE', 'Bottle'),
    ('KG',     'Kilogram'),
    ('L',      'Litre'),
    ('ML',     'Millilitre');