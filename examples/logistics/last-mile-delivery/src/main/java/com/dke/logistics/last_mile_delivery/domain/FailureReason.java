package com.dke.logistics.last_mile_delivery.domain;

/** Why an attempt did not end in a delivery. */
public enum FailureReason {
    NO_ONE_HOME,
    ACCESS_DENIED,
    ADDRESS_NOT_FOUND,
    AGE_CHECK_FAILED,
    REFUSED_BY_RECIPIENT
}
