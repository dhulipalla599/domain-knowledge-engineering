package com.dke.retail.loyalty_program.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Deterministic in-memory notifier: logs and keeps every message so tests can assert on it. */
@Component
public class StubMemberNotifier implements MemberNotifier {

    private static final Logger log = LoggerFactory.getLogger(StubMemberNotifier.class);
    private final List<String> sent = new CopyOnWriteArrayList<>();

    @Override
    public void notify(String memberId, String message) {
        sent.add(memberId + ": " + message);
        log.info("notify {}: {}", memberId, message);
    }

    public List<String> sent() {
        return List.copyOf(sent);
    }
}
