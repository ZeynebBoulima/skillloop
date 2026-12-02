package com.skillloop.catalog.service;

import com.skillloop.catalog.client.IdentityGateway;
import com.skillloop.catalog.client.ReputationGateway;
import com.skillloop.catalog.client.UserProfileDto;
import com.skillloop.catalog.exception.BusinessRuleException;
import com.skillloop.catalog.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicationGuardTest {

    @Mock IdentityGateway identity;
    @Mock ReputationGateway reputation;
    PublicationGuard guard;

    @BeforeEach
    void setUp() {
        guard = new PublicationGuard(identity, reputation, 40.0, true);
    }

    @Test
    void activeAccountWithGoodScoreIsAccepted() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("ACTIVE")));
        when(reputation.fetchScore("u-1")).thenReturn(Optional.of(72.0));

        assertDoesNotThrow(() -> guard.check("u-1"));
    }

    @Test
    void suspendedAccountIsRefused() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("SUSPENDED")));

        assertThrows(BusinessRuleException.class, () -> guard.check("u-1"));
        verifyNoInteractions(reputation);
    }

    @Test
    void unknownAccountIsRefused() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.empty());

        assertThrows(BusinessRuleException.class, () -> guard.check("u-1"));
    }

    @Test
    void identityDownRefusesPublicationWith503() {
        when(identity.fetchProfile("u-1")).thenThrow(new RuntimeException("connection refused"));

        assertThrows(ServiceUnavailableException.class, () -> guard.check("u-1"));
        verifyNoInteractions(reputation);
    }

    @Test
    void lowTrustScoreIsRefused() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("ACTIVE")));
        when(reputation.fetchScore("u-1")).thenReturn(Optional.of(39.0));

        assertThrows(BusinessRuleException.class, () -> guard.check("u-1"));
    }

    @Test
    void scoreEqualToThresholdIsAccepted() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("ACTIVE")));
        when(reputation.fetchScore("u-1")).thenReturn(Optional.of(40.0));

        assertDoesNotThrow(() -> guard.check("u-1"));
    }

    @Test
    void reputationDownStillAcceptsPublication() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("ACTIVE")));
        when(reputation.fetchScore("u-1")).thenThrow(new RuntimeException("timeout"));

        assertDoesNotThrow(() -> guard.check("u-1"));
    }

    @Test
    void newcomerWithoutScoreIsAccepted() {
        when(identity.fetchProfile("u-1")).thenReturn(Optional.of(new UserProfileDto("ACTIVE")));
        when(reputation.fetchScore("u-1")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> guard.check("u-1"));
    }

    @Test
    void disabledChecksCallNobody() {
        new PublicationGuard(identity, reputation, 40.0, false).check("u-1");

        verifyNoInteractions(identity, reputation);
    }
}
