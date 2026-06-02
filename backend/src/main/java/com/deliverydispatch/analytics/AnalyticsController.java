package com.deliverydispatch.analytics;

import com.deliverydispatch.shared.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    @GetMapping("/summary")
    ApiResponse<AnalyticsSummary> summary() {
        return ApiResponse.of(new AnalyticsSummary(
                128,
                36,
                412,
                9,
                List.of("delivery_performance", "driver_performance", "warehouse_throughput",
                        "sla_breaches", "cod_settlement", "inventory", "fleet")
        ));
    }

    record AnalyticsSummary(
            int activeOrders,
            int driversOnline,
            int warehouseQueue,
            int slaRisks,
            List<String> availableReports
    ) {
    }
}
