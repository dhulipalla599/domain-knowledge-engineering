package com.dke.capital_markets.market_data_distribution.repository;

import com.dke.capital_markets.market_data_distribution.domain.MarketTick;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketTickRepository extends JpaRepository<MarketTick, Long> {

    Optional<MarketTick> findBySymbolAndSeqNo(String symbol, long seqNo);

    /** Lowest buffered tick: the first one stored beyond the line's last applied sequence. */
    Optional<MarketTick> findFirstBySymbolAndSeqNoGreaterThanOrderBySeqNo(String symbol, long lastSeqNo);

    /** Newest applied tick that is at least as old as the cutoff (delayed quotes). */
    Optional<MarketTick> findFirstBySymbolAndSeqNoLessThanEqualAndExchangeTimeLessThanEqualOrderBySeqNoDesc(
            String symbol, long lastSeqNo, Instant cutoff);
}
