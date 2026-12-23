-- Claims already screened by the fictional insurer Harbourline Mutual.
-- Payout accounts are tokens, never raw account numbers.
INSERT INTO fraud_screening (claim_number, claimant_id, payout_account_token, claim_version, score, status, row_version) VALUES
  ('CLM-1001', 'C-301', 'acct-tok-7781', 1,  0, 'CLEARED',  0),
  ('CLM-1002', 'C-302', 'acct-tok-7781', 1, 65, 'REFERRED', 0),
  ('CLM-1003', 'C-303', 'acct-tok-9920', 2, 10, 'CLEARED',  0);

INSERT INTO screening_indicator (screening_id, indicator)
  SELECT id, 'EARLY_LOSS' FROM fraud_screening WHERE claim_number = 'CLM-1002';
INSERT INTO screening_indicator (screening_id, indicator)
  SELECT id, 'SHARED_PAYOUT_ACCOUNT' FROM fraud_screening WHERE claim_number = 'CLM-1002';
INSERT INTO screening_indicator (screening_id, indicator)
  SELECT id, 'LATE_REPORT' FROM fraud_screening WHERE claim_number = 'CLM-1003';
