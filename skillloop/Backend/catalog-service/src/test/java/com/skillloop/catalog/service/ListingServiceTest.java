package com.skillloop.catalog.service;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.domain.ListingStatus;
import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;
import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.dto.ListingResponse;
import com.skillloop.catalog.exception.BadRequestException;
import com.skillloop.catalog.exception.BusinessRuleException;
import com.skillloop.catalog.exception.ConflictException;
import com.skillloop.catalog.exception.ForbiddenException;
import com.skillloop.catalog.exception.NotFoundException;
import com.skillloop.catalog.messaging.OutboxService;
import com.skillloop.catalog.repository.CategoryRepository;
import com.skillloop.catalog.repository.ListingRepository;
import com.skillloop.catalog.security.CurrentUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock ListingRepository listings;
    @Mock CategoryRepository categories;
    @Mock OutboxService outbox;
    @Mock MongoTemplate mongo;
    @Mock PublicationGuard publicationGuard;
    @InjectMocks ListingService service;

    final CurrentUser owner = new CurrentUser("u-1", Set.of("STUDENT"));
    final CurrentUser other = new CurrentUser("u-2", Set.of("STUDENT"));
    final CurrentUser admin = new CurrentUser("u-9", Set.of("ADMIN"));

    static ListingRequest request() {
        return new ListingRequest(ListingType.OFFER, "Java", "programming", "Cours de Java", "POO",
                List.of("spring"), SkillLevel.INTERMEDIATE, SessionMode.ONLINE, 2, "Tunis", "fr");
    }

    private Listing stored(ListingStatus target) {
        Listing l = Listing.draft("u-1", request());
        if (target == ListingStatus.PUBLISHED) l.publish();
        when(listings.findById(l.getId())).thenReturn(Optional.of(l));
        return l;
    }

    @Test
    void createSavesDraftOwnedByCaller() {
        when(categories.existsById("programming")).thenReturn(true);
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        ListingResponse r = service.create(owner, request());

        assertEquals(ListingStatus.DRAFT, r.status());
        assertEquals("u-1", r.ownerId());
        verifyNoInteractions(outbox);
    }

    @Test
    void createRejectsUnknownCategory() {
        when(categories.existsById("programming")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> service.create(owner, request()));
        verify(listings, never()).save(any());
    }

    @Test
    void publishEmitsSkillPublished() {
        Listing l = stored(ListingStatus.DRAFT);
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        ListingResponse r = service.publish(l.getId(), owner);

        assertEquals(ListingStatus.PUBLISHED, r.status());
        verify(publicationGuard).check("u-1");
        verify(outbox).recordSkillEvent(eq("SkillPublished"), eq(l));
    }

    @Test
    void publishRefusedByGuardKeepsDraftAndEmitsNothing() {
        Listing l = stored(ListingStatus.DRAFT);
        doThrow(new BusinessRuleException("Compte non actif")).when(publicationGuard).check("u-1");

        assertThrows(BusinessRuleException.class, () -> service.publish(l.getId(), owner));

        assertEquals(ListingStatus.DRAFT, l.getStatus());
        verify(listings, never()).save(any());
        verifyNoInteractions(outbox);
    }

    @Test
    void publishTwiceIsConflict() {
        Listing l = stored(ListingStatus.PUBLISHED);

        assertThrows(ConflictException.class, () -> service.publish(l.getId(), owner));
        verifyNoInteractions(outbox, publicationGuard);   // 409 avant tout appel distant
    }

    @Test
    void strangerCannotPublishSomeoneElsesDraft() {
        Listing l = stored(ListingStatus.DRAFT);

        assertThrows(NotFoundException.class, () -> service.publish(l.getId(), other));
    }

    @Test
    void strangerGets403OnPublishedListingOfSomeoneElse() {
        Listing l = stored(ListingStatus.PUBLISHED);

        assertThrows(ForbiddenException.class, () -> service.update(l.getId(), other, request()));
    }

    @Test
    void draftIsHiddenFromOtherUsersButVisibleToOwnerAndStaff() {
        Listing l = stored(ListingStatus.DRAFT);

        assertThrows(NotFoundException.class, () -> service.get(l.getId(), other));
        assertEquals(l.getId(), service.get(l.getId(), owner).listingId());
        assertEquals(l.getId(), service.get(l.getId(), admin).listingId());
    }

    @Test
    void updatingPublishedListingEmitsSkillUpdated() {
        Listing l = stored(ListingStatus.PUBLISHED);
        when(categories.existsById("programming")).thenReturn(true);
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        service.update(l.getId(), owner, request());

        verify(outbox).recordSkillEvent(eq("SkillUpdated"), eq(l));
    }

    @Test
    void updatingDraftEmitsNothing() {
        Listing l = stored(ListingStatus.DRAFT);
        when(categories.existsById("programming")).thenReturn(true);
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        service.update(l.getId(), owner, request());

        verifyNoInteractions(outbox);
    }

    @Test
    void adminCanArchivePublishedListingAndEventIsEmitted() {
        Listing l = stored(ListingStatus.PUBLISHED);
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        service.archive(l.getId(), admin);

        assertEquals(ListingStatus.ARCHIVED, l.getStatus());
        verify(outbox).recordSkillEvent(eq("SkillUpdated"), eq(l));
    }
}
