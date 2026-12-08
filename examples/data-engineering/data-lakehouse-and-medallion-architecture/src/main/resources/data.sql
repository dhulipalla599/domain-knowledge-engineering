-- Yesterday's batch, already published, so the Gold API returns data straight away.
INSERT INTO pipeline_run (batch_id, source_file, status, bronze_rows, silver_rows, rejected_rows, gold_rows, started_at, finished_at)
VALUES ('pos-2026-12-06', 'pos-2026-12-06.csv', 'GOLD_PUBLISHED', 4, 4, 0, 2, TIMESTAMP WITH TIME ZONE '2026-12-07 02:30:00+00:00', TIMESTAMP WITH TIME ZONE '2026-12-07 02:30:04+00:00');

INSERT INTO silver_sale (order_line_id, store_id, sku, quantity, unit_price, amount, sold_at, business_date, source_run_id) VALUES
('OL-49901', 'ST-101', 'SKU-GLOVE-M',   1, 12.50, 12.50, TIMESTAMP WITH TIME ZONE '2026-12-06 10:12:00+00:00', DATE '2026-12-06', 1),
('OL-49902', 'ST-101', 'SKU-PLANTER-L', 2, 45.00, 90.00, TIMESTAMP WITH TIME ZONE '2026-12-06 13:40:00+00:00', DATE '2026-12-06', 1),
('OL-49903', 'ST-102', 'SKU-HOSE-25',   1, 34.00, 34.00, TIMESTAMP WITH TIME ZONE '2026-12-06 11:05:00+00:00', DATE '2026-12-06', 1),
('OL-49904', 'ST-102', 'SKU-SEED-TOM', 10,  2.75, 27.50, TIMESTAMP WITH TIME ZONE '2026-12-06 16:20:00+00:00', DATE '2026-12-06', 1);

INSERT INTO gold_daily_store_sales (business_date, store_id, net_revenue, units_sold, order_lines, refreshed_by_run_id) VALUES
(DATE '2026-12-06', 'ST-101', 102.50,  3, 2, 1),
(DATE '2026-12-06', 'ST-102',  61.50, 11, 2, 1);
