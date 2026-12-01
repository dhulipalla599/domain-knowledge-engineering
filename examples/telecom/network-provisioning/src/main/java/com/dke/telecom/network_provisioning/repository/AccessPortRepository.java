package com.dke.telecom.network_provisioning.repository;

import com.dke.telecom.network_provisioning.domain.AccessPort;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AccessPortRepository extends JpaRepository<AccessPort, String> {

    boolean existsByExchangeCode(String exchangeCode);

    /** Row lock so two concurrent orders cannot grab the same free port. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccessPort> findFirstByExchangeCodeAndAssignedOrderIdIsNullAndMaxBandwidthMbpsGreaterThanEqualOrderByPortIdAsc(
            String exchangeCode, int bandwidthMbps);
}
