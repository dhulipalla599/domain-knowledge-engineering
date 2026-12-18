package com.dke.healthcare.prior_authorization.repository;

import com.dke.healthcare.prior_authorization.domain.CoveragePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoveragePolicyRepository extends JpaRepository<CoveragePolicy, String> {
}
