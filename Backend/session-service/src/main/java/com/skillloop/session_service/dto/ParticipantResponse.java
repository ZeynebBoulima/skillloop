package com.skillloop.session_service.dto;

import com.skillloop.session_service.entity.ConfirmationSession;

public record ParticipantResponse(String utilisateurId, String role, boolean present) {

    public static ParticipantResponse de(ConfirmationSession c) {
        return new ParticipantResponse(c.getUtilisateurId(), c.getRole(),
                Boolean.TRUE.equals(c.getConfirmee()));
    }
}