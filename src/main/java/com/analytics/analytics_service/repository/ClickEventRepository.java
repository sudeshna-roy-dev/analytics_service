package com.analytics.analytics_service.repository;

import com.analytics.analytics_service.entity.ClickEventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClickEventRepository extends JpaRepository<ClickEventEntity, UUID> {

    boolean existsById(UUID eventId);

    Page<ClickEventEntity> findByShortCodeOrderByClickedAtDesc(
            String shortCode,
            Pageable pageable
    );

    long countByShortCode(String shortCode);


    @Query(value = """
    SELECT
        CAST(clicked_at AT TIME ZONE 'UTC' AS date) AS date,
        COUNT(*) AS clicks
    FROM click_events
    WHERE short_code = :shortCode
      AND clicked_at >= :startDateTime
      AND clicked_at < :endDateTime
    GROUP BY CAST(clicked_at AT TIME ZONE 'UTC' AS date)
    ORDER BY date
    """, nativeQuery = true)
    List<DailyClickCountProjection> findDailyClicks(
            @Param("shortCode") String shortCode,
            @Param("startDateTime") Instant startDateTime,
            @Param("endDateTime") Instant endDateTime
    );

}