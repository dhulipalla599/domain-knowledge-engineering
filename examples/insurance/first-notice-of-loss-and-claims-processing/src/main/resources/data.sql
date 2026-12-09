-- Policies are dated relative to today so the example always has in-force cover.
INSERT INTO policy (policy_number, holder_name, effective_from, effective_to, covered_perils, coverage_limit, deductible)
VALUES ('HO-1001', 'Amara Collins', DATEADD('DAY', -200, CURRENT_DATE), DATEADD('DAY', 165, CURRENT_DATE), 'FIRE,STORM,THEFT,WATER_ESCAPE', 300000.00, 1000.00);
INSERT INTO policy (policy_number, holder_name, effective_from, effective_to, covered_perils, coverage_limit, deductible)
VALUES ('MO-2002', 'Daniel Ortiz', DATEADD('DAY', -90, CURRENT_DATE), DATEADD('DAY', 275, CURRENT_DATE), 'COLLISION,THEFT,GLASS', 40000.00, 500.00);
INSERT INTO policy (policy_number, holder_name, effective_from, effective_to, covered_perils, coverage_limit, deductible)
VALUES ('HO-1003', 'Grace Liu', DATEADD('DAY', -12, CURRENT_DATE), DATEADD('DAY', 353, CURRENT_DATE), 'FIRE,STORM,THEFT', 250000.00, 2500.00);
INSERT INTO policy (policy_number, holder_name, effective_from, effective_to, covered_perils, coverage_limit, deductible)
VALUES ('HO-0999', 'Tomas Berg', DATEADD('DAY', -400, CURRENT_DATE), DATEADD('DAY', -35, CURRENT_DATE), 'FIRE,STORM,THEFT', 200000.00, 1000.00);

INSERT INTO claim (idempotency_key, policy_number, loss_date, reported_on, peril, description, reserve_amount, fraud_score, status, status_reason, paid_amount, payment_reference)
VALUES ('seed-1', 'MO-2002', DATEADD('DAY', -20, CURRENT_DATE), DATEADD('DAY', -19, CURRENT_DATE), 'GLASS', 'Windscreen cracked by stone on motorway', 0.00, 10, 'PAID', 'Payment issued', 850.00, 'PAY-CLM-000001');
INSERT INTO claim (idempotency_key, policy_number, loss_date, reported_on, peril, description, reserve_amount, fraud_score, status, status_reason, paid_amount, payment_reference)
VALUES ('seed-2', 'HO-1003', DATEADD('DAY', -5, CURRENT_DATE), DATEADD('DAY', -4, CURRENT_DATE), 'THEFT', 'Jewellery and laptop stolen in burglary', 210000.00, 90, 'REFERRED_TO_SIU', 'Fraud score 90', NULL, NULL);
