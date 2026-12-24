package com.dke.capital_markets.market_data_distribution.repository;

import com.dke.capital_markets.market_data_distribution.domain.Entitlement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntitlementRepository extends JpaRepository<Entitlement, Long> {

    List<Entitlement> findByClientIdAndExchange(String clientId, String exchange);
}
