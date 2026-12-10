package com.dke.capital_markets.portfolio_accounting_and_positions.repository;

import com.dke.capital_markets.portfolio_accounting_and_positions.domain.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioRepository extends JpaRepository<Portfolio, String> {
}
