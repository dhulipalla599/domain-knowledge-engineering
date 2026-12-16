package com.dke.airline.irregular_operations_irops_and_rebooking.repository;

import com.dke.airline.irregular_operations_irops_and_rebooking.domain.RebookingCase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RebookingCaseRepository extends JpaRepository<RebookingCase, Long> {

    List<RebookingCase> findByOriginalFlightNumberOrderByIdAsc(String originalFlightNumber);

    boolean existsByRecordLocatorAndOriginalFlightNumber(String recordLocator, String originalFlightNumber);
}
