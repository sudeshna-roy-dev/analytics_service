package com.analytics.analytics_service.consumer;

import com.analytics.analytics_service.event.ClickEvent;
import com.analytics.analytics_service.repository.ClickEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ClickEventConsumer {

    private final ClickEventRepository clickEventRepository;

    public ClickEventConsumer(ClickEventRepository clickEventRepository) {
        this.clickEventRepository = clickEventRepository;
    }

    @KafkaListener(
            topics = "url-click-events",
            groupId = "analytics-group"
    )
    public void consume(ClickEvent clickEvent) {

        int inserted = clickEventRepository.insertIfAbsent(
                clickEvent.getEventId(),
                clickEvent.getShortCode(),
                clickEvent.getClickedAt(),
                clickEvent.getSource(),
                clickEvent.getMedium(),
                clickEvent.getCampaign()
        );

        if (inserted == 1) {
            log.info("Click event saved: {}", clickEvent.getEventId());
        } else {
            log.info("Duplicate event ignored: {}", clickEvent.getEventId());
        }
    }
}