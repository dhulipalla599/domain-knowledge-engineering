package com.dke.insurance.claims_fraud_detection.repository;

import com.dke.insurance.claims_fraud_detection.domain.FraudScreening;
import com.dke.insurance.claims_fraud_detection.domain.ScreeningStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudScreeningRepository extends JpaRepository<FraudScreening, Long> {

    Optional<FraudScreening> findByClaimNumber(String claimNumber);

    /** The simplest network link: has a different claimant been paid into this account? */
    boolean existsByPayoutAccountTokenAndClaimantIdNot(String payoutAccountToken, String claimantId);

    /** Investigator work queue, highest score first. */
    List<FraudScreening> findByStatusOrderByScoreDescIdAsc(ScreeningStatus status);
}
