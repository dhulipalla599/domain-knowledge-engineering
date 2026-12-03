-- Applicants who already passed onboarding/KYC. Income = verified gross monthly income.
insert into applicant (id, full_name, monthly_income) values
  ('APP-1001', 'Priya Raman',   8500.00),
  ('APP-1002', 'Marcus Okafor', 5200.00),
  ('APP-1003', 'Elena Duarte',  4100.00),
  ('APP-1004', 'Tomasz Nowak',  3600.00);

-- A loan Priya took last year, already funded (so she is free to apply again).
insert into loan_application (id, idempotency_key, applicant_id, amount, term_months, status, apr, monthly_payment,
  debt_to_income, decision_reasons, submitted_at, decided_at, offer_expires_at, disbursement_reference, version)
values ('6f1c2a4e-7b3d-4c1a-9e2f-000000000001', 'seed-0001', 'APP-1001', 12000.00, 36, 'FUNDED', 7.99, 375.98,
  0.2148, '', TIMESTAMP WITH TIME ZONE '2025-11-04 10:15:00+00', TIMESTAMP WITH TIME ZONE '2025-11-04 10:15:02+00',
  NULL, 'DSB-6F1C2A4E', 0);
