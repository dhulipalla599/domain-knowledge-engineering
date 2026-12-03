package com.dke.banking.loan_origination.repository;

import com.dke.banking.loan_origination.domain.LoanApplication;
import com.dke.banking.loan_origination.domain.LoanStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {

    Optional<LoanApplication> findByIdempotencyKey(String idempotencyKey);

    boolean existsByApplicantIdAndStatusIn(String applicantId, Collection<LoanStatus> statuses);

    List<LoanApplication> findByApplicantIdOrderBySubmittedAtDesc(String applicantId);
}
