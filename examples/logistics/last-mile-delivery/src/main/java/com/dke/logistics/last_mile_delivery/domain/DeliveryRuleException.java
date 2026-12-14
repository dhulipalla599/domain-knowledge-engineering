package com.dke.logistics.last_mile_delivery.domain;

/** Business-rule violations, mapped to HTTP problems by the API layer. */
public abstract class DeliveryRuleException extends RuntimeException {

    protected DeliveryRuleException(String message) {
        super(message);
    }

    /** 404: unknown delivery id. */
    public static class NotFound extends DeliveryRuleException {
        public NotFound(String id) { super("Delivery " + id + " not found"); }
    }

    /** 409: the lifecycle does not allow this step now. */
    public static class InvalidTransition extends DeliveryRuleException {
        public InvalidTransition(String message) { super(message); }
    }

    /** 403: the scan came from a driver who does not own the stop. */
    public static class WrongDriver extends DeliveryRuleException {
        public WrongDriver(String message) { super(message); }
    }

    /** 422: the proof of delivery or attempt does not satisfy the rules. */
    public static class ProofRejected extends DeliveryRuleException {
        public ProofRejected(String message) { super(message); }
    }
}
