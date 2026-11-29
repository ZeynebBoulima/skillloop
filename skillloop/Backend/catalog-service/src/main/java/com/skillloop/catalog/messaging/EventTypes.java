package com.skillloop.catalog.messaging;

public final class EventTypes {

    public static final String SKILL_PUBLISHED = "SkillPublished";
    public static final String SKILL_UPDATED = "SkillUpdated";
    public static final String USER_SUSPENDED = "UserSuspended";
    public static final String USER_DELETED = "UserDeleted";

    private EventTypes() {
    }
}
