package com.skillloop.catalog.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class UserEventsConsumer {

    private final UserEventHandler handler;

    public UserEventsConsumer(UserEventHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = "${catalog.rabbit.user-queue}")
    public void onMessage(Message message) {
        handler.handle(new String(message.getBody(), StandardCharsets.UTF_8));
    }
}