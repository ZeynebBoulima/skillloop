package com.skillloop.session_service.service;

import com.skillloop.session_service.client.dto.PropositionResponse;
import com.skillloop.session_service.dto.DemandeDepuisPropositionRequest;
import com.skillloop.session_service.dto.DemandeSeanceRequest;
import com.skillloop.session_service.dto.ModifierSeanceRequest;
import com.skillloop.session_service.dto.SeanceResponse;
import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;
import com.skillloop.session_service.exception.ConflitCreneauException;
import com.skillloop.session_service.exception.OperationInterditeException;
import com.skillloop.session_service.exception.RessourceIntrouvableException;
import com.skillloop.session_service.repository.SessionEchangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class SeanceService {

    // Les séances dans ces états bloquent réellement le créneau du mentor
    private static final Set<EtatSeance> ETATS_BLOQUANTS =
            EnumSet.of(EtatSeance.ACCEPTEE, EtatSeance.CONFIRMEE, EtatSeance.EN_COURS);
    private final VerificationUtilisateurService verificationUtilisateur;
    private final VerificationPropositionService verificationProposition;
    private final SessionEchangeRepository repository;

    public SeanceResponse demander(DemandeSeanceRequest r) {
        verificationUtilisateur.verifierActif(r.demandeurId());
        verificationUtilisateur.verifierActif(r.mentorId());
        SessionEchange session = SessionEchange.demander(r.demandeurId(), r.mentorId(),
                r.titre(), r.description(), r.debut(), r.fin());
        verifierCreneauLibre(session);
        return SeanceResponse.de(repository.save(session));
    }

    @Transactional(readOnly = true)
    public SeanceResponse consulter(Long id) {
        return SeanceResponse.de(trouver(id));
    }

    @Transactional(readOnly = true)
    public List<SeanceResponse> lister(String utilisateurId) {
        return repository.findByDemandeurIdOrMentorId(utilisateurId, utilisateurId)
                .stream().map(SeanceResponse::de).toList();
    }

    public SeanceResponse modifier(Long id, ModifierSeanceRequest r) {
        SessionEchange session = trouver(id);
        session.modifier(r.titre(), r.description(), r.debut(), r.fin());
        verifierCreneauLibre(session);
        return SeanceResponse.de(session);
    }

    public void supprimer(Long id) {
        SessionEchange session = trouver(id);
        session.verifierSuppressionPossible();
        repository.delete(session);
    }

    public SeanceResponse accepter(Long id) {
        SessionEchange session = trouver(id);
        verifierCreneauLibre(session);
        session.accepter();
        return SeanceResponse.de(session);
    }

    public SeanceResponse confirmer(Long id) {
        SessionEchange session = trouver(id);
        session.confirmer();
        return SeanceResponse.de(session);
    }

    public SeanceResponse demarrer(Long id) {
        SessionEchange session = trouver(id);
        session.demarrer();
        return SeanceResponse.de(session);
    }

    public SeanceResponse annuler(Long id) {
        SessionEchange session = trouver(id);
        session.annuler();
        return SeanceResponse.de(session);
    }

    public SeanceResponse enregistrerPresence(Long id, String utilisateurId) {
        SessionEchange session = trouver(id);
        session.enregistrerPresence(utilisateurId);
        return SeanceResponse.de(session);
    }

    public SeanceResponse terminer(Long id) {
        SessionEchange session = trouver(id);
        session.terminer();
        return SeanceResponse.de(session);
    }

    private SessionEchange trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Séance introuvable : " + id));
    }

    private void verifierCreneauLibre(SessionEchange session) {
        boolean conflit = repository.existeConflitPourMentor(
                session.getMentorId(),
                session.getCreneau().getDebut(),
                session.getCreneau().getFin(),
                ETATS_BLOQUANTS);
        if (conflit) {
            throw new ConflitCreneauException("Le mentor a déjà une séance sur ce créneau");
        }
    }
    public SeanceResponse demanderDepuisProposition(DemandeDepuisPropositionRequest r) {
        PropositionResponse p = verificationProposition.recupererAcceptee(r.propositionMatchingId());

        if (repository.existsByPropositionMatchingIdAndEtatNot(p.id(), EtatSeance.ANNULEE)) {
            throw new OperationInterditeException(
                    "Une séance existe déjà pour la proposition " + p.id());
        }

        verificationUtilisateur.verifierActif(p.demandeurId());
        verificationUtilisateur.verifierActif(p.mentorId());

        String titre = (r.titre() == null || r.titre().isBlank())
                ? "Séance : " + p.competence() : r.titre();

        SessionEchange session = SessionEchange.demander(p.demandeurId(), p.mentorId(),
                titre, r.description(), r.debut(), r.fin());
        session.setPropositionMatchingId(p.id());
        verifierCreneauLibre(session);
        return SeanceResponse.de(repository.save(session));
    }
}