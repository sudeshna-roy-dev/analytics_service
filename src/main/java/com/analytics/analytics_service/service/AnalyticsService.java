
package com.analytics.analytics_service.service;

import com.analytics.analytics_service.dto.AnalyticsSummaryResponse;
import com.analytics.analytics_service.repository.ClickEventRepository;
import org.springframework.stereotype.Service;

import com.analytics.analytics_service.dto.AnalyticsTimelineResponse;
import com.analytics.analytics_service.dto.DailyClickCountResponse;
import com.analytics.analytics_service.repository.DailyClickCountProjection;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(ClickEventRepository clickEventRepository) {
        this.clickEventRepository = clickEventRepository;
    }

    public AnalyticsSummaryResponse getAnalyticsSummary(String shortCode) {

        long totalClicks = clickEventRepository.countByShortCode(shortCode);

        return new AnalyticsSummaryResponse(shortCode, totalClicks);
    }


    public AnalyticsTimelineResponse getAnalyticsTimeline(
            String shortCode,
            LocalDate startDate,
            LocalDate endDate) {

        Instant startDateTime = startDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant endDateTime = endDate
                .plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        List<DailyClickCountProjection> results =
                clickEventRepository.findDailyClicks(
                        shortCode,
                        startDateTime,
                        endDateTime
                );

        Map<LocalDate, Long> clicksByDate = new HashMap<>();

        for (DailyClickCountProjection result : results) {
            clicksByDate.put(result.getDate(), result.getClicks());
        }

        List<DailyClickCountResponse> dailyClicks = new ArrayList<>();

        LocalDate currentDate = startDate;

        while (!currentDate.isAfter(endDate)) {

            long clicks = clicksByDate.getOrDefault(currentDate, 0L);

            dailyClicks.add(new DailyClickCountResponse(currentDate, clicks));

            currentDate = currentDate.plusDays(1);
        }

        return new AnalyticsTimelineResponse(
                shortCode,
                startDate,
                endDate,
                dailyClicks
        );
    }

}
