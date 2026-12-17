package com.skillloop.session_service.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public record DemandeDepuisPropositionRequest(
        @NotBlank String propositionMatchingId,
        @Size(max = 150) String titre,
        @Size(max = 1000) String description,
        @NotNull @Future LocalDateTime debut,
        @NotNull LocalDateTime fin
) {}