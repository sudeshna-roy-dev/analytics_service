
package com.analytics.analytics_service.consumer;

import com.analytics.analytics_service.event.ClickEvent;
import com.analytics.analytics_service.repository.ClickEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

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
            System.out.println(
                    "Click event saved: " + clickEvent.getEventId()
            );
        } else {
            System.out.println(
                    "Duplicate event ignored: " + clickEvent.getEventId()
            );
        }
    }
}