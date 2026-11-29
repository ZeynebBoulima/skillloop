package com.skillloop.catalog.messaging;

import java.time.Instant;

public record EventEnvelope(
        String eventId,
        String type,
        int version,
        Instant occurredAt,
        String aggregateId,
        String correlationId,
        Object payload
) {
}
