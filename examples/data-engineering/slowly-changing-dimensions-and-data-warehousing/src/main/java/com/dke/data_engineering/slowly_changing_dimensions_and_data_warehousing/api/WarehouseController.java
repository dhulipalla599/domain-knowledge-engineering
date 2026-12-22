package com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api;

import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api.ApiModels.LoadRequest;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api.ApiModels.LoadResponse;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api.ApiModels.RegionView;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api.ApiModels.RevenueResponse;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.api.ApiModels.VersionResponse;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.CustomerVersionRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.LoadRunRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.repository.SaleFactRepository;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.WarehouseException;
import com.dke.data_engineering.slowly_changing_dimensions_and_data_warehousing.service.WarehouseLoadService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class WarehouseController {

    private final WarehouseLoadService loads;
    private final LoadRunRepository runs;
    private final CustomerVersionRepository versions;
    private final SaleFactRepository sales;

    public WarehouseController(WarehouseLoadService loads, LoadRunRepository runs,
                               CustomerVersionRepository versions, SaleFactRepository sales) {
        this.loads = loads;
        this.runs = runs;
        this.versions = versions;
        this.sales = sales;
    }

    @PostMapping("/loads")
    @ResponseStatus(HttpStatus.CREATED)
    public LoadResponse load(@Valid @RequestBody LoadRequest request) {
        return LoadResponse.from(loads.load(request.businessDate()));
    }

    @GetMapping("/loads")
    public List<LoadResponse> loads() {
        return runs.findAllByOrderByBusinessDateDesc().stream().map(LoadResponse::from).toList();
    }

    @GetMapping("/customers/{customerId}/history")
    public List<VersionResponse> history(@PathVariable String customerId) {
        List<VersionResponse> history = versions.findByCustomerIdOrderByValidFrom(customerId).stream()
                .map(VersionResponse::from).toList();
        if (history.isEmpty()) {
            throw unknownCustomer(customerId);
        }
        return history;
    }

    @GetMapping("/customers/{customerId}")
    public VersionResponse asOf(@PathVariable String customerId, @RequestParam LocalDate asOf) {
        return versions.findAsOf(customerId, asOf).map(VersionResponse::from)
                .orElseThrow(() -> unknownCustomer(customerId));
    }

    @GetMapping("/reports/revenue-by-region")
    public List<RevenueResponse> revenueByRegion(@RequestParam(defaultValue = "AS_SOLD") RegionView view) {
        var rows = view == RegionView.AS_SOLD ? sales.revenueAsSold() : sales.revenueByCurrentRegion();
        return rows.stream().map(RevenueResponse::from).toList();
    }

    private static WarehouseException unknownCustomer(String customerId) {
        return new WarehouseException(HttpStatus.NOT_FOUND, "Unknown customer " + customerId);
    }
}
