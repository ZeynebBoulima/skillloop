package com.skillloop.session_service.service;

import com.skillloop.session_service.client.UserClient;
import com.skillloop.session_service.client.dto.UtilisateurResponse;
import com.skillloop.session_service.exception.RegleMetierException;
import com.skillloop.session_service.exception.RessourceIntrouvableException;
import com.skillloop.session_service.security.UtilisateurCourant;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VerificationUtilisateurService {

    private final UserClient userClient;
    private final AppelResilient appelResilient;

    public void verifierActif(String utilisateurId) {
        String jeton = UtilisateurCourant.autorisation();   // lu ici, dans le thread de la requête
        Optional<UtilisateurResponse> reponse = appelResilient.executer(
                "user-service",
                () -> {
                    try {
                        return Optional.of(userClient.consulter(jeton, utilisateurId));
                    } catch (FeignException.NotFound e) {
                        return Optional.<UtilisateurResponse>empty();
                    }
                },
                "Le User Service ne répond pas, réessayez plus tard");

        UtilisateurResponse u = reponse.orElseThrow(
                () -> new RessourceIntrouvableException("Utilisateur introuvable : " + utilisateurId));

        if (!"ACTIF".equalsIgnoreCase(u.statut())) {
            throw new RegleMetierException("Le compte " + utilisateurId + " n'est pas actif");
        }
    }
}