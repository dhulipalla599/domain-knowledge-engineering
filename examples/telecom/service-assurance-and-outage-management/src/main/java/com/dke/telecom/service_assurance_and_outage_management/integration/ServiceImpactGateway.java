package com.dke.telecom.service_assurance_and_outage_management.integration;

/** Port to the network inventory / topology system: who is served by a site. */
public interface ServiceImpactGateway {

    int impactedSubscribers(String siteId);
}
