package com.skillloop.catalog.dto;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;

import java.time.Instant;
import java.util.List;

public record ListingResponse(
        String listingId,
        String ownerId,
        ListingType type,
        String skill,
        String categoryId,
        String title,
        String description,
        List<String> tags,
        SkillLevel level,
        SessionMode mode,
        int priceCredits,
        String campus,
        String language,
        ListingStatus status,
        boolean verified,
        Instant createdAt,
        Instant updatedAt,
        Instant publishedAt
) {
    public static ListingResponse from(Listing l) {
        return new ListingResponse(l.getId(), l.getOwnerId(), l.getType(), l.getSkillName(), l.getCategoryId(),
                l.getTitle(), l.getDescription(), l.getTags(), l.getLevel(), l.getMode(), l.getPriceCredits(),
                l.getCampus(), l.getLanguage(), l.getStatus(), l.isVerified(),
                l.getCreatedAt(), l.getUpdatedAt(), l.getPublishedAt());
    }
}
