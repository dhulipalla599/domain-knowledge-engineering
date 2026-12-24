package com.dke.capital_markets.market_data_distribution.repository;

import com.dke.capital_markets.market_data_distribution.domain.FeedLine;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface FeedLineRepository extends JpaRepository<FeedLine, String> {

    /** Row lock: one writer per line, so two ticks can never both claim the same position. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from FeedLine l where l.symbol = :symbol")
    Optional<FeedLine> findForUpdate(String symbol);
}
