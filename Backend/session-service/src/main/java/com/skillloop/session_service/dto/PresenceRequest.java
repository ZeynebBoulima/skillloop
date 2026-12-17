package com.skillloop.session_service.dto;

import jakarta.validation.constraints.NotBlank;

public record PresenceRequest(@NotBlank String utilisateurId) {}