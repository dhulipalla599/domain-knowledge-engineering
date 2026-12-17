package com.dke.banking.fraud_detection.repository;

import com.dke.banking.fraud_detection.domain.AlertStatus;
import com.dke.banking.fraud_detection.domain.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {

    List<FraudAlert> findByStatusOrderByRiskScoreDesc(AlertStatus status);
}
