package esprit.tn.skilloop.web.controller;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.service.AvisService;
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
@RequestMapping("/api/avis")
public class AvisController {

    private final AvisService avisService;

    public AvisController(AvisService avisService) {
        this.avisService = avisService;
    }

    @GetMapping
    public List<Avis> findAll() {
        return avisService.findAll();
    }

    @GetMapping("/{id}")
    public Avis findById(@PathVariable String id) {
        return avisService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Avis> create(@Valid @RequestBody Avis avis) {
        Avis created = avisService.create(avis);
        return ResponseEntity.created(URI.create("/api/avis/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Avis update(@PathVariable String id, @Valid @RequestBody Avis avis) {
        return avisService.update(id, avis);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        avisService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
