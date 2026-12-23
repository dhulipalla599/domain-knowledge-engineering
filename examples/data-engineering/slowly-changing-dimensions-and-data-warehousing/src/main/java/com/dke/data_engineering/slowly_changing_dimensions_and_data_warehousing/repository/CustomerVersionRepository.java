package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.CustomerVersion;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerVersionRepository extends JpaRepository<CustomerVersion, Long> {

    List<CustomerVersion> findByCustomerIdOrderByValidFrom(String customerId);

    /** valid_from is inclusive and valid_to exclusive, so at most one version matches any date. */
    @Query("""
            select v from CustomerVersion v
            where v.customerId = :customerId and v.validFrom <= :date and v.validTo > :date""")
    Optional<CustomerVersion> findAsOf(String customerId, LocalDate date);
}
