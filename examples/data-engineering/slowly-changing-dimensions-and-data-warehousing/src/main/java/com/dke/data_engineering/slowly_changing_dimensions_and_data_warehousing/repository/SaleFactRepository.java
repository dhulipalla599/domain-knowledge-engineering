package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.SaleFact;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SaleFactRepository extends JpaRepository<SaleFact, String> {

    interface RegionRevenue {
        String getRegion();
        BigDecimal getRevenue();
    }

    /** Region as it was on the day of each sale: join on the surrogate key. */
    @Query("""
            select v.region as region, sum(f.amount) as revenue
            from SaleFact f join CustomerVersion v on v.customerKey = f.customerKey
            group by v.region order by v.region""")
    List<RegionRevenue> revenueAsSold();

    /** Region the customer is in today: go through the business key to the open version. */
    @Query("""
            select c.region as region, sum(f.amount) as revenue
            from SaleFact f
            join CustomerVersion v on v.customerKey = f.customerKey
            join CustomerVersion c on c.customerId = v.customerId and c.status <> VersionStatus.EXPIRED
            group by c.region order by c.region""")
    List<RegionRevenue> revenueByCurrentRegion();
}
