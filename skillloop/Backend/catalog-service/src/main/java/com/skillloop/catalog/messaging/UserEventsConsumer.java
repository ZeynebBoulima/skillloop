package com.skillloop.catalog.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class UserEventsConsumer {

    private final UserEventHandler handler;

    public UserEventsConsumer(UserEventHandler handler) {
        this.handler = handler;
    }

    @KafkaListener(topics = "${catalog.topics.user-events}")
    public void onMessage(String message) {
        handler.handle(message);
    }
}
