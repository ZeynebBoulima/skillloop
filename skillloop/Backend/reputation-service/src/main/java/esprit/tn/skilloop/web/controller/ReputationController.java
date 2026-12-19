package esprit.tn.skilloop.web.controller;

import esprit.tn.skilloop.domain.Reputation;
import esprit.tn.skilloop.service.ReputationService;
import esprit.tn.skilloop.web.dto.ReputationDetailsResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reputations")
public class ReputationController {

    private final ReputationService reputationService;

    public ReputationController(ReputationService reputationService) {
        this.reputationService = reputationService;
    }

    @GetMapping
    public List<Reputation> findAll() {
        return reputationService.findAll();
    }

    @GetMapping("/{id}")
    public Reputation findById(@PathVariable String id) {
        return reputationService.findById(id);
    }

    @GetMapping("/{userId}/details")
    public ReputationDetailsResponse getDetails(@PathVariable String userId) {
        return reputationService.getDetails(userId);
    }

    @PostMapping
    public ResponseEntity<Reputation> create(@Valid @RequestBody Reputation reputation) {
        Reputation created = reputationService.create(reputation);
        return ResponseEntity.created(URI.create("/api/reputations/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Reputation update(@PathVariable String id, @Valid @RequestBody Reputation reputation) {
        return reputationService.update(id, reputation);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        reputationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
