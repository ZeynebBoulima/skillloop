package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.dto.SearchCriteria;
import com.skillloop.catalog.dto.SearchItem;
import com.skillloop.catalog.dto.SearchResponse;
import com.skillloop.catalog.exception.BadRequestException;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


@Service
public class SearchService {

    private final MongoTemplate mongo;

    public SearchService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public SearchResponse search(SearchCriteria c) {
        if (c.minPrice() != null && c.maxPrice() != null && c.minPrice() > c.maxPrice()) {
            throw new BadRequestException("minPrice doit etre inferieur ou egal a maxPrice");
        }
        boolean hasText = hasText(c);

        long total = mongo.count(buildQuery(c), Listing.class);

        Query find = buildQuery(c);
        boolean byRelevance = hasText && "relevance".equals(c.sort());
        if (hasText) {
            TextQuery textQuery = (TextQuery) find;
            if (byRelevance) {
                textQuery.sortByScore();
            } else {
                textQuery.includeScore();
            }
        }
        if (!byRelevance) {
            find.with(sortFor(c.sort()));
        }
        find.skip((long) c.page() * c.size()).limit(c.size());

        List<SearchItem> items = mongo.find(find, Listing.class).stream().map(SearchItem::from).toList();
        return new SearchResponse(total, c.page(), c.size(), items, facets(buildQuery(c)));
    }

    private Query buildQuery(SearchCriteria c) {
        Query query;
        if (hasText(c)) {
            TextCriteria text = TextCriteria.forDefaultLanguage().matchingAny(c.q().trim().split("\\s+"));
            query = TextQuery.queryText(text);
        } else {
            query = new Query();
        }
        query.addCriteria(Criteria.where("status").is(ListingStatus.PUBLISHED.name()));
        if (c.type() != null) query.addCriteria(Criteria.where("type").is(c.type().name()));
        if (c.level() != null) query.addCriteria(Criteria.where("level").is(c.level().name()));
        if (c.mode() != null) query.addCriteria(Criteria.where("mode").is(c.mode().name()));
        if (notBlank(c.categoryId())) query.addCriteria(Criteria.where("categoryId").is(c.categoryId()));
        if (notBlank(c.language())) query.addCriteria(Criteria.where("language").is(c.language().toLowerCase()));
        if (notBlank(c.skill())) query.addCriteria(caseInsensitive("skillName", c.skill()));
        if (notBlank(c.campus())) query.addCriteria(caseInsensitive("campus", c.campus()));
        if (Boolean.TRUE.equals(c.verifiedOnly())) query.addCriteria(Criteria.where("verified").is(true));
        if (c.minPrice() != null || c.maxPrice() != null) {
            Criteria price = Criteria.where("priceCredits");
            if (c.minPrice() != null) price = price.gte(c.minPrice());
            if (c.maxPrice() != null) price = price.lte(c.maxPrice());
            query.addCriteria(price);
        }
        return query;
    }


    /**
     * Facettes calculees sur l'ensemble des resultats du filtre courant (pas seulement la page affichee) :
     * pour chaque champ, le nombre d'annonces par valeur.
     */
    private Map<String, Map<String, Long>> facets(Query filter) {
        List<String> fields = List.of("level", "mode", "type", "campus", "language", "categoryId");
        Document facet = new Document();
        for (String field : fields) {
            facet.append(field, List.of(
                    new Document("$group", new Document("_id", "$" + field).append("count", new Document("$sum", 1))),
                    new Document("$sort", new Document("count", -1).append("_id", 1))));
        }
        Document result = mongo.getCollection(mongo.getCollectionName(Listing.class))
                .aggregate(List.of(new Document("$match", filter.getQueryObject()), new Document("$facet", facet)))
                .first();

        Map<String, Map<String, Long>> out = new LinkedHashMap<>();
        for (String field : fields) {
            Map<String, Long> counts = new LinkedHashMap<>();
            if (result != null) {
                for (Document bucket : result.getList(field, Document.class)) {
                    if (bucket.get("_id") != null) {
                        counts.put(String.valueOf(bucket.get("_id")), ((Number) bucket.get("count")).longValue());
                    }
                }
            }
            out.put(field, counts);
        }
        return out;
    }

    private Sort sortFor(String sort) {
        return switch (sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "priceCredits").and(Sort.by(Sort.Direction.DESC, "publishedAt"));
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "priceCredits").and(Sort.by(Sort.Direction.DESC, "publishedAt"));
            default -> Sort.by(Sort.Direction.DESC, "publishedAt"); // "recent", ou "relevance" sans mot-cle
        };
    }

    private Criteria caseInsensitive(String field, String value) {
        return Criteria.where(field).regex("^" + Pattern.quote(value.trim()) + "$", "i");
    }

    private boolean hasText(SearchCriteria c) {
        return notBlank(c.q());
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
