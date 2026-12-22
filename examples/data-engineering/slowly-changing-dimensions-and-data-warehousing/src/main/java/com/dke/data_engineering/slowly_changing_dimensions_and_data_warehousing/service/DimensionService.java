package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.CustomerVersion;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.CustomerInferred;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.CustomerVersioned;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration.SourceExtract.CustomerRow;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.CustomerVersionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/** The slowly changing dimension rules for dim_customer. */
@Service
public class DimensionService {

    public enum Change { INSERTED, VERSIONED, CORRECTED, COMPLETED, UNCHANGED }

    private final CustomerVersionRepository versions;
    private final ApplicationEventPublisher events;

    public DimensionService(CustomerVersionRepository versions, ApplicationEventPublisher events) {
        this.versions = versions;
        this.events = events;
    }

    public Change apply(CustomerRow row, LocalDate effectiveDate) {
        List<CustomerVersion> history = versions.findByCustomerIdOrderByValidFrom(row.customerId());
        if (history.isEmpty()) {
            versions.save(CustomerVersion.first(row.customerId(), row.name(), row.email(), row.region(), row.segment()));
            return Change.INSERTED;
        }

        CustomerVersion open = history.getLast();
        if (open.isInferred()) {
            open.complete(row.name(), row.email(), row.region(), row.segment());
            return Change.COMPLETED;
        }

        // Type 1: contact details are corrected on every version, no history kept.
        boolean contactChanged = !open.hasSameContact(row.name(), row.email());
        if (contactChanged) {
            history.forEach(version -> version.correct(row.name(), row.email()));
        }

        // Type 2: a change of region or segment closes the open version and starts a new one.
        if (!open.hasSameTrackedAttributes(row.region(), row.segment())) {
            CustomerVersion next = open.supersede(row.region(), row.segment(), effectiveDate);
            versions.saveAndFlush(open); // close the old row first: only one version may be open
            versions.save(next);
            events.publishEvent(new CustomerVersioned(
                    row.customerId(), open.getCustomerKey(), next.getCustomerKey(), effectiveDate));
            return Change.VERSIONED;
        }
        return contactChanged ? Change.CORRECTED : Change.UNCHANGED;
    }

    /** Finds the version valid on the sale date, or creates a placeholder for a customer not seen yet. */
    public CustomerVersion resolve(String customerId, LocalDate saleDate) {
        return versions.findAsOf(customerId, saleDate).orElseGet(() -> {
            CustomerVersion placeholder = versions.save(CustomerVersion.inferred(customerId));
            events.publishEvent(new CustomerInferred(customerId, placeholder.getCustomerKey()));
            return placeholder;
        });
    }
}
