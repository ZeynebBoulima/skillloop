package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.dto.ListingResponse;
import com.skillloop.catalog.dto.PageResponse;
import com.skillloop.catalog.exception.BadRequestException;
import com.skillloop.catalog.exception.NotFoundException;
import com.skillloop.catalog.messaging.EventTypes;
import com.skillloop.catalog.messaging.OutboxService;
import com.skillloop.catalog.repository.CategoryRepository;
import com.skillloop.catalog.repository.ListingRepository;
import com.skillloop.catalog.security.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ListingService {

    private final ListingRepository listings;
    private final CategoryRepository categories;
    private final OutboxService outbox;
    private final MongoTemplate mongo;
    private final PublicationGuard publicationGuard;

    public ListingService(ListingRepository listings, CategoryRepository categories,
                          OutboxService outbox, MongoTemplate mongo, PublicationGuard publicationGuard) {
        this.listings = listings;
        this.categories = categories;
        this.outbox = outbox;
        this.mongo = mongo;
        this.publicationGuard = publicationGuard;
    }

    @Transactional
    public ListingResponse create(CurrentUser user, ListingRequest request) {
        checkCategory(request.categoryId());
        Listing listing = listings.save(Listing.draft(user.id(), request));
        return ListingResponse.from(listing);
    }

    public ListingResponse get(String id, CurrentUser user) {
        Listing listing = find(id);
        boolean visible = listing.getStatus() == ListingStatus.PUBLISHED
                || listing.isOwnedBy(user.id()) || user.isStaff();
        if (!visible) {
            throw notFound(id);
        }
        return ListingResponse.from(listing);
    }

    public PageResponse<ListingResponse> myListings(CurrentUser user, ListingStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Listing> result = status == null
                ? listings.findByOwnerId(user.id(), pageable)
                : listings.findByOwnerIdAndStatus(user.id(), status, pageable);
        return new PageResponse<>(result.getTotalElements(), page, size,
                result.getContent().stream().map(ListingResponse::from).toList());
    }

    @Transactional
    public ListingResponse update(String id, CurrentUser user, ListingRequest request) {
        Listing listing = loadOwned(id, user, false);
        checkCategory(request.categoryId());
        listing.update(request);
        listings.save(listing);
        if (listing.getStatus() == ListingStatus.PUBLISHED) {
            outbox.recordSkillEvent(EventTypes.SKILL_UPDATED, listing);
        }
        return ListingResponse.from(listing);
    }

    @Transactional
    public ListingResponse publish(String id, CurrentUser user) {
        Listing listing = loadOwned(id, user, false);
        listing.ensureCanBePublished();                      // 409 avant tout appel distant
        publicationGuard.check(listing.getOwnerId());        // Identity (compte actif) puis Reputation (score)
        listing.publish();
        listings.save(listing);
        outbox.recordSkillEvent(EventTypes.SKILL_PUBLISHED, listing);
        return ListingResponse.from(listing);
    }

    @Transactional
    public void archive(String id, CurrentUser user) {
        Listing listing = loadOwned(id, user, true);
        boolean wasPublished = listing.getStatus() == ListingStatus.PUBLISHED;
        listing.archive();
        listings.save(listing);
        if (wasPublished) {
            outbox.recordSkillEvent(EventTypes.SKILL_UPDATED, listing);
        }
    }

    @Transactional
    public long hideOwnerListings(String ownerId) {
        Query query = Query.query(Criteria.where("ownerId").is(ownerId)
                .and("status").is(ListingStatus.PUBLISHED));
        Update update = new Update().set("status", ListingStatus.HIDDEN).set("updatedAt", Instant.now());
        return mongo.updateMulti(query, update, Listing.class).getModifiedCount();
    }

    // ---- helpers ----

    private Listing find(String id) {
        return listings.findById(id).orElseThrow(() -> notFound(id));
    }


    private Listing loadOwned(String id, CurrentUser user, boolean allowAdmin) {
        Listing listing = find(id);
        boolean allowed = listing.isOwnedBy(user.id()) || (allowAdmin && user.isAdmin());
        if (!allowed) {
            if (listing.getStatus() == ListingStatus.PUBLISHED) {
                throw new com.skillloop.catalog.exception.ForbiddenException("Vous n'etes pas le proprietaire de cette annonce");
            }
            throw notFound(id);
        }
        return listing;
    }

    private void checkCategory(String categoryId) {
        if (!categories.existsById(categoryId)) {
            throw new BadRequestException("Categorie inconnue : " + categoryId);
        }
    }

    private NotFoundException notFound(String id) {
        return new NotFoundException("Annonce introuvable : " + id);
    }
}
