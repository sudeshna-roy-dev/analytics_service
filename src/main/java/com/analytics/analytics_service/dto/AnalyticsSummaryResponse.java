
package com.analytics.analytics_service.dto;

public class AnalyticsSummaryResponse {

    private String shortCode;
    private long totalClicks;

    public AnalyticsSummaryResponse(String shortCode, long totalClicks) {
        this.shortCode = shortCode;
        this.totalClicks = totalClicks;
    }

    public String getShortCode() {
        return shortCode;
    }

    public long getTotalClicks() {
        return totalClicks;
    }
}
