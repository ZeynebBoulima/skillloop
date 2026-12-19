package esprit.tn.skilloop.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    TopicExchange sessionEventsExchange(
            @Value("${app.rabbitmq.session-completed.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    Queue sessionCompletedQueue(
            @Value("${app.rabbitmq.session-completed.queue}") String queueName,
            @Value("${app.rabbitmq.dead-letter.exchange}") String deadLetterExchange,
            @Value("${app.rabbitmq.dead-letter.routing-key}") String deadLetterRoutingKey) {
        return QueueBuilder.durable(queueName)
                .deadLetterExchange(deadLetterExchange)
                .deadLetterRoutingKey(deadLetterRoutingKey)
                .build();
    }

    @Bean
    Binding sessionCompletedBinding(
            @Qualifier("sessionCompletedQueue") Queue sessionCompletedQueue,
            TopicExchange sessionEventsExchange,
            @Value("${app.rabbitmq.session-completed.routing-key}") String routingKey) {
        return BindingBuilder.bind(sessionCompletedQueue).to(sessionEventsExchange).with(routingKey);
    }

    @Bean
    DirectExchange reputationDeadLetterExchange(
            @Value("${app.rabbitmq.dead-letter.exchange}") String exchangeName) {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    Queue sessionCompletedDeadLetterQueue(
            @Value("${app.rabbitmq.dead-letter.queue}") String queueName) {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    Binding sessionCompletedDeadLetterBinding(
            @Qualifier("sessionCompletedDeadLetterQueue") Queue sessionCompletedDeadLetterQueue,
            DirectExchange reputationDeadLetterExchange,
            @Value("${app.rabbitmq.dead-letter.routing-key}") String routingKey) {
        return BindingBuilder.bind(sessionCompletedDeadLetterQueue)
                .to(reputationDeadLetterExchange)
                .with(routingKey);
    }

    @Bean
    MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
