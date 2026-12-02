package com.skillloop.catalog.messaging;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "outbox_events")
public class OutboxEvent {

    @Id
    private String eventId;
    private String topic;
    private String aggregateId;
    private String type;
    private String payload;
    private Instant createdAt;

    @Indexed(expireAfter = "7d")
    private Instant publishedAt;

    private int attempts;

    protected OutboxEvent() {
    }

    public OutboxEvent(String eventId, String topic, String aggregateId, String type, String payload) {
        this.eventId = eventId;
        this.topic = topic;
        this.aggregateId = aggregateId;
        this.type = type;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public void markPublished() {
        this.publishedAt = Instant.now();
    }

    public void incrementAttempts() {
        this.attempts++;
    }

    public String getEventId() { return eventId; }
    public String getTopic() { return topic; }
    public String getAggregateId() { return aggregateId; }
    public String getType() { return type; }
    public String getPayload() { return payload; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public int getAttempts() { return attempts; }
}
