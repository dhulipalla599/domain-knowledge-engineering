package com.dke.capital_markets.portfolio_accounting_and_positions.api;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PortfolioTransaction;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.Side;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TaxLot;
import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TransactionStatus;
import com.dke.capital_markets.portfolio_accounting_and_positions.service.AccountingService.NewTransaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Request and response records for the REST API. */
public final class ApiModels {

    private ApiModels() {
    }

    public record BookTransactionRequest(@NotBlank String externalId, @NotBlank String portfolioCode,
                                         @NotBlank String symbol, @NotNull Side side,
                                         @NotNull @Positive BigDecimal quantity, @NotNull @Positive BigDecimal price,
                                         @NotNull LocalDate tradeDate) {
        NewTransaction toCommand() {
            return new NewTransaction(externalId, portfolioCode, symbol, side, quantity, price, tradeDate);
        }
    }

    public record TransactionResponse(long id, String externalId, String portfolioCode, String symbol, Side side,
                                      BigDecimal quantity, BigDecimal price, LocalDate tradeDate,
                                      TransactionStatus status, BigDecimal realizedPnl) {
        static TransactionResponse of(PortfolioTransaction t) {
            return new TransactionResponse(t.getId(), t.getExternalId(), t.getPortfolioCode(), t.getSymbol(),
                    t.getSide(), plain(t.getQuantity()), plain(t.getPrice()), t.getTradeDate(), t.getStatus(),
                    t.getRealizedPnl());
        }
    }

    public record LotResponse(long id, String symbol, LocalDate openDate, BigDecimal originalQuantity,
                              BigDecimal remainingQuantity, BigDecimal unitCost) {
        static LotResponse of(TaxLot l) {
            return new LotResponse(l.getId(), l.getSymbol(), l.getOpenDate(), plain(l.getOriginalQuantity()),
                    plain(l.getRemainingQuantity()), plain(l.getUnitCost()));
        }
    }

    /** Drops storage scale (120.000000 -> 120) for readable JSON. */
    static BigDecimal plain(BigDecimal v) {
        return v == null ? null : v.stripTrailingZeros();
    }
}
