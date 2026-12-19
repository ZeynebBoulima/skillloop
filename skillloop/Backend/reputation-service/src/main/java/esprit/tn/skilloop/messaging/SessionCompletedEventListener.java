package esprit.tn.skilloop.messaging;

import esprit.tn.skilloop.domain.ProcessedSessionEvent;
import esprit.tn.skilloop.repository.ProcessedSessionEventRepository;
import esprit.tn.skilloop.service.ReputationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
public class SessionCompletedEventListener {

    private final ProcessedSessionEventRepository processedEventRepository;
    private final ReputationService reputationService;

    public SessionCompletedEventListener(
            ProcessedSessionEventRepository processedEventRepository,
            ReputationService reputationService) {
        this.processedEventRepository = processedEventRepository;
        this.reputationService = reputationService;
    }

    @RabbitListener(queues = "${app.rabbitmq.session-completed.queue}")
    @Transactional
    public void onSessionCompleted(SessionCompletedEvent event) {
        validate(event);

        if (processedEventRepository.existsById(event.getEventId())) {
            return;
        }

        processedEventRepository.saveAndFlush(
                new ProcessedSessionEvent(event.getEventId(), event.getSessionId()));

        Set<String> processedUsers = new HashSet<>();
        for (SessionCompletedEvent.Participant participant : event.getParticipants()) {
            if (Boolean.TRUE.equals(participant.getAttended())) {
                String userId = participant.getUserId().toString();
                if (processedUsers.add(userId)) {
                    reputationService.recordCompletedSession(userId);
                }
            }
        }
    }

    private void validate(SessionCompletedEvent event) {
        if (event == null
                || event.getEventId() == null
                || event.getEventId().isBlank()
                || event.getSessionId() == null
                || event.getParticipants() == null
                || event.getParticipants().isEmpty()) {
            throw new IllegalArgumentException("Invalid SessionCompleted event");
        }

        for (SessionCompletedEvent.Participant participant : event.getParticipants()) {
            if (participant == null || participant.getAttended() == null) {
                throw new IllegalArgumentException("Invalid participant in SessionCompleted event");
            }
            if (Boolean.TRUE.equals(participant.getAttended())
                    && participant.getUserId() == null) {
                throw new IllegalArgumentException("Attended participant must have a userId");
            }
        }
    }
}
