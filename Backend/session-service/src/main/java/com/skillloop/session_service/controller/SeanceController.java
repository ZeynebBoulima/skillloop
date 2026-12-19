package com.skillloop.session_service.controller;

import com.skillloop.session_service.dto.DemandeDepuisPropositionRequest;
import com.skillloop.session_service.dto.DemandeSeanceRequest;
import com.skillloop.session_service.dto.ModifierSeanceRequest;
import com.skillloop.session_service.dto.SeanceResponse;
import com.skillloop.session_service.service.SeanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/seances")
@RequiredArgsConstructor
public class SeanceController {

    private final SeanceService service;

    @PostMapping
    public ResponseEntity<SeanceResponse> demander(@Valid @RequestBody DemandeSeanceRequest requete) {
        SeanceResponse creee = service.demander(requete);
        return ResponseEntity.created(URI.create("/api/seances/" + creee.id())).body(creee);
    }

    @PostMapping("/depuis-proposition")
    public ResponseEntity<SeanceResponse> demanderDepuisProposition(
            @Valid @RequestBody DemandeDepuisPropositionRequest requete) {
        SeanceResponse creee = service.demanderDepuisProposition(requete);
        return ResponseEntity.created(URI.create("/api/seances/" + creee.id())).body(creee);
    }

    @GetMapping("/{id}")
    public SeanceResponse consulter(@PathVariable Long id) {
        return service.consulter(id);
    }

    // Les séances de l'utilisateur connecté
    @GetMapping
    public List<SeanceResponse> lister() {
        return service.lister();
    }

    @PutMapping("/{id}")
    public SeanceResponse modifier(@PathVariable Long id, @Valid @RequestBody ModifierSeanceRequest requete) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/accepter")
    public SeanceResponse accepter(@PathVariable Long id) {
        return service.accepter(id);
    }

    @PostMapping("/{id}/confirmer")
    public SeanceResponse confirmer(@PathVariable Long id) {
        return service.confirmer(id);
    }

    @PostMapping("/{id}/demarrer")
    public SeanceResponse demarrer(@PathVariable Long id) {
        return service.demarrer(id);
    }

    // L'utilisateur connecté confirme sa propre présence
    @PostMapping("/{id}/presence")
    public SeanceResponse presence(@PathVariable Long id) {
        return service.enregistrerPresence(id);
    }

    @PostMapping("/{id}/terminer")
    public SeanceResponse terminer(@PathVariable Long id) {
        return service.terminer(id);
    }

    @PostMapping("/{id}/annuler")
    public SeanceResponse annuler(@PathVariable Long id) {
        return service.annuler(id);
    }
}