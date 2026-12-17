-- Fictional customers. average_amount is the customer's typical card payment.
INSERT INTO customer_profile (customer_id, full_name, home_country, average_amount, known_device_id, card_blocked, version) VALUES
  ('C-1001', 'Asha Verma',   'US', 85.00,  'dev-asha-iphone',  FALSE, 0),
  ('C-1002', 'Tomas Becker', 'DE', 120.00, 'dev-tomas-pixel',  FALSE, 0),
  ('C-1003', 'Lina Okafor',  'GB', 60.00,  'dev-lina-android', TRUE,  0);

-- One earlier BLOCK decision for Tomas, with an open alert waiting for an analyst.
INSERT INTO screening (id, transaction_id, customer_id, amount, currency, merchant_name, mcc, country, device_id,
                       occurred_at, risk_score, decision, reasons, screened_at) VALUES
  ('7a0c1e52-0000-4000-8000-000000000001', 'TXN-20261216-0091', 'C-1002', 2400.00, 'EUR', 'Coinvault Exchange', '6051',
   'MT', 'dev-unknown-77', TIMESTAMP WITH TIME ZONE '2026-12-16 22:41:00+00', 95, 'BLOCK',
   'MODEL_HIGH_RISK,AMOUNT_SPIKE,FOREIGN_COUNTRY,NEW_DEVICE', TIMESTAMP WITH TIME ZONE '2026-12-16 22:41:00+00');

INSERT INTO fraud_alert (id, screening_id, transaction_id, customer_id, risk_score, status, assigned_to,
                         resolution_note, created_at, resolved_at, version) VALUES
  ('b3e9d4a1-0000-4000-8000-000000000001', '7a0c1e52-0000-4000-8000-000000000001', 'TXN-20261216-0091', 'C-1002', 95,
   'OPEN', NULL, NULL, TIMESTAMP WITH TIME ZONE '2026-12-16 22:41:01+00', NULL, 0);
