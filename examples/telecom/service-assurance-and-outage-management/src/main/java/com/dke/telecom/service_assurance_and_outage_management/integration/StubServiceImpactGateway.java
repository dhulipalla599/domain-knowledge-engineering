package com.dke.telecom.service_assurance_and_outage_management.integration;

import java.util.Map;
import org.springframework.stereotype.Component;

/** Deterministic stand-in for the inventory system. */
@Component
public class StubServiceImpactGateway implements ServiceImpactGateway {

    private static final Map<String, Integer> SUBSCRIBERS_BY_SITE = Map.of(
            "SITE-NW-0142", 4200,
            "SITE-NW-0077", 350,
            "SITE-NW-0310", 40);

    @Override
    public int impactedSubscribers(String siteId) {
        return SUBSCRIBERS_BY_SITE.getOrDefault(siteId, 25);
    }
}
