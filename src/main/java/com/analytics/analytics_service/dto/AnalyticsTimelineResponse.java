
package com.analytics.analytics_service.dto;

import java.time.LocalDate;
import java.util.List;

public class AnalyticsTimelineResponse {

    private String shortCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<DailyClickCountResponse> dailyClicks;

    public AnalyticsTimelineResponse(
            String shortCode,
            LocalDate startDate,
            LocalDate endDate,
            List<DailyClickCountResponse> dailyClicks) {

        this.shortCode = shortCode;
        this.startDate = startDate;
        this.endDate = endDate;
        this.dailyClicks = dailyClicks;
    }

    public String getShortCode() {
        return shortCode;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public List<DailyClickCountResponse> getDailyClicks() {
        return dailyClicks;
    }
}
