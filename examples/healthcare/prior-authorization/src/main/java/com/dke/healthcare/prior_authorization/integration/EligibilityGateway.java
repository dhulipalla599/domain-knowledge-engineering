package com.dke.healthcare.prior_authorization.integration;

import java.time.LocalDate;

/**
 * Port to the payer's enrollment/eligibility system.
 * Production: the payer's membership service, or an X12 270/271 exchange through a clearinghouse.
 */
public interface EligibilityGateway {

    boolean isCovered(String memberId, LocalDate serviceDate);
}
