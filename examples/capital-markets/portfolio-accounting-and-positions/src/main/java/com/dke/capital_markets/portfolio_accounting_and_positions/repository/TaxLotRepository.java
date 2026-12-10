package com.dke.capital_markets.portfolio_accounting_and_positions.repository;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.TaxLot;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface TaxLotRepository extends JpaRepository<TaxLot, Long> {

    /** Open lots for one holding, oldest first (FIFO), locked so two sells cannot relieve the same lot. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select l from TaxLot l
            where l.portfolioCode = :portfolio and l.symbol = :symbol and l.remainingQuantity > 0
            order by l.openDate asc, l.id asc""")
    List<TaxLot> findOpenLotsForUpdate(String portfolio, String symbol);

    @Query("""
            select l from TaxLot l
            where l.portfolioCode = :portfolio and l.remainingQuantity > 0
            order by l.symbol asc, l.openDate asc, l.id asc""")
    List<TaxLot> findOpenLots(String portfolio);

    Optional<TaxLot> findByOpenTransactionId(Long transactionId);
}
