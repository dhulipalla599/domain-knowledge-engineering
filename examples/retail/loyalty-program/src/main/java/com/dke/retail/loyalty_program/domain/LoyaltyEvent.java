package com.dke.retail.loyalty_program.domain;

/** Domain events. Each record stands in for one Apache Kafka topic named in topic(). */
public sealed interface LoyaltyEvent {

    String topic();

    String memberId();

    record PointsEarned(String memberId, String orderId, int points, int balanceAfter) implements LoyaltyEvent {
        public String topic() { return "loyalty.points-earned"; }
    }

    record PointsReserved(String memberId, String redemptionId, String orderId, int points) implements LoyaltyEvent {
        public String topic() { return "loyalty.points-reserved"; }
    }

    record RedemptionConfirmed(String memberId, String redemptionId, String orderId, int points)
            implements LoyaltyEvent {
        public String topic() { return "loyalty.redemption-confirmed"; }
    }

    record RedemptionReleased(String memberId, String redemptionId, String orderId, int points)
            implements LoyaltyEvent {
        public String topic() { return "loyalty.redemption-released"; }
    }
}
