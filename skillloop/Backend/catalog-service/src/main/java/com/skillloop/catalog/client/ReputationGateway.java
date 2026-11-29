package com.skillloop.catalog.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ReputationGateway {

    private final ReputationClient client;

    public ReputationGateway(ReputationClient client) {
        this.client = client;
    }

    @Retry(name = "reputation")
    @CircuitBreaker(name = "reputation")
    public Optional<Double> fetchScore(String userId) {
        try {
            TrustScoreDto dto = client.trustScore(userId);
            return dto == null ? Optional.empty() : Optional.ofNullable(dto.score());
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        }
    }
}
