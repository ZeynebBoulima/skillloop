package com.skillloop.catalog.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reputation-service", url = "${catalog.clients.reputation.url:}")
public interface ReputationClient {

    @GetMapping("/users/{id}/trust-score")
    TrustScoreDto trustScore(@PathVariable("id") String id);
}
