package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.event.AvisChangedEvent;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.service.ReputationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AvisServiceImplTest {

    private final AvisRepository avisRepository = mock(AvisRepository.class);
    private final ReputationService reputationService = mock(ReputationService.class);
    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final AvisServiceImpl avisService =
            new AvisServiceImpl(avisRepository, reputationService, eventPublisher);

    @Test
    void createSavesAvisAndRecalculatesTargetReputation() {
        Avis avis = new Avis();
        avis.setAuthorId("author");
        avis.setTargetUserId("target");
        avis.setRating(5);
        when(avisRepository.save(avis)).thenReturn(avis);

        assertSame(avis, avisService.create(avis));

        verify(reputationService).recalculate("target");
        verify(eventPublisher, never()).publishEvent(any(AvisChangedEvent.class));
    }

    @Test
    void createRejectsRatingOutsideAllowedRange() {
        Avis avis = new Avis();
        avis.setRating(6);

        assertThrows(ResponseStatusException.class, () -> avisService.create(avis));

        verifyNoInteractions(avisRepository, reputationService);
    }

    @Test
    void createRejectsSelfReview() {
        Avis avis = new Avis();
        avis.setAuthorId("same-user");
        avis.setTargetUserId("same-user");
        avis.setRating(4);

        assertThrows(ResponseStatusException.class, () -> avisService.create(avis));

        verifyNoInteractions(avisRepository, reputationService);
    }

    @Test
    void updatePublishesChangesForOldAndNewTargetAfterSavingAvis() {
        Avis existingAvis = new Avis();
        existingAvis.setTargetUserId("old-target");
        Avis updatedAvis = new Avis();
        updatedAvis.setTargetUserId("new-target");
        when(avisRepository.findById("avis-id")).thenReturn(Optional.of(existingAvis));
        when(avisRepository.save(existingAvis)).thenReturn(existingAvis);

        assertSame(existingAvis, avisService.update("avis-id", updatedAvis));

        ArgumentCaptor<AvisChangedEvent> eventCaptor = ArgumentCaptor.forClass(AvisChangedEvent.class);
        InOrder order = inOrder(avisRepository, eventPublisher);
        order.verify(avisRepository).save(existingAvis);
        order.verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(Set.of("old-target", "new-target"), eventCaptor.getValue().userIds());
        verify(reputationService, never()).recalculate(any());
    }

    @Test
    void deletePublishesTargetChangeAfterDeletingAvis() {
        Avis avis = new Avis();
        avis.setTargetUserId("target");
        when(avisRepository.findById("avis-id")).thenReturn(Optional.of(avis));

        avisService.delete("avis-id");

        ArgumentCaptor<AvisChangedEvent> eventCaptor = ArgumentCaptor.forClass(AvisChangedEvent.class);
        InOrder order = inOrder(avisRepository, eventPublisher);
        order.verify(avisRepository).delete(avis);
        order.verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(Set.of("target"), eventCaptor.getValue().userIds());
        verify(reputationService, never()).recalculate(any());
    }
}
