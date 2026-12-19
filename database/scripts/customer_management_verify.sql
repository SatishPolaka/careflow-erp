-- ============================================================
-- CareFlow ERP - Customer Management Verification Queries
-- Run manually after schema + seed scripts
-- ============================================================

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'customer_mgmt'
ORDER BY table_name;

SELECT setting_key, setting_value FROM customer_mgmt.system_settings;
SELECT currency_code, currency_name FROM customer_mgmt.currencies ORDER BY currency_code;
SELECT type_code, type_name FROM customer_mgmt.customer_types ORDER BY id;

SELECT indexname, tablename
FROM pg_indexes
WHERE schemaname = 'customer_mgmt'
ORDER BY tablename, indexname;