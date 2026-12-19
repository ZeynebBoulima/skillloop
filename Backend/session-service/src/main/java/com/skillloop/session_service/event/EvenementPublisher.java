package com.skillloop.session_service.event;

import com.skillloop.session_service.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class EvenementPublisher {

    private final RabbitTemplate rabbitTemplate;

    // Appelé seulement APRÈS l'enregistrement en base : pas d'annonce pour une séance non sauvegardée
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(SessionEvenement evenement) {
        try {
            Message message = MessageBuilder
                    .withBody(evenement.toJson().getBytes(StandardCharsets.UTF_8))
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .setMessageId(evenement.eventId())
                    .build();
            rabbitTemplate.send(RabbitConfig.EXCHANGE, evenement.routingKey(), message);
            log.info("Événement {} publié (séance {})", evenement.type(), evenement.sessionId());
        } catch (Exception e) {
            // La séance est déjà enregistrée : on ne fait pas échouer la requête
            log.error("Échec de publication de {} (séance {}) : {}",
                    evenement.type(), evenement.sessionId(), e.getMessage());
        }
    }
}