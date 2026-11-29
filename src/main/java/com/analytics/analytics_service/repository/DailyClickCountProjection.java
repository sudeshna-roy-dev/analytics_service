package com.analytics.analytics_service.repository;

import java.time.LocalDate;

public interface DailyClickCountProjection {

    LocalDate getDate();

    Long getClicks();
}