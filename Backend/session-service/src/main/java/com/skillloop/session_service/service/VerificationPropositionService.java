package com.skillloop.session_service.service;

import com.skillloop.session_service.client.MatchingClient;
import com.skillloop.session_service.client.dto.PropositionResponse;
import com.skillloop.session_service.exception.RegleMetierException;
import com.skillloop.session_service.exception.RessourceIntrouvableException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VerificationPropositionService {

    private final MatchingClient matchingClient;
    private final AppelResilient appelResilient;

    public PropositionResponse recupererAcceptee(String propositionId) {
        Optional<PropositionResponse> reponse = appelResilient.executer(
                "matching-service",
                () -> {
                    try {
                        return Optional.of(matchingClient.consulter(propositionId));
                    } catch (FeignException.NotFound e) {
                        return Optional.<PropositionResponse>empty();
                    }
                },
                "Le service Matching ne répond pas, réessayez plus tard");

        PropositionResponse p = reponse.orElseThrow(
                () -> new RessourceIntrouvableException("Proposition introuvable : " + propositionId));

        if (!"ACCEPTEE".equalsIgnoreCase(p.statut())) {
            throw new RegleMetierException("La proposition " + propositionId
                    + " n'est pas acceptée (statut : " + p.statut() + ")");
        }
        return p;
    }
}