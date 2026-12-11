package com.dke.retail.loyalty_program.repository;

import com.dke.retail.loyalty_program.domain.Redemption;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RedemptionRepository extends JpaRepository<Redemption, String> {

    Optional<Redemption> findByOrderId(String orderId);
}
