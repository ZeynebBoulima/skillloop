package com.skillloop.catalog.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "identity-service", url = "${catalog.clients.identity.url:}")
public interface IdentityClient {

    @GetMapping("/users/{id}/public-profile")
    UserProfileDto publicProfile(@PathVariable("id") String id);
}
