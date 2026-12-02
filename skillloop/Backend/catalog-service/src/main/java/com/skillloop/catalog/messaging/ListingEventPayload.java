package com.skillloop.catalog.messaging;

import com.skillloop.catalog.domain.Listing;

public record ListingEventPayload(
        String listingId,
        String ownerId,
        String skill,
        String categoryId,
        String type,
        String level,
        String mode,
        int priceCredits,
        String campus,
        String language,
        boolean verified,
        String status
) {
    public static ListingEventPayload from(Listing l) {
        return new ListingEventPayload(l.getId(), l.getOwnerId(), l.getSkillName(), l.getCategoryId(),
                l.getType().name(), l.getLevel().name(), l.getMode().name(), l.getPriceCredits(),
                l.getCampus(), l.getLanguage(), l.isVerified(), l.getStatus().name());
    }
}
