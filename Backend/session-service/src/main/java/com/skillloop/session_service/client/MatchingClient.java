package com.skillloop.session_service.client;

import com.skillloop.session_service.client.dto.PropositionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "matching-service", url = "${skillloop.services.matching.url}")
public interface MatchingClient {

    @GetMapping("/api/propositions/{id}")
    PropositionResponse consulter(@RequestHeader("Authorization") String autorisation);
}