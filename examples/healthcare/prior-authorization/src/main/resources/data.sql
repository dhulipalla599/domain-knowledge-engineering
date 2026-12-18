-- Fictional payer: Harborview Health Plan. Criteria are simplified for teaching, not real medical policy.
INSERT INTO coverage_policy (service_code, description, auth_required, max_units, approved_diagnosis_prefixes) VALUES
 ('70551', 'MRI brain without contrast', TRUE, 1, 'G40,G43,R51'),
 ('97110', 'Physical therapy - therapeutic exercise (per 15 min)', TRUE, 12, 'M17,M54,S83'),
 ('J0135', 'Adalimumab injection, 20 mg', TRUE, 2, 'K50,L40,M05,M06'),
 ('99213', 'Office visit, established patient', FALSE, 0, NULL);

INSERT INTO prior_auth_request (id, idempotency_key, member_id, provider_npi, service_code, diagnosis_code, units,
  service_date, urgency, status, submitted_at, decision_due_at, decided_at, decided_by, decision_reason,
  authorization_number, version) VALUES
 ('11111111-1111-4111-8111-111111111111', 'seed-001', 'M-1001', '1234567893', '97110', 'M54.50', 8,
  '2027-01-05', 'STANDARD', 'APPROVED', '2026-12-14T15:00:00Z', '2026-12-21T15:00:00Z', '2026-12-14T15:00:00Z',
  'auto-adjudication', 'Meets 97110 criteria', 'AUTH-11111111', 0),
 ('22222222-2222-4222-8222-222222222222', 'seed-002', 'M-1002', '1987654325', '70551', 'R42', 1,
  '2027-01-08', 'STANDARD', 'PENDED', '2026-12-16T09:30:00Z', '2026-12-23T09:30:00Z', NULL,
  NULL, 'Outside auto-approval criteria; clinical review required', NULL, 0),
 ('33333333-3333-4333-8333-333333333333', 'seed-003', 'M-1001', '1234567893', 'J0135', 'L40.0', 4,
  '2027-01-03', 'EXPEDITED', 'PENDED', '2026-12-17T20:00:00Z', '2026-12-20T20:00:00Z', NULL,
  NULL, 'Outside auto-approval criteria; clinical review required', NULL, 0);
