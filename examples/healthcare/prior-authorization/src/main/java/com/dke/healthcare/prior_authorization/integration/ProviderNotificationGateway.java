package com.dke.healthcare.prior_authorization.integration;

import com.dke.healthcare.prior_authorization.domain.PriorAuthEvents.PriorAuthDecided;

/**
 * Port that tells the requesting provider about a decision.
 * Production: FHIR ClaimResponse via the provider's EHR / payer portal, X12 278 response, or fax.
 */
public interface ProviderNotificationGateway {

    void notifyDecision(PriorAuthDecided decision);
}
