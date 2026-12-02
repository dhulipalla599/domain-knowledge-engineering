-- Skylark Airways (fictional): a few crew members and pairings out of Bristol (BRS).
INSERT INTO crew_member (id, full_name, crew_rank, base, qualified_type) VALUES
  ('CPT-1001', 'Amara Okafor',   'CAPTAIN',       'BRS', 'A320'),
  ('FO-2002',  'Tomasz Lewicki', 'FIRST_OFFICER', 'BRS', 'A320'),
  ('CC-3003',  'Lucia Ferreira', 'CABIN_CREW',    'BRS', 'A320'),
  ('CPT-1004', 'Daniel Mensah',  'CAPTAIN',       'BRS', 'B787');

INSERT INTO pairing (code, base, aircraft_type, required_rank, report_time, release_time, block_minutes) VALUES
  ('BRS-A320-101', 'BRS', 'A320', 'CAPTAIN',       TIMESTAMP WITH TIME ZONE '2026-12-10 05:00:00+00', TIMESTAMP WITH TIME ZONE '2026-12-10 14:00:00+00', 360),
  ('BRS-A320-102', 'BRS', 'A320', 'CAPTAIN',       TIMESTAMP WITH TIME ZONE '2026-12-10 20:00:00+00', TIMESTAMP WITH TIME ZONE '2026-12-11 03:00:00+00', 300),
  ('BRS-A320-103', 'BRS', 'A320', 'CAPTAIN',       TIMESTAMP WITH TIME ZONE '2026-12-11 08:00:00+00', TIMESTAMP WITH TIME ZONE '2026-12-11 17:00:00+00', 370),
  ('BRS-A320-104', 'BRS', 'A320', 'FIRST_OFFICER', TIMESTAMP WITH TIME ZONE '2026-12-10 05:00:00+00', TIMESTAMP WITH TIME ZONE '2026-12-10 14:00:00+00', 360),
  ('BRS-B787-201', 'BRS', 'B787', 'CAPTAIN',       TIMESTAMP WITH TIME ZONE '2026-12-12 09:00:00+00', TIMESTAMP WITH TIME ZONE '2026-12-12 21:00:00+00', 600);

INSERT INTO crew_assignment (id, crew_member_id, pairing_code, status, updated_at, version) VALUES
  ('7f1c2a10-0000-4000-8000-000000000001', 'CPT-1001', 'BRS-A320-101', 'PUBLISHED', TIMESTAMP WITH TIME ZONE '2026-11-25 09:00:00+00', 0);
