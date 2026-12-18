package com.dke.healthcare.prior_authorization.repository;

import com.dke.healthcare.prior_authorization.domain.AuthStatus;
import com.dke.healthcare.prior_authorization.domain.PriorAuthRequest;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PriorAuthRequestRepository extends JpaRepository<PriorAuthRequest, UUID> {

    Optional<PriorAuthRequest> findByIdempotencyKey(String idempotencyKey);

    /** Clinical review work queue: oldest deadline first. */
    List<PriorAuthRequest> findByStatusOrderByDecisionDueAtAsc(AuthStatus status);
}
