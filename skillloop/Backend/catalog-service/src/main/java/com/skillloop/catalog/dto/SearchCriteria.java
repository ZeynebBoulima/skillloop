package com.skillloop.catalog.dto;

import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SearchCriteria(
        @Size(max = 100) String q,
        String skill,
        String categoryId,
        ListingType type,
        SkillLevel level,
        SessionMode mode,
        String campus,
        String language,
        @Min(1) Integer minPrice,
        @Min(1) Integer maxPrice,
        Boolean verifiedOnly,
        @Pattern(regexp = "relevance|recent|price_asc|price_desc") String sort,
        @Min(0) Integer page,
        @Min(1) @Max(50) Integer size
) {
    public SearchCriteria {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
        sort = sort == null ? "relevance" : sort;
    }
}
