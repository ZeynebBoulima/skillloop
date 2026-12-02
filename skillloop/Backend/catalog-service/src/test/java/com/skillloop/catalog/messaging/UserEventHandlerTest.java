package com.skillloop.catalog.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillloop.catalog.repository.ProcessedEventRepository;
import com.skillloop.catalog.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserEventHandlerTest {

    @Mock ProcessedEventRepository processed;
    @Mock ListingService listings;
    UserEventHandler handler;

    @BeforeEach
    void setUp() {
        handler = new UserEventHandler(new ObjectMapper(), processed, listings);
    }

    private static String event(String id, String type) {
        return "{\"eventId\":\"" + id + "\",\"type\":\"" + type + "\",\"version\":1,"
                + "\"payload\":{\"userId\":\"u-12\"}}";
    }

    @Test
    void userSuspendedHidesListingsAndMarksEventProcessed() {
        when(processed.existsById("e-1")).thenReturn(false);
        when(listings.hideOwnerListings("u-12")).thenReturn(3L);

        handler.handle(event("e-1", "UserSuspended"));

        verify(listings).hideOwnerListings("u-12");
        verify(processed).save(any(ProcessedEvent.class));
    }

    @Test
    void userDeletedAlsoHidesListings() {
        when(processed.existsById("e-2")).thenReturn(false);
        when(listings.hideOwnerListings("u-12")).thenReturn(0L);

        handler.handle(event("e-2", "UserDeleted"));

        verify(listings).hideOwnerListings("u-12");
    }

    @Test
    void duplicateEventIsIgnored() {
        when(processed.existsById("e-1")).thenReturn(true);

        handler.handle(event("e-1", "UserSuspended"));

        verifyNoInteractions(listings);
        verify(processed, never()).save(any());
    }

    @Test
    void unrelatedEventIsIgnored() {
        handler.handle(event("e-3", "UserRegistered"));

        verifyNoInteractions(listings, processed);
    }

    @Test
    void malformedMessageIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> handler.handle("not json"));
    }
}
