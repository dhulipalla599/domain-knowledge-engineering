package com.dke.banking.loan_origination.domain;

/** A request that breaks a business rule. The API layer maps each code to an HTTP status. */
public class BusinessRuleException extends RuntimeException {

    public enum Code { CONSENT_REQUIRED, DUPLICATE_APPLICATION, ILLEGAL_STATE, OFFER_EXPIRED, NOT_FOUND }

    private final Code code;

    public BusinessRuleException(Code code, String message) {
        super(message);
        this.code = code;
    }

    public Code code() {
        return code;
    }
}
