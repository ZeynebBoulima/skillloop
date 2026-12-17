package com.skillloop.session_service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ModifierSeanceRequest(
        @NotBlank @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @NotNull @Future LocalDateTime debut,
        @NotNull LocalDateTime fin
) {}
