package com.skillloop.session_service.service;

import com.skillloop.session_service.client.dto.PropositionResponse;
import com.skillloop.session_service.dto.DemandeDepuisPropositionRequest;
import com.skillloop.session_service.dto.DemandeSeanceRequest;
import com.skillloop.session_service.dto.ModifierSeanceRequest;
import com.skillloop.session_service.dto.SeanceResponse;
import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;
import com.skillloop.session_service.event.SessionEvenement;
import com.skillloop.session_service.event.TypeEvenement;
import com.skillloop.session_service.exception.AccesRefuseException;
import com.skillloop.session_service.exception.ConflitCreneauException;
import com.skillloop.session_service.exception.OperationInterditeException;
import com.skillloop.session_service.exception.RessourceIntrouvableException;
import com.skillloop.session_service.repository.SessionEchangeRepository;
import com.skillloop.session_service.security.UtilisateurCourant;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class SeanceService {

    private static final Set<EtatSeance> ETATS_BLOQUANTS =
            EnumSet.of(EtatSeance.ACCEPTEE, EtatSeance.CONFIRMEE, EtatSeance.EN_COURS);
    private final JitsiService jitsiService;
    private final SessionEchangeRepository repository;
    private final VerificationUtilisateurService verificationUtilisateur;
    private final VerificationPropositionService verificationProposition;
    private final ApplicationEventPublisher evenements;

    // ---------- Création ----------

    public SeanceResponse demander(DemandeSeanceRequest r) {
        String demandeurId = UtilisateurCourant.id();
        SessionEchange session = SessionEchange.demander(demandeurId, r.mentorId(),
                r.titre(), r.description(), r.debut(), r.fin());
        verificationUtilisateur.verifierActif(demandeurId);
        verificationUtilisateur.verifierActif(r.mentorId());
        verifierCreneauLibre(session);
        return SeanceResponse.de(repository.save(session));
    }

    public SeanceResponse demanderDepuisProposition(DemandeDepuisPropositionRequest r) {
        PropositionResponse p = verificationProposition.recupererAcceptee(r.propositionMatchingId());

        // Seul le demandeur de la proposition peut en faire une séance
        if (!p.demandeurId().equals(UtilisateurCourant.id())) {
            throw new AccesRefuseException("Cette proposition ne vous concerne pas");
        }
        if (repository.existsByPropositionMatchingIdAndEtatNot(p.id(), EtatSeance.ANNULEE)) {
            throw new OperationInterditeException("Une séance existe déjà pour la proposition " + p.id());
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

    // ---------- Lecture ----------

    @Transactional(readOnly = true)
    public SeanceResponse consulter(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipantOuAdmin(session);
        return SeanceResponse.de(session);
    }

    @Transactional(readOnly = true)
    public List<SeanceResponse> lister() {
        String moi = UtilisateurCourant.id();
        return repository.findByDemandeurIdOrMentorId(moi, moi)
                .stream().map(SeanceResponse::de).toList();
    }

    // ---------- Actions ----------

    public SeanceResponse modifier(Long id, ModifierSeanceRequest r) {
        SessionEchange session = trouver(id);
        exigerDemandeur(session);
        session.modifier(r.titre(), r.description(), r.debut(), r.fin());
        verifierCreneauLibre(session);
        return SeanceResponse.de(session);
    }

    public void supprimer(Long id) {
        SessionEchange session = trouver(id);
        exigerDemandeur(session);
        session.verifierSuppressionPossible();
        repository.delete(session);
    }

    public SeanceResponse accepter(Long id) {
        SessionEchange session = trouver(id);
        exigerMentor(session);
        verifierCreneauLibre(session);
        session.accepter();
        return SeanceResponse.de(session);
    }

    public SeanceResponse confirmer(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipant(session);
        session.confirmer();
        session.attribuerLienVisio(jitsiService.creerLien());
        return SeanceResponse.de(session);
    }

    public SeanceResponse demarrer(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipant(session);
        session.demarrer();
        return SeanceResponse.de(session);
    }

    public SeanceResponse enregistrerPresence(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipant(session);
        session.enregistrerPresence(UtilisateurCourant.id());
        return SeanceResponse.de(session);
    }

    public SeanceResponse terminer(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipant(session);
        session.terminer();
        evenements.publishEvent(SessionEvenement.de(TypeEvenement.SESSION_TERMINEE, session));
        return SeanceResponse.de(session);
    }

    public SeanceResponse annuler(Long id) {
        SessionEchange session = trouver(id);
        exigerParticipantOuAdmin(session);
        session.annuler();
        evenements.publishEvent(SessionEvenement.de(TypeEvenement.SESSION_ANNULEE, session));
        return SeanceResponse.de(session);
    }

    // ---------- Règles d'accès ----------

    private void exigerDemandeur(SessionEchange s) {
        if (!s.getDemandeurId().equals(UtilisateurCourant.id())) {
            throw new AccesRefuseException("Seul le demandeur peut faire cette action");
        }
    }

    private void exigerMentor(SessionEchange s) {
        if (!s.getMentorId().equals(UtilisateurCourant.id())) {
            throw new AccesRefuseException("Seul le mentor peut faire cette action");
        }
    }

    private void exigerParticipant(SessionEchange s) {
        String moi = UtilisateurCourant.id();
        if (!s.getDemandeurId().equals(moi) && !s.getMentorId().equals(moi)) {
            throw new AccesRefuseException("Vous ne participez pas à cette séance");
        }
    }

    private void exigerParticipantOuAdmin(SessionEchange s) {
        if (!UtilisateurCourant.estAdminOuModerateur()) {
            exigerParticipant(s);
        }
    }

    // ---------- Outils ----------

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
}