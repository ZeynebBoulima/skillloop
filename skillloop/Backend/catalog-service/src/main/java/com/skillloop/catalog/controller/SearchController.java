package com.skillloop.catalog.controller;

import com.skillloop.catalog.dto.SearchCriteria;
import com.skillloop.catalog.dto.SearchResponse;
import com.skillloop.catalog.dto.Suggestion;
import com.skillloop.catalog.service.SearchService;
import com.skillloop.catalog.service.SuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/search")
@Validated
@Tag(name = "Recherche")
public class SearchController {

    private final SearchService search;
    private final SuggestionService suggestions;

    public SearchController(SearchService search, SuggestionService suggestions) {
        this.search = search;
        this.suggestions = suggestions;
    }

    @GetMapping("/listings")
    @Operation(summary = "Rechercher des annonces publiees (avec facettes)",
            description = "Mots-cles (q) et filtres : skill, categoryId, type, level, mode, campus, language, "
                    + "minPrice, maxPrice, verifiedOnly. Tri : relevance (defaut), recent, price_asc, price_desc. "
                    + "La reponse contient aussi les facettes level, mode, type, campus, language, categoryId.")
    public SearchResponse searchListings(@Valid @ModelAttribute SearchCriteria criteria) {
        return search.search(criteria);
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Suggestions de competences et de tags pour la saisie (2 caracteres minimum)")
    public List<Suggestion> suggest(@RequestParam @Size(min = 2, max = 50) String q,
                                    @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {
        return suggestions.suggest(q, limit);
    }
}
