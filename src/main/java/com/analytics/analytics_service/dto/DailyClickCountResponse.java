
package com.analytics.analytics_service.dto;

import java.time.LocalDate;

public class DailyClickCountResponse {

    private LocalDate date;
    private long clicks;

    public DailyClickCountResponse(LocalDate date, long clicks) {
        this.date = date;
        this.clicks = clicks;
    }

    public LocalDate getDate() {
        return date;
    }

    public long getClicks() {
        return clicks;
    }
}
