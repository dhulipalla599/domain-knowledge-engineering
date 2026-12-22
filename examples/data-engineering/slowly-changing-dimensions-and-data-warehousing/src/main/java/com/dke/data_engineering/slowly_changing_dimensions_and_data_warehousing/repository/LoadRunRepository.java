package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.LoadRun;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoadRunRepository extends JpaRepository<LoadRun, Long> {

    boolean existsByBusinessDate(LocalDate businessDate);

    Optional<LoadRun> findTopByOrderByBusinessDateDesc();

    List<LoadRun> findAllByOrderByBusinessDateDesc();
}
