package com.skillloop.catalog.controller;

import com.skillloop.catalog.domain.Listing;
import com.skillloop.catalog.dto.ListingRequest;
import com.skillloop.catalog.dto.ListingResponse;
import com.skillloop.catalog.domain.ListingType;
import com.skillloop.catalog.domain.SessionMode;
import com.skillloop.catalog.domain.SkillLevel;
import com.skillloop.catalog.config.SecurityConfig;
import com.skillloop.catalog.exception.NotFoundException;
import com.skillloop.catalog.security.CurrentUser;
import com.skillloop.catalog.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ListingController.class)
@Import(SecurityConfig.class)
class ListingControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ListingService service;
    @MockBean JwtDecoder jwtDecoder;

    static final String BODY = """
            {"type":"OFFER","skillName":"Java","categoryId":"programming","title":"Cours de Java",
             "description":"POO","tags":["spring"],"level":"INTERMEDIATE","mode":"ONLINE",
             "priceCredits":2,"campus":"Tunis","language":"fr"}""";

    private ListingResponse sample() {
        ListingRequest req = new ListingRequest(ListingType.OFFER, "Java", "programming", "Cours de Java", "POO",
                List.of("spring"), SkillLevel.INTERMEDIATE, SessionMode.ONLINE, 2, "Tunis", "fr");
        return ListingResponse.from(Listing.draft("u-12", req));
    }

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/listings/abc")).andExpect(status().isUnauthorized());
    }

    @Test
    void studentCanCreateListing() throws Exception {
        when(service.create(any(CurrentUser.class), any(ListingRequest.class))).thenReturn(sample());

        mvc.perform(post("/listings")
                        .with(jwt().jwt(j -> j.subject("u-12")).authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.ownerId").value("u-12"));
    }

    @Test
    void moderatorCannotCreateListing() throws Exception {
        mvc.perform(post("/listings")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MODERATOR")))
                        .contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidBodyIsRejectedWithFieldErrors() throws Exception {
        mvc.perform(post("/listings")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"OFFER\",\"priceCredits\":500}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.priceCredits").exists())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void unknownListingReturns404() throws Exception {
        when(service.get(eq("nope"), any(CurrentUser.class))).thenThrow(new NotFoundException("Annonce introuvable : nope"));

        mvc.perform(get("/listings/nope")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Annonce introuvable : nope"));
    }
}
