package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.integration;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import org.springframework.stereotype.Component;

/** Deterministic stand-in: member IDs starting with "ZZ" are unknown to the payer, everything else is accepted. */
@Component
public class StubClearinghouseGateway implements ClearinghouseGateway {

    @Override
    public Acknowledgement submit(Claim claim) {
        if (claim.getMemberId() == null || claim.getMemberId().startsWith("ZZ")) {
            return new Acknowledgement(false, null, "277CA A7: subscriber/member not found");
        }
        return new Acknowledgement(true, "PCN-" + claim.getId().toUpperCase(), null);
    }
}
