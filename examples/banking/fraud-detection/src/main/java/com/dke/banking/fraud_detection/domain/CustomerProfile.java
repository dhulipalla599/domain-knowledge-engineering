package com.dke.banking.fraud_detection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/** Behavioural baseline for one customer: what "normal" looks like. */
@Entity
public class CustomerProfile {

    @Id
    private String customerId;
    private String fullName;
    private String homeCountry;
    @Column(precision = 19, scale = 2)
    private BigDecimal averageAmount;
    private String knownDeviceId;
    private boolean cardBlocked;
    @Version
    private long version;

    protected CustomerProfile() {
    }

    public void blockCard() {
        this.cardBlocked = true;
    }

    public boolean isForeign(String country) {
        return !homeCountry.equalsIgnoreCase(country);
    }

    public boolean isNewDevice(String deviceId) {
        return deviceId != null && !deviceId.equals(knownDeviceId);
    }

    public String getCustomerId() { return customerId; }
    public String getFullName() { return fullName; }
    public String getHomeCountry() { return homeCountry; }
    public BigDecimal getAverageAmount() { return averageAmount; }
    public String getKnownDeviceId() { return knownDeviceId; }
    public boolean isCardBlocked() { return cardBlocked; }
}
