
package com.analytics.analytics_service.repository;

import com.analytics.analytics_service.entity.ClickEventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClickEventRepository extends JpaRepository<ClickEventEntity, UUID> {

    Page<ClickEventEntity> findByShortCodeOrderByClickedAtDesc(
            String shortCode,
            Pageable pageable
    );

    long countByShortCode(String shortCode);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO click_events
            (event_id, short_code, clicked_at, source, medium, campaign)
        VALUES
            (:eventId, :shortCode, :clickedAt, :source, :medium, :campaign)
        ON CONFLICT (event_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("eventId") UUID eventId,
            @Param("shortCode") String shortCode,
            @Param("clickedAt") Instant clickedAt,
            @Param("source") String source,
            @Param("medium") String medium,
            @Param("campaign") String campaign
    );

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