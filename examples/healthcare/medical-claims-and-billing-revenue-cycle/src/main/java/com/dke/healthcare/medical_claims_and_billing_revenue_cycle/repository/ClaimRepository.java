package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.repository;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Claim;
import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.ClaimStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, String> {

    Optional<Claim> findByEncounterId(String encounterId);

    List<Claim> findByStatusOrderByServiceDate(ClaimStatus status);
}
