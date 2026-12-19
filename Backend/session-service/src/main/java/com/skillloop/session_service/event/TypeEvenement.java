package com.skillloop.session_service.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TypeEvenement {
    SESSION_TERMINEE("SessionTerminee", "session.terminee"),
    SESSION_ANNULEE("SessionAnnulee", "session.annulee");

    private final String nom;
    private final String routingKey;
}