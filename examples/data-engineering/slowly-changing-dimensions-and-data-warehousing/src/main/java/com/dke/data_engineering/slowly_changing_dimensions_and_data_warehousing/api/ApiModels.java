package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.CustomerVersion;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.LoadRun;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.VersionStatus;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.SaleFactRepository.RegionRevenue;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class ApiModels {

    private ApiModels() {
    }

    /** AS_SOLD uses the region on the sale date, CURRENT the region the customer is in today. */
    public enum RegionView { AS_SOLD, CURRENT }

    public record LoadRequest(@NotNull LocalDate businessDate) {
    }

    public record LoadResponse(Long id, LocalDate businessDate, int customersInserted, int customersVersioned,
                               int customersCorrected, int customersCompleted, int customersInferred,
                               int salesLoaded, int salesSkipped) {
        static LoadResponse from(LoadRun run) {
            return new LoadResponse(run.getId(), run.getBusinessDate(), run.getCustomersInserted(),
                    run.getCustomersVersioned(), run.getCustomersCorrected(), run.getCustomersCompleted(),
                    run.getCustomersInferred(), run.getSalesLoaded(), run.getSalesSkipped());
        }
    }

    public record VersionResponse(Long customerKey, String customerId, String name, String email, String region,
                                  String segment, LocalDate validFrom, LocalDate validTo, VersionStatus status) {
        static VersionResponse from(CustomerVersion v) {
            return new VersionResponse(v.getCustomerKey(), v.getCustomerId(), v.getName(), v.getEmail(), v.getRegion(),
                    v.getSegment(), v.getValidFrom(), v.getValidTo(), v.getStatus());
        }
    }

    public record RevenueResponse(String region, BigDecimal revenue) {
        static RevenueResponse from(RegionRevenue row) {
            return new RevenueResponse(row.getRegion(), row.getRevenue());
        }
    }
}
