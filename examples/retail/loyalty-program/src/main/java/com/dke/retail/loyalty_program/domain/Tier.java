package com.dke.retail.loyalty_program.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Membership tier. Each tier earns a percentage of the base rate of 1 point per whole currency unit. */
public enum Tier {
    BASE(100),
    SILVER(125),
    GOLD(150);

    private final int earnRatePercent;

    Tier(int earnRatePercent) {
        this.earnRatePercent = earnRatePercent;
    }

    /** Points for an eligible spend: whole currency units only, multiplied by the tier rate, rounded down. */
    public int pointsFor(BigDecimal eligibleAmount) {
        int wholeUnits = eligibleAmount.setScale(0, RoundingMode.DOWN).intValueExact();
        return wholeUnits * earnRatePercent / 100;
    }

    public int earnRatePercent() {
        return earnRatePercent;
    }
}
