package com.dke.telecom.network_provisioning.repository;

import com.dke.telecom.network_provisioning.domain.ProvisioningOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProvisioningOrderRepository extends JpaRepository<ProvisioningOrder, String> {

    Optional<ProvisioningOrder> findByExternalOrderId(String externalOrderId);
}
