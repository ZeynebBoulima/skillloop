package com.skillloop.session_service.service;

import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;
import com.skillloop.session_service.event.SessionEvenement;
import com.skillloop.session_service.event.TypeEvenement;
import com.skillloop.session_service.repository.SessionEchangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SuspensionService {

    private final SessionEchangeRepository repository;
    private final ApplicationEventPublisher evenements;

    // Annule les séances à venir d'un utilisateur suspendu. Retourne le nombre de séances annulées.
    public int annulerSeancesAVenir(String utilisateurId) {
        List<SessionEchange> aAnnuler = repository.trouverAVenirDe(
                utilisateurId,
                EnumSet.of(EtatSeance.DEMANDEE, EtatSeance.ACCEPTEE, EtatSeance.CONFIRMEE),
                LocalDateTime.now());

        for (SessionEchange session : aAnnuler) {
            session.annuler();
            evenements.publishEvent(SessionEvenement.de(TypeEvenement.SESSION_ANNULEE, session));
        }
        return aAnnuler.size();
    }
}