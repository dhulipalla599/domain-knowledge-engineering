package com.dke.banking.loan_origination.integration;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** In-memory stand-in for the core banking booking call, idempotent per application. */
@Component
public class StubDisbursementGateway implements DisbursementGateway {

    private final Map<UUID, String> booked = new ConcurrentHashMap<>();

    @Override
    public String disburse(UUID applicationId, String applicantId, BigDecimal amount) {
        return booked.computeIfAbsent(applicationId,
                id -> "DSB-" + id.toString().substring(0, 8).toUpperCase());
    }
}
