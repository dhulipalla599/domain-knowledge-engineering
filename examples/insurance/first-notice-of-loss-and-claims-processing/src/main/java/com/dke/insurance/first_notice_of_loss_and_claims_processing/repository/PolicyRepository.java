package com.dke.insurance.first_notice_of_loss_and_claims_processing.repository;

import com.dke.insurance.first_notice_of_loss_and_claims_processing.domain.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyRepository extends JpaRepository<Policy, String> {
}
