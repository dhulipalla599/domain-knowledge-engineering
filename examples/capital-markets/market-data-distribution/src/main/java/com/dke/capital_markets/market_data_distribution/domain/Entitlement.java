package com.dke.capital_markets.market_data_distribution.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** A client's right to see one exchange's real-time data for a period. */
@Entity
public class Entitlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String clientId;
    private String exchange;
    @Enumerated(EnumType.STRING)
    private SubscriberType subscriberType;
    private LocalDate validFrom;
    private LocalDate validTo;   // null = open-ended

    protected Entitlement() {
    }

    public boolean isActiveOn(LocalDate day) {
        return !day.isBefore(validFrom) && (validTo == null || !day.isAfter(validTo));
    }

    public SubscriberType getSubscriberType() {
        return subscriberType;
    }
}
