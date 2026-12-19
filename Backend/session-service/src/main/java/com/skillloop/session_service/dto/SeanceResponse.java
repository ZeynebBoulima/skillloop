package com.skillloop.session_service.dto;

import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;

import java.time.LocalDateTime;
import java.util.List;

public record SeanceResponse(
        Long id,
        String demandeurId,
        String mentorId,
        String propositionMatchingId,
        String titre,
        String description,
        EtatSeance etat,
        String lienVisio,
        LocalDateTime dateCreation,
        LocalDateTime debut,
        LocalDateTime fin,
        List<ParticipantResponse> participants
) {
    public static SeanceResponse de(SessionEchange s) {
        return new SeanceResponse(
                s.getId(), s.getDemandeurId(), s.getMentorId(), s.getPropositionMatchingId(),
                s.getTitre(), s.getDescription(), s.getEtat(), s.getLienVisio(),
                s.getDateCreation(), s.getCreneau().getDebut(), s.getCreneau().getFin(),
                s.getConfirmations().stream().map(ParticipantResponse::de).toList());
    }
}