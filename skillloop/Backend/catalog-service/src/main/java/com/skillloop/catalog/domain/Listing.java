package com.skillloop.catalog.domain;

import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.exception.ConflictException;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TextScore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Annonce (offre ou demande de competence). Cycle de vie :
 * DRAFT -> PUBLISHED -> ARCHIVED, et PUBLISHED -> HIDDEN (proprietaire suspendu ou supprime).
 */
@Document(collection = "listings", language = "none")
@CompoundIndexes({
        @CompoundIndex(name = "status_publishedAt", def = "{'status': 1, 'publishedAt': -1}"),
        @CompoundIndex(name = "owner_status", def = "{'ownerId': 1, 'status': 1}")
})
public class Listing {

    @Id
    private String id;

    @Indexed
    private String ownerId;

    private ListingType type;

    @TextIndexed(weight = 3)
    private String skillName;

    private String categoryId;

    @TextIndexed(weight = 3)
    private String title;

    @TextIndexed
    private String description;

    @TextIndexed(weight = 2)
    private List<String> tags = new ArrayList<>();

    private SkillLevel level;
    private SessionMode mode;
    private int priceCredits;
    private String campus;
    private String language;

    private ListingStatus status;
    private boolean verified;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant publishedAt;

    @Version
    private Long version;

    /** Rempli uniquement lors d'une recherche plein texte, jamais persiste. */
    @TextScore
    private Float score;

    protected Listing() {
    }

    public static Listing draft(String ownerId, ListingRequest req) {
        Listing l = new Listing();
        l.id = UUID.randomUUID().toString();
        l.ownerId = ownerId;
        l.status = ListingStatus.DRAFT;
        l.verified = false;
        l.createdAt = Instant.now();
        l.copyFrom(req);
        return l;
    }

    /** Modification (PUT) : autorisee en DRAFT et PUBLISHED uniquement. */
    public void update(ListingRequest req) {
        if (status != ListingStatus.DRAFT && status != ListingStatus.PUBLISHED) {
            throw new ConflictException("Une annonce " + status + " ne peut pas etre modifiee");
        }
        copyFrom(req);
    }

    /** Verifie que la transition vers PUBLISHED est permise, sans rien modifier. */
    public void ensureCanBePublished() {
        if (status != ListingStatus.DRAFT) {
            throw new ConflictException("Seule une annonce DRAFT peut etre publiee (statut actuel : " + status + ")");
        }
    }

    public void publish() {
        ensureCanBePublished();
        status = ListingStatus.PUBLISHED;
        publishedAt = Instant.now();
        updatedAt = publishedAt;
    }

    public void archive() {
        if (status != ListingStatus.DRAFT && status != ListingStatus.PUBLISHED) {
            throw new ConflictException("Une annonce " + status + " ne peut pas etre archivee");
        }
        status = ListingStatus.ARCHIVED;
        updatedAt = Instant.now();
    }

    public boolean isOwnedBy(String userId) {
        return ownerId != null && ownerId.equals(userId);
    }

    private void copyFrom(ListingRequest r) {
        this.type = r.type();
        this.skillName = r.skillName().trim();
        this.categoryId = r.categoryId();
        this.title = r.title().trim();
        this.description = r.description() == null ? null : r.description().trim();
        this.tags = r.tags() == null ? new ArrayList<>()
                : r.tags().stream().map(t -> t.trim().toLowerCase()).distinct().toList();
        this.level = r.level();
        this.mode = r.mode();
        this.priceCredits = r.priceCredits();
        this.campus = r.campus().trim();
        this.language = r.language().toLowerCase();
        this.updatedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public ListingType getType() { return type; }
    public String getSkillName() { return skillName; }
    public String getCategoryId() { return categoryId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<String> getTags() { return tags; }
    public SkillLevel getLevel() { return level; }
    public SessionMode getMode() { return mode; }
    public int getPriceCredits() { return priceCredits; }
    public String getCampus() { return campus; }
    public String getLanguage() { return language; }
    public ListingStatus getStatus() { return status; }
    public boolean isVerified() { return verified; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public Float getScore() { return score; }
}
