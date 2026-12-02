package com.skillloop.catalog.controller;

import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.dto.ListingResponse;
import com.skillloop.catalog.dto.PageResponse;
import com.skillloop.catalog.security.CurrentUser;
import com.skillloop.catalog.service.ListingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/listings")
@Validated
@Tag(name = "Annonces", description = "Offres et demandes de competences")
public class ListingController {

    private final ListingService service;

    public ListingController(ListingService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT','MENTOR','ADMIN')")
    @Operation(summary = "Creer une annonce en brouillon (DRAFT)")
    public ResponseEntity<ListingResponse> create(@Valid @RequestBody ListingRequest request,
                                                  JwtAuthenticationToken auth) {
        ListingResponse created = service.create(CurrentUser.from(auth), request);
        return ResponseEntity.created(URI.create("/listings/" + created.listingId())).body(created);
    }

    @GetMapping("/me")
    @Operation(summary = "Lister mes annonces (tous statuts, ou filtrees par statut)")
    public PageResponse<ListingResponse> mine(@RequestParam(required = false) ListingStatus status,
                                              @RequestParam(defaultValue = "0") @Min(0) int page,
                                              @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size,
                                              JwtAuthenticationToken auth) {
        return service.myListings(CurrentUser.from(auth), status, page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lire une annonce (publique si PUBLISHED, sinon proprietaire ou staff)")
    public ListingResponse get(@PathVariable String id, JwtAuthenticationToken auth) {
        return service.get(id, CurrentUser.from(auth));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','MENTOR','ADMIN')")
    @Operation(summary = "Modifier mon annonce (DRAFT ou PUBLISHED)")
    public ListingResponse update(@PathVariable String id, @Valid @RequestBody ListingRequest request,
                                  JwtAuthenticationToken auth) {
        return service.update(id, CurrentUser.from(auth), request);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('STUDENT','MENTOR','ADMIN')")
    @Operation(summary = "Publier mon annonce (DRAFT -> PUBLISHED) et emettre SkillPublished")
    public ListingResponse publish(@PathVariable String id, JwtAuthenticationToken auth) {
        return service.publish(id, CurrentUser.from(auth));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','MENTOR','ADMIN')")
    @Operation(summary = "Archiver une annonce (proprietaire ou ADMIN)")
    public ResponseEntity<Void> archive(@PathVariable String id, JwtAuthenticationToken auth) {
        service.archive(id, CurrentUser.from(auth));
        return ResponseEntity.noContent().build();
    }
}
