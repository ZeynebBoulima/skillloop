package esprit.tn.skilloop.event;

import esprit.tn.skilloop.service.ReputationService;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AvisChangedListenerTest {

    private final ReputationService reputationService = mock(ReputationService.class);
    private final AvisChangedListener listener = new AvisChangedListener(reputationService);

    @Test
    void updateEventRecalculatesBothAffectedUsers() {
        listener.onAvisChanged(new AvisChangedEvent(Set.of("old-target", "new-target")));

        verify(reputationService).recalculate("old-target");
        verify(reputationService).recalculate("new-target");
    }

    @Test
    void deleteEventRecalculatesOnlyItsTarget() {
        listener.onAvisChanged(new AvisChangedEvent(Set.of("target")));

        verify(reputationService).recalculate("target");
    }

    @Test
    void listenerRunsAsynchronouslyAfterCommitInNewTransaction() throws Exception {
        Method listenerMethod = AvisChangedListener.class
                .getMethod("onAvisChanged", AvisChangedEvent.class);

        assertNotNull(listenerMethod.getAnnotation(Async.class));
        assertEquals(TransactionPhase.AFTER_COMMIT,
                listenerMethod.getAnnotation(TransactionalEventListener.class).phase());
        assertEquals(Propagation.REQUIRES_NEW,
                listenerMethod.getAnnotation(Transactional.class).propagation());
    }
}
