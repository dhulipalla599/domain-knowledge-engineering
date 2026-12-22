-- Warehouse state after the load of 2026-12-20. Keys are generated in insert order (1 to 4).
INSERT INTO dim_customer (customer_id, name, email, region, segment, valid_from, valid_to, status) VALUES
  ('C-1001', 'Priya Raman',   'priya.raman@example.com', 'North', 'STANDARD', DATE '1900-01-01', DATE '9999-12-31', 'CURRENT'),
  ('C-1002', 'Tom Adeyemi',   'tom.adeyemi@example',     'West',  'STANDARD', DATE '1900-01-01', DATE '2026-10-01', 'EXPIRED'),
  ('C-1002', 'Tom Adeyemi',   'tom.adeyemi@example',     'East',  'GOLD',     DATE '2026-10-01', DATE '9999-12-31', 'CURRENT'),
  ('C-1003', 'Elena Marquez', 'elena.m@example.com',     'East',  'STANDARD', DATE '1900-01-01', DATE '9999-12-31', 'CURRENT');

INSERT INTO load_run (business_date, started_at, customers_inserted, customers_versioned, customers_corrected,
                      customers_completed, customers_inferred, sales_loaded, sales_skipped) VALUES
  (DATE '2026-12-20', TIMESTAMP WITH TIME ZONE '2026-12-21 02:00:00+00:00', 0, 0, 0, 0, 0, 4, 0);

INSERT INTO fact_sale (sale_id, customer_key, sale_date, amount, load_run_id) VALUES
  ('S-8001', 1, DATE '2026-11-10', 200.00, 1),
  ('S-8002', 2, DATE '2026-09-05',  90.00, 1),
  ('S-8003', 3, DATE '2026-12-02', 150.00, 1),
  ('S-8004', 4, DATE '2026-12-15',  75.00, 1);
