package com.skillloop.catalog.service;

import com.skillloop.catalog.client.IdentityGateway;
import com.skillloop.catalog.client.ReputationGateway;
import com.skillloop.catalog.client.UserProfileDto;
import com.skillloop.catalog.exception.BusinessRuleException;
import com.skillloop.catalog.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class PublicationGuard {

    private static final Logger log = LoggerFactory.getLogger(PublicationGuard.class);

    private final IdentityGateway identity;
    private final ReputationGateway reputation;
    private final double minTrustScore;
    private final boolean enabled;

    public PublicationGuard(IdentityGateway identity, ReputationGateway reputation,
                            @Value("${catalog.publication.min-trust-score:40}") double minTrustScore,
                            @Value("${catalog.publication.checks-enabled:true}") boolean enabled) {
        this.identity = identity;
        this.reputation = reputation;
        this.minTrustScore = minTrustScore;
        this.enabled = enabled;
    }

    public void check(String ownerId) {
        if (!enabled) {
            log.warn("Verifications de publication desactivees (catalog.publication.checks-enabled=false)");
            return;
        }
        checkAccountIsActive(ownerId);
        checkTrustScore(ownerId);
    }

    private void checkAccountIsActive(String ownerId) {
        Optional<UserProfileDto> profile;
        try {
            profile = identity.fetchProfile(ownerId);
        } catch (Exception e) {
            log.warn("Identity indisponible : {}", e.toString());
            throw new ServiceUnavailableException("Service Identity indisponible : publication impossible pour le moment");
        }
        if (profile.isEmpty()) {
            throw new BusinessRuleException("Compte introuvable : publication refusee");
        }
        if (!profile.get().active()) {
            throw new BusinessRuleException("Compte non actif : publication refusee");
        }
    }

    private void checkTrustScore(String ownerId) {
        Optional<Double> score;
        try {
            score = reputation.fetchScore(ownerId);
        } catch (Exception e) {
            log.warn("Reputation indisponible, publication acceptee sans controle du score : {}", e.toString());
            return;
        }
        if (score.isPresent() && score.get() < minTrustScore) {
            throw new BusinessRuleException("Score de confiance insuffisant (" + score.get()
                    + " pour un minimum de " + minTrustScore + ") : publication refusee");
        }
    }
}
