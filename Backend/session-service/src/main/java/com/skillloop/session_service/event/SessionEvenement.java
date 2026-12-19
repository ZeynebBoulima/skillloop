package com.skillloop.session_service.event;

import com.skillloop.session_service.entity.SessionEchange;

import java.time.LocalDateTime;
import java.util.UUID;

public record SessionEvenement(
        String eventId,
        String type,
        String routingKey,
        Long sessionId,
        String demandeurId,
        String mentorId,
        String propositionMatchingId,
        LocalDateTime survenueLe
) {
    public static SessionEvenement de(TypeEvenement type, SessionEchange s) {
        return new SessionEvenement(UUID.randomUUID().toString(), type.getNom(),
                type.getRoutingKey(), s.getId(), s.getDemandeurId(), s.getMentorId(),
                s.getPropositionMatchingId(), LocalDateTime.now());
    }

    public String toJson() {
        return "{"
                + champ("eventId", eventId) + ","
                + champ("type", type) + ","
                + "\"sessionId\":" + sessionId + ","
                + champ("demandeurId", demandeurId) + ","
                + champ("mentorId", mentorId) + ","
                + champ("propositionMatchingId", propositionMatchingId) + ","
                + champ("survenueLe", survenueLe.toString())
                + "}";
    }

    private static String champ(String nom, String valeur) {
        if (valeur == null) {
            return "\"" + nom + "\":null";
        }
        return "\"" + nom + "\":\"" + valeur.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}