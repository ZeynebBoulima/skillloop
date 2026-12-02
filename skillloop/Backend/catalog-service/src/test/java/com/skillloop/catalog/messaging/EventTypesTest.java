package com.skillloop.catalog.messaging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventTypesTest {

    @Test
    void routingKeyIsDotSeparatedLowerCase() {
        assertEquals("skill.published", EventTypes.routingKey(EventTypes.SKILL_PUBLISHED));
        assertEquals("skill.updated", EventTypes.routingKey(EventTypes.SKILL_UPDATED));
        assertEquals("user.suspended", EventTypes.routingKey(EventTypes.USER_SUSPENDED));
        assertEquals("user.deleted", EventTypes.routingKey(EventTypes.USER_DELETED));
    }
}