package com.dke.retail.loyalty_program.integration;

import com.dke.retail.loyalty_program.domain.LoyaltyEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-ins for Apache Kafka consumers of the loyalty.* topics. */
@Component
public class LoyaltyEventListeners {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyEventListeners.class);
    private final List<String> publishedTopics = new CopyOnWriteArrayList<>();
    private final MemberNotifier notifier;

    public LoyaltyEventListeners(MemberNotifier notifier) {
        this.notifier = notifier;
    }

    /** Audit / analytics consumer: sees every event, keyed by memberId so one member's events stay ordered. */
    @EventListener
    public void onAnyEvent(LoyaltyEvent event) {
        publishedTopics.add(event.topic());
        log.info("topic={} key={} event={}", event.topic(), event.memberId(), event);
    }

    /** CRM consumer: tells the member what they earned. */
    @EventListener
    public void onPointsEarned(LoyaltyEvent.PointsEarned event) {
        notifier.notify(event.memberId(), "You earned " + event.points() + " points on order " + event.orderId()
                + ". New balance: " + event.balanceAfter());
    }

    /** CRM consumer: confirms the redemption once payment is captured. */
    @EventListener
    public void onRedemptionConfirmed(LoyaltyEvent.RedemptionConfirmed event) {
        notifier.notify(event.memberId(), "You redeemed " + event.points() + " points on order " + event.orderId());
    }

    public List<String> publishedTopics() {
        return List.copyOf(publishedTopics);
    }
}
