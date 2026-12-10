-- Harborview Wealth (fictional): client Priya Raman's growth portfolio. Books closed through 30 Nov 2026.
insert into portfolio (code, name, base_currency, locked_through) values
  ('HV-1001', 'Priya Raman - Growth', 'USD', '2026-11-30'),
  ('HV-2002', 'Raman Family Trust', 'USD', null);

insert into portfolio_transaction (external_id, portfolio_code, symbol, side, quantity, price, trade_date, status, realized_pnl, booked_at) values
  ('OMS-5001', 'HV-1001', 'ACME',  'BUY',  100, 40.00, '2026-09-15', 'BOOKED', 0.00,   '2026-09-15T21:00:00Z'),
  ('OMS-5002', 'HV-1001', 'ACME',  'BUY',   50, 46.00, '2026-10-20', 'BOOKED', 0.00,   '2026-10-20T21:00:00Z'),
  ('OMS-5003', 'HV-1001', 'GLOBX', 'BUY',  200, 12.50, '2026-11-02', 'BOOKED', 0.00,   '2026-11-02T21:00:00Z'),
  ('OMS-5004', 'HV-1001', 'ACME',  'SELL',  30, 44.00, '2026-11-10', 'BOOKED', 120.00, '2026-11-10T21:00:00Z');

-- The 10 Nov sell relieved 30 shares from the oldest ACME lot (FIFO): 100 -> 70 remaining.
insert into tax_lot (portfolio_code, symbol, open_transaction_id, open_date, original_quantity, remaining_quantity, unit_cost) values
  ('HV-1001', 'ACME',  (select id from portfolio_transaction where external_id = 'OMS-5001'), '2026-09-15', 100, 70,  40.00),
  ('HV-1001', 'ACME',  (select id from portfolio_transaction where external_id = 'OMS-5002'), '2026-10-20',  50, 50,  46.00),
  ('HV-1001', 'GLOBX', (select id from portfolio_transaction where external_id = 'OMS-5003'), '2026-11-02', 200, 200, 12.50);
