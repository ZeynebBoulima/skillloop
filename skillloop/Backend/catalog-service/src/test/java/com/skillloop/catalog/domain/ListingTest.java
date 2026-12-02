package com.skillloop.catalog.domain;

import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.exception.ConflictException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingTest {

    static ListingRequest request() {
        return new ListingRequest(ListingType.OFFER, " Java ", "programming", " Cours de Java ", "POO et collections",
                List.of(" Spring ", "spring", "JPA"), SkillLevel.INTERMEDIATE, SessionMode.ONLINE, 2, "Tunis", "FR");
    }

    @Test
    void draftIsNormalizedAndNotVerified() {
        Listing l = Listing.draft("u-1", request());

        assertNotNull(l.getId());
        assertEquals("u-1", l.getOwnerId());
        assertEquals(ListingStatus.DRAFT, l.getStatus());
        assertFalse(l.isVerified());
        assertNull(l.getPublishedAt());
        assertEquals("Java", l.getSkillName());
        assertEquals("Cours de Java", l.getTitle());
        assertEquals("fr", l.getLanguage());
        assertEquals(List.of("spring", "jpa"), l.getTags());
    }

    @Test
    void publishThenArchive() {
        Listing l = Listing.draft("u-1", request());

        l.publish();
        assertEquals(ListingStatus.PUBLISHED, l.getStatus());
        assertNotNull(l.getPublishedAt());

        l.archive();
        assertEquals(ListingStatus.ARCHIVED, l.getStatus());
    }

    @Test
    void cannotPublishTwice() {
        Listing l = Listing.draft("u-1", request());
        l.publish();
        assertThrows(ConflictException.class, l::publish);
    }

    @Test
    void archivedListingCannotBeUpdatedNorArchivedAgain() {
        Listing l = Listing.draft("u-1", request());
        l.archive();
        assertThrows(ConflictException.class, () -> l.update(request()));
        assertThrows(ConflictException.class, l::archive);
    }
}
