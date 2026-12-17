package com.dke.banking.fraud_detection.repository;

import com.dke.banking.fraud_detection.domain.Screening;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ScreeningRepository extends JpaRepository<Screening, UUID> {

    Optional<Screening> findByTransactionId(String transactionId);

    /** Velocity feature: how many payments this customer made inside the window. */
    long countByCustomerIdAndOccurredAtBetween(String customerId, Instant from, Instant to);
}
