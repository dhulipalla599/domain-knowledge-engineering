package com.dke.capital_markets.portfolio_accounting_and_positions.integration;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class InMemoryGeneralLedgerGateway implements GeneralLedgerGateway {

    private final List<Journal> journals = new CopyOnWriteArrayList<>();

    @Override
    public void post(Journal journal) {
        journals.add(journal);
    }

    @Override
    public List<Journal> postings() {
        return List.copyOf(journals);
    }
}
