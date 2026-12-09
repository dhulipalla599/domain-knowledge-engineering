package com.dke.insurance.first_notice_of_loss_and_claims_processing.repository;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Claim;
import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.ClaimStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByIdempotencyKey(String idempotencyKey);

    boolean existsByPolicyNumberAndLossDateAndPerilAndStatusNotIn(
            String policyNumber, LocalDate lossDate, String peril, Collection<ClaimStatus> statuses);

    List<Claim> findByStatusOrderByIdAsc(ClaimStatus status);
}
