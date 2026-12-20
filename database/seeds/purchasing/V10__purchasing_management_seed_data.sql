-- ============================================================
-- CareFlow ERP - Purchasing Management Seed Data
-- ============================================================

SET search_path TO purchasing_mgmt, public;

INSERT INTO suppliers (supplier_number, supplier_name, contact_person, email, phone, city, state, country, postal_code, payment_terms, tax_id) VALUES
  ('SUP-100001', 'MedLine Healthcare Supplies', 'Anil Kumar',  'anil@medline-example.com', '+91-9000000001', 'Hyderabad', 'Telangana',   'India', '500001', 'NET_30', 'GSTIN36AAAAA0001Z1'),
  ('SUP-100002', 'SafeMed Distributors',        'Priya Nair',  'priya@example.com',        '+91-9000000002', 'Bangalore', 'Karnataka',   'India', '560001', 'NET_45', 'GSTIN29BBBBB0002Z2'),
  ('SUP-100003', 'Global Health Imports',       'Sam Patel',   'sam@example.com',          '+91-9000000003', 'Mumbai',    'Maharashtra', 'India', '400001', 'NET_60', 'GSTIN27CCCCC0003Z3');

-- Bump the supplier sequence
SELECT setval('purchasing_mgmt.supplier_number_seq', 100004, false);