package com.dke.data_engineering.data_lakehouse_and_medallion_architecture.repository;

import com.dke.data_engineering.data_lakehouse_and_medallion_architecture.domain.SilverSale;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SilverSaleRepository extends JpaRepository<SilverSale, String> {

    List<SilverSale> findByBusinessDate(LocalDate businessDate);
}
