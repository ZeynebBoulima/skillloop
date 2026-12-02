package com.skillloop.catalog.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Bean
    TopicExchange skillEventsExchange(@Value("${catalog.rabbit.skill-exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    TopicExchange userEventsExchange(@Value("${catalog.rabbit.user-exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange(@Value("${catalog.rabbit.dead-letter-exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    Queue userEventsQueue(@Value("${catalog.rabbit.user-queue}") String name,
                          @Value("${catalog.rabbit.dead-letter-exchange}") String deadLetterExchange) {
        return QueueBuilder.durable(name)
                .withArgument("x-dead-letter-exchange", deadLetterExchange)
                .withArgument("x-dead-letter-routing-key", name + ".dlq")
                .build();
    }

    @Bean
    Queue userEventsDeadLetterQueue(@Value("${catalog.rabbit.user-queue}") String name) {
        return QueueBuilder.durable(name + ".dlq").build();
    }

    @Bean
    Binding userEventsBinding(Queue userEventsQueue, TopicExchange userEventsExchange,
                              @Value("${catalog.rabbit.user-binding-key}") String bindingKey) {
        return BindingBuilder.bind(userEventsQueue).to(userEventsExchange).with(bindingKey);
    }

    @Bean
    Binding userEventsDeadLetterBinding(Queue userEventsDeadLetterQueue, DirectExchange deadLetterExchange,
                                        @Value("${catalog.rabbit.user-queue}") String name) {
        return BindingBuilder.bind(userEventsDeadLetterQueue).to(deadLetterExchange).with(name + ".dlq");
    }
}