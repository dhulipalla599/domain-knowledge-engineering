package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.BronzeRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BronzeRecordRepository extends JpaRepository<BronzeRecord, Long> {

    List<BronzeRecord> findByRunIdOrderByLineNo(Long runId);
}
