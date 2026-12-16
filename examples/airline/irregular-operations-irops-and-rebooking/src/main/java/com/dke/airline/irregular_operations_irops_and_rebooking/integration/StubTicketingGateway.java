package com.dke.airline.irregular_operations_irops_and_rebooking.integration;

import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

/** Deterministic stand-in: issues sequential 13-digit ticket numbers with a fictional 999 airline prefix. */
@Component
public class StubTicketingGateway implements TicketingGateway {

    private final AtomicLong serial = new AtomicLong(9_000_000_000L);

    @Override
    public String reissue(String oldTicketNumber, String newFlightNumber) {
        return "999" + serial.incrementAndGet();
    }
}
