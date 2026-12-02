package com.skillloop.catalog.messaging;

import java.util.Locale;

public final class EventTypes {

    public static final String SKILL_PUBLISHED = "SkillPublished";
    public static final String SKILL_UPDATED = "SkillUpdated";
    public static final String USER_SUSPENDED = "UserSuspended";
    public static final String USER_DELETED = "UserDeleted";

    private EventTypes() {
    }

    public static String routingKey(String eventType) {
        if (eventType == null) {
            return null;
        }
        return eventType
                .replaceAll("([a-z0-9])([A-Z])", "$1.$2")
                .replace('_', '.')
                .toLowerCase(Locale.ROOT);
    }
}