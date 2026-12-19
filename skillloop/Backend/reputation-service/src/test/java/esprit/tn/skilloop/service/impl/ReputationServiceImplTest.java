package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.domain.Reputation;
import esprit.tn.skilloop.domain.ReputationLevel;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.repository.ReputationRepository;
import esprit.tn.skilloop.web.dto.ReputationDetailsResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

    @Test
    void recalculateResetsMetricsWhenLastAvisIsGoneAndKeepsCompletedSessions() {
        Reputation existing = new Reputation();
        existing.setUserId("target");
        existing.setAverageRating(4.5);
        existing.setReviewsCount(2);
        existing.setCompletedSessions(7);
        existing.setScore(90);
        existing.setLevel(ReputationLevel.TOP);
        when(avisRepository.findByTargetUserId("target")).thenReturn(List.of());
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.of(existing));
        when(reputationRepository.save(existing)).thenReturn(existing);

        Reputation reputation = reputationService.recalculate("target");

        assertEquals(0.0, reputation.getAverageRating());
        assertEquals(0, reputation.getReviewsCount());
        assertEquals(0, reputation.getScore());
        assertEquals(ReputationLevel.NEWCOMER, reputation.getLevel());
        assertEquals(7, reputation.getCompletedSessions());
    }

    @Test
    void recordCompletedSessionIncrementsCountWithoutChangingReviewMetrics() {
        Reputation existing = new Reputation();
        existing.setUserId("target");
        existing.setCompletedSessions(2);
        existing.setAverageRating(4.5);
        existing.setReviewsCount(3);
        existing.setScore(90);
        existing.setLevel(ReputationLevel.TOP);
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.of(existing));
        when(reputationRepository.save(existing)).thenReturn(existing);

        Reputation reputation = reputationService.recordCompletedSession("target");

        assertEquals(3, reputation.getCompletedSessions());
        assertEquals(4.5, reputation.getAverageRating());
        assertEquals(3, reputation.getReviewsCount());
        assertEquals(90, reputation.getScore());
        assertEquals(ReputationLevel.TOP, reputation.getLevel());
        assertNotNull(reputation.getUpdatedAt());
    }

    @Test
    void recordCompletedSessionCreatesDefaultReputationWhenMissing() {
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.empty());
        when(reputationRepository.save(any(Reputation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reputation reputation = reputationService.recordCompletedSession("target");

        assertEquals("target", reputation.getUserId());
        assertEquals(1, reputation.getCompletedSessions());
        assertEquals(0.0, reputation.getAverageRating());
        assertEquals(0, reputation.getReviewsCount());
        assertEquals(0, reputation.getScore());
        assertEquals(ReputationLevel.NEWCOMER, reputation.getLevel());
        assertNotNull(reputation.getUpdatedAt());
    }

    @Test
    void getDetailsReturnsReputationAndNewestReviews() {
        Reputation reputation = new Reputation();
        reputation.setUserId("target");
        reputation.setAverageRating(4.5);
        reputation.setReviewsCount(2);
        reputation.setCompletedSessions(6);
        reputation.setScore(90);
        reputation.setLevel(ReputationLevel.TOP);
        reputation.setUpdatedAt(LocalDateTime.of(2026, 12, 19, 10, 0));

        Avis newestAvis = avis("review-2", "session-2", "author-2", 5, "Excellent",
                LocalDateTime.of(2026, 12, 18, 12, 0));
        Avis olderAvis = avis("review-1", "session-1", "author-1", 4, "Bien",
                LocalDateTime.of(2026, 12, 17, 12, 0));
        when(reputationRepository.findByUserId("target")).thenReturn(Optional.of(reputation));
        when(avisRepository.findByTargetUserIdOrderByCreatedAtDesc("target"))
                .thenReturn(List.of(newestAvis, olderAvis));

        ReputationDetailsResponse details = reputationService.getDetails("target");

        assertEquals("target", details.userId());
        assertEquals(4.5, details.averageRating());
        assertEquals(2, details.reviewsCount());
        assertEquals(6, details.completedSessions());
        assertEquals(90, details.score());
        assertEquals(ReputationLevel.TOP, details.level());
        assertEquals(reputation.getUpdatedAt(), details.updatedAt());
        assertEquals(List.of("review-2", "review-1"),
                details.reviews().stream().map(ReputationDetailsResponse.Review::id).toList());
        assertEquals("session-2", details.reviews().get(0).sessionId());
        assertEquals("author-2", details.reviews().get(0).authorId());
        assertEquals(5, details.reviews().get(0).rating());
        assertEquals("Excellent", details.reviews().get(0).comment());
        assertEquals(newestAvis.getCreatedAt(), details.reviews().get(0).createdAt());
        verify(avisRepository).findByTargetUserIdOrderByCreatedAtDesc("target");
    }

    @Test
    void getDetailsReturnsNotFoundWhenReputationDoesNotExist() {
        when(reputationRepository.findByUserId("missing")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reputationService.getDetails("missing"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(avisRepository, never()).findByTargetUserIdOrderByCreatedAtDesc("missing");
    }

    private Avis avis(int rating) {
        Avis avis = new Avis();
        avis.setRating(rating);
        return avis;
    }

    private Avis avis(
            String id,
            String sessionId,
            String authorId,
            int rating,
            String comment,
            LocalDateTime createdAt) {
        Avis avis = new Avis();
        avis.setId(id);
        avis.setSessionId(sessionId);
        avis.setAuthorId(authorId);
        avis.setTargetUserId("target");
        avis.setRating(rating);
        avis.setComment(comment);
        avis.setCreatedAt(createdAt);
        return avis;
    }
}
