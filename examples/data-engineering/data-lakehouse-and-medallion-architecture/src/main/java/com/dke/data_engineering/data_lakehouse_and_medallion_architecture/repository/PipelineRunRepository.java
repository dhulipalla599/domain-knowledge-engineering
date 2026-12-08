package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.PipelineRun;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PipelineRunRepository extends JpaRepository<PipelineRun, Long> {

    Optional<PipelineRun> findByBatchId(String batchId);

    List<PipelineRun> findAllByOrderByIdDesc();
}
