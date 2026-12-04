package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.service;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimLine;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Payer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Pre-submission edits ("claim scrubbing"): catch errors before the payer does. Pure function, no I/O. */
@Component
public class ClaimScrubber {

    public List<String> scrub(Claim claim, Payer payer, LocalDate today) {
        List<String> errors = new ArrayList<>();
        int diagnosisCount = claim.diagnosisCodeList().size();
        if (diagnosisCount == 0) {
            errors.add("claim has no diagnosis codes");
        }
        if (claim.getLines().isEmpty()) {
            errors.add("claim has no service lines");
        }
        for (ClaimLine line : claim.getLines()) {
            if (line.getDiagnosisPointer() < 1 || line.getDiagnosisPointer() > diagnosisCount) {
                errors.add("line %d points to diagnosis %d but the claim has %d"
                        .formatted(line.getLineNumber(), line.getDiagnosisPointer(), diagnosisCount));
            }
            if (line.getUnits() < 1 || line.getChargeAmount().signum() <= 0) {
                errors.add("line %d must have at least 1 unit and a positive charge".formatted(line.getLineNumber()));
            }
        }
        if (claim.getServiceDate().isAfter(today)) {
            errors.add("service date %s is in the future".formatted(claim.getServiceDate()));
        }
        LocalDate deadline = claim.getServiceDate().plusDays(payer.getTimelyFilingDays());
        if (today.isAfter(deadline)) {
            errors.add("timely filing limit of %d days for %s passed on %s"
                    .formatted(payer.getTimelyFilingDays(), payer.getName(), deadline));
        }
        return errors;
    }
}
