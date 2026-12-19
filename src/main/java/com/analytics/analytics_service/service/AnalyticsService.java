
package com.analytics.analytics_service.service;

import com.analytics.analytics_service.dto.AnalyticsSummaryResponse;
import com.analytics.analytics_service.dto.AnalyticsTimelineResponse;
import com.analytics.analytics_service.dto.DailyClickCountResponse;
import com.analytics.analytics_service.exception.InvalidAnalyticsRequestException;
import com.analytics.analytics_service.repository.ClickEventRepository;
import com.analytics.analytics_service.repository.DailyClickCountProjection;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class AnalyticsService {

    private static final String SHORT_CODE_PATTERN = "[A-Za-z0-9]{8}";

    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(ClickEventRepository clickEventRepository) {
        this.clickEventRepository = clickEventRepository;
    }

    public AnalyticsSummaryResponse getAnalyticsSummary(String shortCode) {

        validateShortCode(shortCode);

        long totalClicks = clickEventRepository.countByShortCode(shortCode);

        return new AnalyticsSummaryResponse(shortCode, totalClicks);
    }

    public AnalyticsTimelineResponse getAnalyticsTimeline(
            String shortCode,
            LocalDate startDate,
            LocalDate endDate) {

        validateShortCode(shortCode);
        validateDateRange(startDate, endDate);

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

    private void validateShortCode(String shortCode) {

        if (shortCode == null || !shortCode.matches(SHORT_CODE_PATTERN)) {
            throw new InvalidAnalyticsRequestException(
                    "Short code must contain exactly 8 alphanumeric characters."
            );
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new InvalidAnalyticsRequestException(
                    "Both startDate and endDate are required."
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new InvalidAnalyticsRequestException(
                    "startDate cannot be after endDate."
            );
        }

        if (startDate.equals(LocalDate.MAX)) {
            throw new InvalidAnalyticsRequestException(
                    "startDate is outside the supported range."
            );
        }

        if (endDate.equals(LocalDate.MAX)) {
            throw new InvalidAnalyticsRequestException(
                    "endDate is outside the supported range."
            );
        }

    }
}