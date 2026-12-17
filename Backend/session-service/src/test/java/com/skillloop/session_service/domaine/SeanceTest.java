package com.skillloop.session_service.domaine;

import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;
import com.skillloop.session_service.exception.OperationInterditeException;
import com.skillloop.session_service.exception.RegleMetierException;
import com.skillloop.session_service.exception.TransitionInvalideException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SeanceTest {

    private SessionEchange nouvelleSession() {
        LocalDateTime debut = LocalDateTime.now().plusDays(1);
        return SessionEchange.demander("u1", "u2", "Aide en React", "Les hooks", debut, debut.plusHours(1));
    }

    @Test
    void cycleNormalJusquaTerminee() {
        SessionEchange s = nouvelleSession();
        s.accepter();
        s.confirmer();
        s.demarrer();
        s.enregistrerPresence("u1");
        s.enregistrerPresence("u2");
        s.terminer();
        assertEquals(EtatSeance.TERMINEE, s.getEtat());
    }

    @Test
    void impossibleDePasserDeDemandeeATerminee() {
        SessionEchange s = nouvelleSession();
        assertThrows(TransitionInvalideException.class, s::terminer);
    }

    @Test
    void impossibleDeTerminerSiUnParticipantEstAbsent() {
        SessionEchange s = nouvelleSession();
        s.accepter();
        s.confirmer();
        s.demarrer();
        s.enregistrerPresence("u1");   // le mentor n'a pas confirmé
        assertThrows(RegleMetierException.class, s::terminer);
    }

    @Test
    void annulerChangeLEtat() {
        SessionEchange s = nouvelleSession();
        s.annuler();
        assertEquals(EtatSeance.ANNULEE, s.getEtat());
    }

    @Test
    void demandeurEtMentorDoiventEtreDifferents() {
        LocalDateTime debut = LocalDateTime.now().plusDays(1);
        assertThrows(RegleMetierException.class,
                () -> SessionEchange.demander("u1", "u1", "Test", "", debut, debut.plusHours(1)));
    }

    @Test
    void modificationPossibleSeulementSiDemandee() {
        SessionEchange s = nouvelleSession();
        LocalDateTime debut = LocalDateTime.now().plusDays(2);
        s.modifier("Nouveau titre", "Desc", debut, debut.plusHours(1));
        assertEquals("Nouveau titre", s.getTitre());

        s.accepter();
        assertThrows(OperationInterditeException.class,
                () -> s.modifier("Trop tard", "Desc", debut, debut.plusHours(1)));
    }

    @Test
    void suppressionInterditeSiConfirmee() {
        SessionEchange s = nouvelleSession();
        s.accepter();
        s.confirmer();
        assertThrows(OperationInterditeException.class, s::verifierSuppressionPossible);
    }
}