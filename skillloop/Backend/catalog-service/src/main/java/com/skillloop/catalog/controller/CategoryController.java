package com.skillloop.catalog.controller;

import com.skillloop.catalog.domain.Category;
import com.skillloop.catalog.dto.CategoryRequest;
import com.skillloop.catalog.exception.ConflictException;
import com.skillloop.catalog.repository.CategoryRepository;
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
@RequestMapping("/categories")
@Tag(name = "Categories")
public class CategoryController {

    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) {
        this.categories = categories;
    }

    @GetMapping
    @Operation(summary = "Lister les categories de competences")
    public List<Category> list() {
        return categories.findAll();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Creer une categorie (ADMIN)")
    public ResponseEntity<Category> create(@Valid @RequestBody CategoryRequest request) {
        if (categories.existsById(request.id())) {
            throw new ConflictException("La categorie " + request.id() + " existe deja");
        }
        Category saved = categories.save(new Category(request.id(), request.name(), request.description()));
        return ResponseEntity.created(URI.create("/categories/" + saved.getId())).body(saved);
    }
}
