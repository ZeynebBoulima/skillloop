package com.skillloop.session_service.entity;

import com.skillloop.session_service.exception.OperationInterditeException;
import com.skillloop.session_service.exception.RegleMetierException;
import com.skillloop.session_service.exception.TransitionInvalideException;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sessions_echange")
@Getter @Setter @NoArgsConstructor

public class SessionEchange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identifiants venant du User Service (MongoDB) : du texte, sans clé étrangère
    @Column(nullable = false, length = 64)
    private String demandeurId;

    @Column(nullable = false, length = 64)
    private String mentorId;

    // Référence vers la PropositionMatching du service Matching (sans clé étrangère)
    @Column(length = 64)
    private String propositionMatchingId;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatSeance etat = EtatSeance.DEMANDEE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Embedded
    private Creneau creneau;

    // Supprimées avec la séance
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "session_id", nullable = false)
    private List<ConfirmationSession> confirmations = new ArrayList<>();

    @PrePersist
    void aLaCreation() {
        this.dateCreation = LocalDateTime.now();
    }

    public static SessionEchange demander(String demandeurId, String mentorId, String titre,
                                          String description, LocalDateTime debut, LocalDateTime fin) {
        if (demandeurId.equals(mentorId)) {
            throw new RegleMetierException("Le demandeur et le mentor doivent être différents");
        }
        if (!fin.isAfter(debut)) {
            throw new RegleMetierException("La fin doit être après le début");
        }
        SessionEchange s = new SessionEchange();
        s.setDemandeurId(demandeurId);
        s.setMentorId(mentorId);
        s.setTitre(titre);
        s.setDescription(description);

        Creneau c = new Creneau();
        c.setDebut(debut);
        c.setFin(fin);
        s.setCreneau(c);

        s.getConfirmations().add(new ConfirmationSession(demandeurId, "DEMANDEUR"));
        s.getConfirmations().add(new ConfirmationSession(mentorId, "MENTOR"));
        return s;
    }

    private void changerEtat(EtatSeance cible) {
        if (!this.etat.peutPasserA(cible)) {
            throw new TransitionInvalideException(this.etat, cible);
        }
        this.etat = cible;
    }

    public void accepter()       { changerEtat(EtatSeance.ACCEPTEE); }
    public void confirmer()      { changerEtat(EtatSeance.CONFIRMEE); }
    public void demarrer()       { changerEtat(EtatSeance.EN_COURS); }
    public void marquerAbsence() { changerEtat(EtatSeance.ABSENCE); }
    public void ouvrirLitige()   { changerEtat(EtatSeance.LITIGE); }
    public void annuler()        { changerEtat(EtatSeance.ANNULEE); }

    // Double confirmation : chaque participant confirme sa présence
    public void enregistrerPresence(String utilisateurId) {
        ConfirmationSession c = confirmations.stream()
                .filter(x -> x.getUtilisateurId().equals(utilisateurId))
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Cet utilisateur ne participe pas à la séance"));
        c.confirmer();
    }

    // La séance n'est terminée que si tous les participants ont confirmé
    public void terminer() {
        if (this.etat == EtatSeance.EN_COURS
                && !confirmations.stream().allMatch(ConfirmationSession::getConfirmee)) {
            throw new RegleMetierException("Tous les participants doivent confirmer leur présence");
        }
        changerEtat(EtatSeance.TERMINEE);
    }

    public void modifier(String titre, String description, LocalDateTime debut, LocalDateTime fin) {
        if (this.etat != EtatSeance.DEMANDEE) {
            throw new OperationInterditeException(
                    "Une séance ne peut être modifiée que dans l'état DEMANDEE (état actuel : " + etat + ")");
        }
        if (!fin.isAfter(debut)) {
            throw new RegleMetierException("La fin doit être après le début");
        }
        this.titre = titre;
        this.description = description;
        this.creneau.setDebut(debut);
        this.creneau.setFin(fin);
    }

    public void verifierSuppressionPossible() {
        if (this.etat != EtatSeance.DEMANDEE && this.etat != EtatSeance.ANNULEE) {
            throw new OperationInterditeException(
                    "Seule une séance DEMANDEE ou ANNULEE peut être supprimée (état actuel : "
                            + etat + "). Utilisez l'annulation.");
        }
    }
    @Setter(AccessLevel.NONE)
    @Column(name = "lien_visio", length = 255)
    private String lienVisio;
    public void attribuerLienVisio(String lien) {
        if (this.etat != EtatSeance.CONFIRMEE) {
            throw new RegleMetierException("Le lien de visio n'est créé qu'à la confirmation");
        }
        this.lienVisio = lien;
    }
}