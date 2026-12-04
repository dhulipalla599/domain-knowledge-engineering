-- Fictional payers and claims. Service dates are relative to today so the timely-filing demo keeps working.
INSERT INTO payer (id, name, timely_filing_days) VALUES ('bluepine', 'Bluepine Health Plan', 90);
INSERT INTO payer (id, name, timely_filing_days) VALUES ('harbor-ma', 'Harbor Medicare Advantage', 365);

-- clm-1001: clean draft, ready to submit (sore throat visit + rapid strep test)
INSERT INTO claim (id, encounter_id, patient_name, member_id, payer_id, billing_provider_npi, service_date, diagnosis_codes, status, total_charge, version)
VALUES ('clm-1001', 'enc-5001', 'Maya Okafor', 'BPH123456701', 'bluepine', '1234567893', DATEADD('DAY', -10, CURRENT_DATE), 'J02.9', 'DRAFT', 225.00, 0);
INSERT INTO claim_line (claim_id, line_number, procedure_code, units, charge_amount, diagnosis_pointer) VALUES ('clm-1001', 1, '99213', 1, 180.00, 1);
INSERT INTO claim_line (claim_id, line_number, procedure_code, units, charge_amount, diagnosis_pointer) VALUES ('clm-1001', 2, '87880', 1, 45.00, 1);

-- clm-1002: draft that sat in a work queue for 200 days; Bluepine allows 90
INSERT INTO claim (id, encounter_id, patient_name, member_id, payer_id, billing_provider_npi, service_date, diagnosis_codes, status, total_charge, version)
VALUES ('clm-1002', 'enc-5002', 'Tomas Reyes', 'BPH987654302', 'bluepine', '1234567893', DATEADD('DAY', -200, CURRENT_DATE), 'M54.50', 'DRAFT', 160.00, 0);
INSERT INTO claim_line (claim_id, line_number, procedure_code, units, charge_amount, diagnosis_pointer) VALUES ('clm-1002', 1, '99213', 1, 160.00, 1);

-- clm-1003: accepted by the payer, waiting for its 835 remittance
INSERT INTO claim (id, encounter_id, patient_name, member_id, payer_id, billing_provider_npi, service_date, diagnosis_codes, status, total_charge, payer_claim_control_number, submitted_at, version)
VALUES ('clm-1003', 'enc-5003', 'Grace Lindqvist', 'HMA000777103', 'harbor-ma', '1234567893', DATEADD('DAY', -25, CURRENT_DATE), 'E11.9,I10', 'ACCEPTED', 250.00, 'PCN-HMA-88231', DATEADD('DAY', -20, CURRENT_TIMESTAMP), 0);
INSERT INTO claim_line (claim_id, line_number, procedure_code, units, charge_amount, diagnosis_pointer) VALUES ('clm-1003', 1, '99214', 1, 250.00, 1);

-- clm-1004: member ID the payer does not know; the clearinghouse will reject it
INSERT INTO claim (id, encounter_id, patient_name, member_id, payer_id, billing_provider_npi, service_date, diagnosis_codes, status, total_charge, version)
VALUES ('clm-1004', 'enc-5004', 'Ines Duarte', 'ZZ0000000', 'bluepine', '1234567893', DATEADD('DAY', -5, CURRENT_DATE), 'R51.9', 'DRAFT', 140.00, 0);
INSERT INTO claim_line (claim_id, line_number, procedure_code, units, charge_amount, diagnosis_pointer) VALUES ('clm-1004', 1, '99212', 1, 140.00, 1);
