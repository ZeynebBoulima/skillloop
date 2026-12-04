package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.domain.Reputation;
import esprit.tn.skilloop.domain.ReputationLevel;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.repository.ReputationRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReputationServiceImplTest {

    private final AvisRepository avisRepository = mock(AvisRepository.class);
    private final ReputationRepository reputationRepository = mock(ReputationRepository.class);
    private final ReputationServiceImpl reputationService =
            new ReputationServiceImpl(reputationRepository, avisRepository);

    @Test
    void recalculateCreatesReputationAndAssignsTopAtScore85() {
        when(avisRepository.findByTargetUserId("target")).thenReturn(List.of(
                avis(5), avis(4), avis(4), avis(4)));
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.empty());
        when(reputationRepository.save(any(Reputation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reputation reputation = reputationService.recalculate("target");

        assertEquals("target", reputation.getUserId());
        assertEquals(4.25, reputation.getAverageRating());
        assertEquals(4, reputation.getReviewsCount());
        assertEquals(85, reputation.getScore());
        assertEquals(ReputationLevel.TOP, reputation.getLevel());
        assertNotNull(reputation.getUpdatedAt());
    }

    @Test
    void recalculateAssignsReliableAtScore60AndKeepsCompletedSessions() {
        Reputation existing = new Reputation();
        existing.setCompletedSessions(8);
        when(avisRepository.findByTargetUserId("target")).thenReturn(List.of(avis(3)));
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.of(existing));
        when(reputationRepository.save(existing)).thenReturn(existing);

        Reputation reputation = reputationService.recalculate("target");

        assertEquals(60, reputation.getScore());
        assertEquals(ReputationLevel.RELIABLE, reputation.getLevel());
        assertEquals(8, reputation.getCompletedSessions());
    }

    @Test
    void recalculateAssignsNewcomerBelowScore60() {
        when(avisRepository.findByTargetUserId("target")).thenReturn(List.of(avis(2)));
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.empty());
        when(reputationRepository.save(any(Reputation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reputation reputation = reputationService.recalculate("target");

        assertEquals(40, reputation.getScore());
        assertEquals(ReputationLevel.NEWCOMER, reputation.getLevel());
    }

    private Avis avis(int rating) {
        Avis avis = new Avis();
        avis.setRating(rating);
        return avis;
    }
}
