package com.skillloop.session_service.service;

import com.skillloop.session_service.exception.ServiceIndisponibleException;
import feign.FeignException;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppelResilient {

    private static final int TENTATIVES = 3;
    private static final long PAUSE_MS = 200;

    private final CircuitBreakerFactory<?, ?> factory;

    public <T> T executer(String nomService, Supplier<T> appel, String messageIndisponible) {
        return factory.create(nomService).run(
                () -> avecRetry(appel),
                erreur -> {
                    // Fallback : service en panne, lent, ou circuit ouvert
                    log.warn("Appel à {} impossible : {}", nomService, erreur.toString());
                    throw new ServiceIndisponibleException(messageIndisponible);
                });
    }

    private <T> T avecRetry(Supplier<T> appel) {
        RuntimeException derniere = null;
        for (int i = 1; i <= TENTATIVES; i++) {
            try {
                return appel.get();
            } catch (RetryableException | FeignException.FeignServerException e) {
                // Panne réseau ou erreur 5xx : on réessaie
                derniere = e;
                log.warn("Tentative {}/{} échouée : {}", i, TENTATIVES, e.getMessage());
                try {
                    Thread.sleep(PAUSE_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        throw derniere;
    }
}