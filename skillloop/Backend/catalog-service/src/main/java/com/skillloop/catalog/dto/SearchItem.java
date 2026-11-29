package com.skillloop.catalog.dto;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;

import java.util.List;

public record SearchItem(
        String listingId,
        String ownerId,
        String skill,
        String title,
        ListingType type,
        SkillLevel level,
        SessionMode mode,
        int priceCredits,
        String campus,
        String language,
        List<String> tags,
        double score,
        boolean verified
) {
    public static SearchItem from(Listing l) {
        return new SearchItem(l.getId(), l.getOwnerId(), l.getSkillName(), l.getTitle(), l.getType(), l.getLevel(),
                l.getMode(), l.getPriceCredits(), l.getCampus(), l.getLanguage(), l.getTags(),
                l.getScore() == null ? 0.0 : l.getScore(), l.isVerified());
    }
}
