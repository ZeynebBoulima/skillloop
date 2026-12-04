package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.service.ReputationService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AvisServiceImplTest {

    private final AvisRepository avisRepository = mock(AvisRepository.class);
    private final ReputationService reputationService = mock(ReputationService.class);
    private final AvisServiceImpl avisService = new AvisServiceImpl(avisRepository, reputationService);

    @Test
    void createSavesAvisAndRecalculatesTargetReputation() {
        Avis avis = new Avis();
        avis.setAuthorId("author");
        avis.setTargetUserId("target");
        avis.setRating(5);
        when(avisRepository.save(avis)).thenReturn(avis);

        assertSame(avis, avisService.create(avis));

        verify(reputationService).recalculate("target");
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
}
