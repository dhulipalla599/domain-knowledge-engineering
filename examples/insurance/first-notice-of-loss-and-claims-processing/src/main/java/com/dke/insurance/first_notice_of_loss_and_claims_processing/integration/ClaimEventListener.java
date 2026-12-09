package com.dke.insurance.first_notice_of_loss_and_claims_processing.integration;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimEvent;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.service.ClaimService;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-in for Kafka producers and consumers. Production: KafkaTemplate plus separate consumer services. */
@Component
public class ClaimEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventListener.class);
    private final List<ClaimEvent> published = new CopyOnWriteArrayList<>();
    private final PaymentGateway paymentGateway;
    private final ClaimService claimService;

    public ClaimEventListener(PaymentGateway paymentGateway, ClaimService claimService) {
        this.paymentGateway = paymentGateway;
        this.claimService = claimService;
    }

    @EventListener
    public void onAnyEvent(ClaimEvent event) {
        published.add(event);
        log.info("publish topic={} key={} payload={}", event.topic(), event.claimId(), event);
    }

    /** Consumer of claims.settled: the payments side issues the money and reports back. */
    @EventListener
    public void onClaimSettled(ClaimEvent.ClaimSettled event) {
        String reference = paymentGateway.pay("CLM-%06d".formatted(event.claimId()), event.payableAmount());
        claimService.recordPayment(event.claimId(), event.payableAmount(), reference);
    }

    public List<ClaimEvent> published() {
        return List.copyOf(published);
    }
}
