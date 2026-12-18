package com.dke.healthcare.prior_authorization.domain;

import java.time.Duration;

/**
 * Review urgency and the decision window it carries.
 * 7 days / 72 hours mirror the US CMS-0057-F timeframes for impacted payers;
 * other plans and countries use different clocks, so treat these as configuration.
 */
public enum Urgency {
    STANDARD(Duration.ofDays(7)),
    EXPEDITED(Duration.ofHours(72));

    private final Duration decisionWindow;

    Urgency(Duration decisionWindow) {
        this.decisionWindow = decisionWindow;
    }

    public Duration decisionWindow() {
        return decisionWindow;
    }
}
