package com.skillloop.catalog.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.repository.OutboxRepository;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;


@Service
public class OutboxService {

    private final OutboxRepository outbox;
    private final ObjectMapper mapper;
    private final String skillTopic;

    public OutboxService(OutboxRepository outbox, ObjectMapper mapper,
                         @Value("${catalog.topics.skill-events}") String skillTopic) {
        this.outbox = outbox;
        this.mapper = mapper;
        this.skillTopic = skillTopic;
    }

    public void recordSkillEvent(String type, Listing listing) {
        String eventId = UUID.randomUUID().toString();
        String correlationId = MDC.get("correlationId");
        EventEnvelope envelope = new EventEnvelope(eventId, type, 1, Instant.now(), listing.getId(),
                correlationId != null ? correlationId : UUID.randomUUID().toString(),
                ListingEventPayload.from(listing));
        try {
            outbox.save(new OutboxEvent(eventId, skillTopic, listing.getId(), type, mapper.writeValueAsString(envelope)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Serialisation de l'evenement " + type + " impossible", e);
        }
    }
}
