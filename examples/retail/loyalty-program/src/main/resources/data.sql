-- Pine Rewards members at the fictional grocer Harbor & Pine Market.
INSERT INTO member (id, name, tier, points_balance, suspended, version) VALUES
  ('M-1001', 'Asha Verma',  'GOLD',   2400, FALSE, 0),
  ('M-1002', 'Tom Becker',  'BASE',    300, FALSE, 0),
  ('M-1003', 'Lina Ortiz',  'SILVER', 5000, TRUE,  0);

-- Ledger history that explains each opening balance.
INSERT INTO ledger_entry (id, member_id, type, points, order_id, idempotency_key, created_at) VALUES
  ('L-0001', 'M-1001', 'EARN',   1800, 'ORD-50001', 'EARN:ORD-50001', TIMESTAMP '2026-10-02 10:15:00'),
  ('L-0002', 'M-1001', 'EARN',    600, 'ORD-50114', 'EARN:ORD-50114', TIMESTAMP '2026-11-20 17:40:00'),
  ('L-0003', 'M-1002', 'EARN',    300, 'ORD-50230', 'EARN:ORD-50230', TIMESTAMP '2026-11-28 09:05:00'),
  ('L-0004', 'M-1003', 'EARN',   5000, 'ORD-50311', 'EARN:ORD-50311', TIMESTAMP '2026-12-01 12:00:00');
