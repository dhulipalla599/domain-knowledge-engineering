-- Lakeshore Brokerage (fictional) taking a feed from NORTHX, a fictional exchange with a 15-minute delay policy.
insert into feed_line (symbol, exchange, delay_minutes, last_seq_no, status) values
  ('ACME',  'NORTHX', 15, 3, 'LIVE'),
  ('GLOBX', 'NORTHX', 15, 1, 'LIVE'),
  ('INIT',  'NORTHX', 15, 0, 'PRE_OPEN');

-- Times are relative to startup, so ACME always has both a fresh and a more-than-15-minutes-old quote.
insert into market_tick (symbol, seq_no, bid, ask, bid_size, ask_size, exchange_time) values
  ('ACME',  1, 47.98, 48.02, 300, 200, current_timestamp - interval '30' minute),
  ('ACME',  2, 48.00, 48.04, 500, 400, current_timestamp - interval '20' minute),
  ('ACME',  3, 48.10, 48.13, 200, 600, current_timestamp - interval '1' minute),
  ('GLOBX', 1, 11.74, 11.76, 900, 900, current_timestamp - interval '25' minute);

-- CUST-100 has real-time access; CUST-200's entitlement lapsed in October.
insert into entitlement (client_id, exchange, subscriber_type, valid_from, valid_to) values
  ('CUST-100', 'NORTHX', 'NON_PROFESSIONAL', '2026-01-01', null),
  ('CUST-200', 'NORTHX', 'PROFESSIONAL',     '2026-01-01', '2026-10-31');
