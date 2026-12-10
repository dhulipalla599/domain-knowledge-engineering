package com.dke.capital_markets.portfolio_accounting_and_positions.integration;

import java.math.BigDecimal;
import java.util.List;

/** Posts realized P&L journals to the firm's general ledger. Production: an ERP/GL API or a Kafka-fed GL loader. */
public interface GeneralLedgerGateway {

    record Journal(String portfolioCode, String reference, String account, BigDecimal amount) {
    }

    void post(Journal journal);

    List<Journal> postings();
}
