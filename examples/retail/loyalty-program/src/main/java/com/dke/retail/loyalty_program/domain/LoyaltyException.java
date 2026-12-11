package com.dke.retail.loyalty_program.domain;

/** Business-rule violations; ApiExceptionHandler maps each one to an HTTP status. */
public abstract sealed class LoyaltyException extends RuntimeException {

    protected LoyaltyException(String message) {
        super(message);
    }

    public static final class NotFound extends LoyaltyException {
        public NotFound(String what, String id) {
            super(what + " " + id + " not found");
        }
    }

    public static final class InvalidRedemption extends LoyaltyException {
        public InvalidRedemption(String message) {
            super(message);
        }
    }

    public static final class InsufficientPoints extends LoyaltyException {
        public InsufficientPoints(String memberId, int balance, int requested) {
            super("Member " + memberId + " has " + balance + " points, cannot redeem " + requested);
        }
    }

    public static final class MemberSuspended extends LoyaltyException {
        public MemberSuspended(String memberId) {
            super("Member " + memberId + " is suspended and cannot redeem points");
        }
    }

    public static final class DuplicateOrder extends LoyaltyException {
        public DuplicateOrder(String orderId) {
            super("Order " + orderId + " was already used by another member or with different points");
        }
    }

    public static final class InvalidTransition extends LoyaltyException {
        public InvalidTransition(String redemptionId, RedemptionStatus from, RedemptionStatus to) {
            super("Redemption " + redemptionId + " cannot move from " + from + " to " + to);
        }
    }
}
