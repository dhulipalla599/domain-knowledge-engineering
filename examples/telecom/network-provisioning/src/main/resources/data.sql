-- Access ports in three fictional exchanges of Northwind Fibre: Leeds (LDS), Bristol (BRS), York (YRK).
INSERT INTO access_port (port_id, exchange_code, max_bandwidth_mbps, vlan_id, assigned_order_id, version) VALUES
  ('LDS-OLT1-P01', 'LDS', 1000, 101, 'PO-SEED0001', 0),
  ('LDS-OLT1-P02', 'LDS', 1000, 102, NULL, 0),
  ('LDS-OLT1-P03', 'LDS',  300, 103, NULL, 0),
  ('BRS-OLT1-P01', 'BRS', 1000, 201, NULL, 0),
  ('YRK-OLT1-P01', 'YRK',  300, 301, 'PO-SEED0002', 0);

INSERT INTO provisioning_order (order_id, external_order_id, account_id, exchange_code, bandwidth_mbps, status,
                                port_id, vlan_id, failure_reason, created_at, updated_at, version) VALUES
  ('PO-SEED0001', 'CRM-50001', 'ACC-7001', 'LDS', 900, 'ACTIVE', 'LDS-OLT1-P01', 101, NULL,
   TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-20 09:02:10', 0),
  ('PO-SEED0002', 'CRM-50002', 'ACC-7002', 'YRK', 150, 'ACTIVE', 'YRK-OLT1-P01', 301, NULL,
   TIMESTAMP '2026-11-25 14:30:00', TIMESTAMP '2026-11-25 14:31:05', 0);
