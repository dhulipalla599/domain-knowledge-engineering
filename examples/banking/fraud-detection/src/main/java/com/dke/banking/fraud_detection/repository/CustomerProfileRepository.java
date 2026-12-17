package com.dke.banking.fraud_detection.repository;

import com.dke.banking.fraud_detection.domain.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, String> {
}
