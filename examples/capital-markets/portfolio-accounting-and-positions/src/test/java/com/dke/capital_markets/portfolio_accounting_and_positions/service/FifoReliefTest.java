package com.dke.capital_markets.portfolio_accounting_and_positions.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PortfolioTransaction;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.Side;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TaxLot;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TransactionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class FifoReliefTest {

    private static TaxLot lot(String date, int qty, String cost) {
        return new TaxLot("P1", "ACME", 1L, LocalDate.parse(date), BigDecimal.valueOf(qty), new BigDecimal(cost));
    }

    private static PortfolioTransaction sell(int qty, String price) {
        return new PortfolioTransaction("X-1", "P1", "ACME", Side.SELL, BigDecimal.valueOf(qty),
                new BigDecimal(price), LocalDate.parse("2026-12-09"));
    }

    @Test
    void sellRelievesOldestLotsFirstAndComputesRealizedPnl() {
        TaxLot older = lot("2026-09-15", 70, "40.00");
        TaxLot newer = lot("2026-10-20", 50, "46.00");

        BigDecimal realized = AccountingService.relieveFifo(List.of(older, newer), sell(90, "50.00"));

        // proceeds 4,500.00 - cost (70 x 40.00 + 20 x 46.00 = 3,720.00)
        assertThat(realized).isEqualByComparingTo("780.00");
        assertThat(older.getRemainingQuantity()).isEqualByComparingTo("0");
        assertThat(newer.getRemainingQuantity()).isEqualByComparingTo("30");
    }

    @Test
    void sellingMoreThanHeldIsRejectedAndLeavesLotsUntouched() {
        TaxLot only = lot("2026-09-15", 70, "40.00");

        assertThatThrownBy(() -> AccountingService.relieveFifo(List.of(only), sell(100, "50.00")))
                .isInstanceOf(RuleViolationException.class)
                .hasMessage("cannot sell 100 ACME; only 70 held");
        assertThat(only.isUntouched()).isTrue();
    }

    @Test
    void bookedTransactionCanBeReversedOnlyOnce() {
        PortfolioTransaction tx = sell(1, "1.00");
        tx.book(BigDecimal.ZERO, Instant.EPOCH);
        tx.reverse();

        assertThat(tx.getStatus()).isEqualTo(TransactionStatus.REVERSED);
        assertThatThrownBy(tx::reverse).isInstanceOf(IllegalStateException.class);
    }
}
