package esprit.tn.skilloop.messaging;

import esprit.tn.skilloop.domain.ProcessedSessionEvent;
import esprit.tn.skilloop.repository.ProcessedSessionEventRepository;
import esprit.tn.skilloop.service.ReputationService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SessionCompletedEventListenerTest {

    private final ProcessedSessionEventRepository processedEventRepository =
            mock(ProcessedSessionEventRepository.class);
    private final ReputationService reputationService = mock(ReputationService.class);
    private final SessionCompletedEventListener listener =
            new SessionCompletedEventListener(processedEventRepository, reputationService);

    @Test
    void incrementsReputationOnlyForAttendedParticipants() {
        when(processedEventRepository.existsById("event-1")).thenReturn(false);

        listener.onSessionCompleted(event(
                new SessionCompletedEvent.Participant(1L, true),
                new SessionCompletedEvent.Participant(2L, false),
                new SessionCompletedEvent.Participant(1L, true)));

        verify(processedEventRepository).saveAndFlush(any(ProcessedSessionEvent.class));
        verify(reputationService).recordCompletedSession("1");
        verify(reputationService, never()).recordCompletedSession("2");
    }

    @Test
    void ignoresAlreadyProcessedEvent() {
        when(processedEventRepository.existsById("event-1")).thenReturn(true);

        listener.onSessionCompleted(event(new SessionCompletedEvent.Participant(1L, true)));

        verify(processedEventRepository, never()).saveAndFlush(any(ProcessedSessionEvent.class));
        verify(reputationService, never()).recordCompletedSession("1");
    }

    @Test
    void rejectsAttendedParticipantWithoutUserId() {
        when(processedEventRepository.existsById("event-1")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> listener.onSessionCompleted(event(new SessionCompletedEvent.Participant(null, true))));

        verify(processedEventRepository, never()).saveAndFlush(any(ProcessedSessionEvent.class));
        verify(reputationService, never()).recordCompletedSession(any());
    }

    @Test
    void convertsSessionCompletedJsonPayload() {
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setInferredArgumentType(SessionCompletedEvent.class);
        Message message = new Message(
                """
                        {"eventId":"event-1","sessionId":42,"participants":[
                          {"userId":1,"attended":true}
                        ]}
                        """.getBytes(StandardCharsets.UTF_8),
                properties);

        SessionCompletedEvent event = (SessionCompletedEvent) new JacksonJsonMessageConverter()
                .fromMessage(message);

        assertEquals("event-1", event.getEventId());
        assertEquals(42L, event.getSessionId());
        assertEquals(1L, event.getParticipants().get(0).getUserId());
        assertEquals(Boolean.TRUE, event.getParticipants().get(0).getAttended());
    }

    private SessionCompletedEvent event(SessionCompletedEvent.Participant... participants) {
        SessionCompletedEvent event = new SessionCompletedEvent();
        event.setEventId("event-1");
        event.setSessionId(42L);
        event.setParticipants(List.of(participants));
        return event;
    }
}
