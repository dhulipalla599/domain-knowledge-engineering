package com.dke.capital_markets.portfolio_accounting_and_positions.repository;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.PortfolioTransaction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<PortfolioTransaction, Long> {

    Optional<PortfolioTransaction> findByExternalId(String externalId);

    List<PortfolioTransaction> findByPortfolioCodeOrderByIdAsc(String portfolioCode);
}
