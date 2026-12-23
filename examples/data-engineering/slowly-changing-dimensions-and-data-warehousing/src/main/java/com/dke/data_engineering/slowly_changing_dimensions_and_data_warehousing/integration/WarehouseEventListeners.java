package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.integration;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.CustomerInferred;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.CustomerVersioned;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.domain.WarehouseEvents.LoadCompleted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Stand-ins for the Kafka consumers. They run inside the load transaction and only log. */
@Component
public class WarehouseEventListeners {

    private static final Logger log = LoggerFactory.getLogger(WarehouseEventListeners.class);

    @EventListener
    public void onCustomerVersioned(CustomerVersioned event) {
        log.info("dw.customer.versioned customer={} key {} -> {} from {}",
                event.customerId(), event.previousKey(), event.customerKey(), event.validFrom());
    }

    @EventListener
    public void onCustomerInferred(CustomerInferred event) {
        log.warn("dw.customer.inferred customer={} key={}: sale arrived before the customer record",
                event.customerId(), event.customerKey());
    }

    @EventListener
    public void onLoadCompleted(LoadCompleted event) {
        log.info("dw.load.completed run={} date={} sales={}: refreshing dashboards",
                event.runId(), event.businessDate(), event.salesLoaded());
    }
}
