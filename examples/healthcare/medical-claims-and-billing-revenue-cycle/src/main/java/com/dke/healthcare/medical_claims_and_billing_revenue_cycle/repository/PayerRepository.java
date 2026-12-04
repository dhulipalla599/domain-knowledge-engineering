package com.dke.healthcare.medical_claims_and_billing_revenue_cycle.repository;

import com.dke.healthcare.medical_claims_and_billing_revenue_cycle.domain.Payer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayerRepository extends JpaRepository<Payer, String> {
}
