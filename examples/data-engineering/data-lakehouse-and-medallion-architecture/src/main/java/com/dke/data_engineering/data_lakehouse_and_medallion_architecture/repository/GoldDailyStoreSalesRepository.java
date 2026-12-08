package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.GoldDailyStoreSales;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GoldDailyStoreSalesRepository extends JpaRepository<GoldDailyStoreSales, Long> {

    List<GoldDailyStoreSales> findByBusinessDateOrderByStoreId(LocalDate businessDate);

    /** Bulk delete runs immediately, so the rebuilt rows never clash with the old ones. */
    @Modifying
    @Query("delete from GoldDailyStoreSales g where g.businessDate = :date")
    void deleteBusinessDate(@Param("date") LocalDate date);
}
