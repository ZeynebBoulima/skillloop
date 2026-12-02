package com.skillloop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SkillRequest(
        @NotBlank @Pattern(regexp = "^[a-z0-9-]{2,40}$", message = "identifiant en minuscules, chiffres et tirets") String id,
        @NotBlank @Size(max = 80) String name,
        @NotBlank String categoryId,
        String parentId
) {
}
