-- ============================================================
-- CareFlow ERP - Customer Management Seed Data
-- Step 3.5.4 - Initial configuration and reference data
-- ============================================================

SET search_path TO customer_mgmt, public;

-- 10.1 system_settings
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
    ('BASE_CURRENCY',      'INR',            'Organisation-wide base reporting currency'),
    ('ORGANISATION_NAME',  'CareFlow ERP',   'Organisation name displayed in the application'),
    ('DEFAULT_COUNTRY',    'India',          'Default country for new customer addresses');

-- 10.2 currencies
INSERT INTO currencies (currency_code, currency_name, currency_symbol, decimal_places) VALUES
    ('INR', 'Indian Rupee',       '₹', 2),
    ('USD', 'US Dollar',          '$', 2),
    ('EUR', 'Euro',               '€', 2),
    ('GBP', 'British Pound',      '£', 2),
    ('CAD', 'Canadian Dollar',    'C$', 2),
    ('AUD', 'Australian Dollar',  'A$', 2),
    ('SGD', 'Singapore Dollar',   'S$', 2);

-- 10.3 customer_types
INSERT INTO customer_types (type_code, type_name, description) VALUES
    ('HOSPITAL',            'Hospital',                     'Multi-speciality and general hospitals'),
    ('CLINIC',              'Clinic',                       'Private medical clinics'),
    ('HEALTHCARE_PROVIDER', 'Healthcare Provider',          'Healthcare service organisations'),
    ('MEDICAL_DISTRIBUTOR', 'Medical Distributor',          'Medical supply distributors'),
    ('OTHER',               'Other Healthcare Organisation', 'Healthcare institutions and related organisations');