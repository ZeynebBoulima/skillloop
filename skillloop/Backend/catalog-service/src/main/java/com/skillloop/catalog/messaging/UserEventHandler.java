package com.skillloop.catalog.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillloop.catalog.repository.ProcessedEventRepository;
import com.skillloop.catalog.service.ListingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserEventHandler {

    private static final Logger log = LoggerFactory.getLogger(UserEventHandler.class);

    private final ObjectMapper mapper;
    private final ProcessedEventRepository processed;
    private final ListingService listings;

    public UserEventHandler(ObjectMapper mapper, ProcessedEventRepository processed, ListingService listings) {
        this.mapper = mapper;
        this.processed = processed;
        this.listings = listings;
    }

    @Transactional
    public void handle(String message) {
        JsonNode root;
        try {
            root = mapper.readTree(message);
        } catch (Exception e) {
            throw new IllegalArgumentException("Message Kafka illisible : " + e.getMessage(), e);
        }
        String eventId = root.path("eventId").asText(null);
        String type = root.path("type").asText(null);
        if (eventId == null || type == null) {
            throw new IllegalArgumentException("Enveloppe invalide : eventId ou type manquant");
        }
        if (!EventTypes.USER_SUSPENDED.equals(type) && !EventTypes.USER_DELETED.equals(type)) {
            return; // evenement qui ne concerne pas Catalog
        }
        if (processed.existsById(eventId)) {
            log.debug("Evenement {} deja traite, ignore", eventId);
            return;
        }
        String userId = root.path("payload").path("userId").asText(null);
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("payload.userId manquant dans l'evenement " + eventId);
        }
        long hidden = listings.hideOwnerListings(userId);
        processed.save(new ProcessedEvent(eventId));
        log.info("{} : {} annonce(s) de l'utilisateur {} masquee(s)", type, hidden, userId);
    }
}
