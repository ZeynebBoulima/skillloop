package esprit.tn.skilloop.event;

import esprit.tn.skilloop.service.ReputationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AvisChangedListener {

    private static final Logger logger = LoggerFactory.getLogger(AvisChangedListener.class);

    private final ReputationService reputationService;

    public AvisChangedListener(ReputationService reputationService) {
        this.reputationService = reputationService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onAvisChanged(AvisChangedEvent event) {
        for (String userId : event.userIds()) {
            logger.info("Recalcul asynchrone [{}] pour userId {}", Thread.currentThread().getName(), userId);
            reputationService.recalculate(userId);
        }
    }
}
