
package com.analytics.analytics_service.controller;

import com.analytics.analytics_service.dto.AnalyticsSummaryResponse;
import com.analytics.analytics_service.dto.AnalyticsTimelineResponse;
import com.analytics.analytics_service.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/{shortCode}/summary")
    public AnalyticsSummaryResponse getAnalyticsSummary(
            @PathVariable String shortCode) {

        return analyticsService.getAnalyticsSummary(shortCode);
    }

    @GetMapping("/{shortCode}/timeline")
    public AnalyticsTimelineResponse getAnalyticsTimeline(
            @PathVariable String shortCode,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return analyticsService.getAnalyticsTimeline(
                shortCode,
                startDate,
                endDate
        );
    }
}
