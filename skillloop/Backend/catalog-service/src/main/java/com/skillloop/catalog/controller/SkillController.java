package com.skillloop.catalog.controller;

import com.skillloop.catalog.domain.Skill;
import com.skillloop.catalog.dto.SkillNode;
import com.skillloop.catalog.dto.SkillRequest;
import com.skillloop.catalog.service.SkillTreeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/skills")
@Tag(name = "Taxonomie", description = "Categories > competences > sous-competences")
public class SkillController {

    private final SkillTreeService service;

    public SkillController(SkillTreeService service) {
        this.service = service;
    }

    @GetMapping("/tree")
    @Operation(summary = "Taxonomie hierarchique des competences")
    public List<SkillNode> tree() {
        return service.tree();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Ajouter une competence a la taxonomie (ADMIN)")
    public ResponseEntity<Skill> create(@Valid @RequestBody SkillRequest request) {
        Skill created = service.create(request);
        return ResponseEntity.created(URI.create("/skills/" + created.getId())).body(created);
    }
}
