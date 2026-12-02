package com.skillloop.catalog.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
public class IdentityGateway {

    private final IdentityClient client;

    public IdentityGateway(IdentityClient client) {
        this.client = client;
    }

    @Retry(name = "identity")
    @CircuitBreaker(name = "identity")
    public Optional<UserProfileDto> fetchProfile(String userId) {
        try {
            return Optional.ofNullable(client.publicProfile(userId));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        }
    }
}
