package com.skillloop.session_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "confirmations_session")
@Getter @Setter @NoArgsConstructor
public class ConfirmationSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String utilisateurId;

    // DEMANDEUR ou MENTOR
    @Column(nullable = false, length = 20)
    private String role;

    @Column(nullable = false)
    private Boolean confirmee = false;

    private LocalDateTime dateConfirmation;

    public ConfirmationSession(String utilisateurId, String role) {
        this.utilisateurId = utilisateurId;
        this.role = role;
    }

    public void confirmer() {
        this.confirmee = true;
        this.dateConfirmation = LocalDateTime.now();
    }
}