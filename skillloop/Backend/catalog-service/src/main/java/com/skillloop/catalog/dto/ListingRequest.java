package com.skillloop.catalog.dto;

import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ListingRequest(
        @NotNull ListingType type,
        @NotBlank @Size(max = 80) String skillName,
        @NotBlank String categoryId,
        @NotBlank @Size(min = 3, max = 120) String title,
        @Size(max = 2000) String description,
        @Size(max = 10) List<@NotBlank @Size(max = 30) String> tags,
        @NotNull SkillLevel level,
        @NotNull SessionMode mode,
        @NotNull @Min(1) @Max(20) Integer priceCredits,
        @NotBlank @Size(max = 80) String campus,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "code langue a 2 lettres (ex. fr, en)") String language
) {
}
