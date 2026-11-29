package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.dto.Suggestion;
import com.skillloop.catalog.repository.SkillRepository;
import org.bson.Document;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import com.skillloop.catalog.domain.Listing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class SuggestionService {

    private final SkillRepository skills;
    private final MongoTemplate mongo;

    public SuggestionService(SkillRepository skills, MongoTemplate mongo) {
        this.skills = skills;
        this.mongo = mongo;
    }

    public List<Suggestion> suggest(String prefix, int limit) {
        String q = prefix.trim();
        List<Suggestion> result = new ArrayList<>();

        skills.findByNameStartingWithIgnoreCase(q, PageRequest.of(0, limit))
                .forEach(s -> result.add(new Suggestion(s.getName(), "SKILL")));

        if (result.size() < limit) {
            for (String tag : popularTags(q, limit - result.size())) {
                boolean duplicate = result.stream().anyMatch(s -> s.text().equalsIgnoreCase(tag));
                if (!duplicate) {
                    result.add(new Suggestion(tag, "TAG"));
                }
            }
        }
        return result.stream().limit(limit).toList();
    }

    private List<String> popularTags(String prefix, int limit) {
        Document regex = new Document("$regex", "^" + Pattern.quote(prefix.toLowerCase())).append("$options", "i");
        List<Document> pipeline = List.of(
                new Document("$match", new Document("status", ListingStatus.PUBLISHED.name()).append("tags", regex)),
                new Document("$unwind", "$tags"),
                new Document("$match", new Document("tags", regex)),
                new Document("$group", new Document("_id", "$tags").append("count", new Document("$sum", 1))),
                new Document("$sort", new Document("count", -1).append("_id", 1)),
                new Document("$limit", limit));

        List<String> tags = new ArrayList<>();
        mongo.getCollection(mongo.getCollectionName(Listing.class))
                .aggregate(pipeline)
                .forEach(d -> tags.add(String.valueOf(d.get("_id"))));
        return tags;
    }
}
