package esprit.tn.skilloop.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_session_event")
public class ProcessedSessionEvent {

    @Id
    @Column(length = 100)
    private String eventId;

    @Column(nullable = false)
    private Long sessionId;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    protected ProcessedSessionEvent() {
    }

    public ProcessedSessionEvent(String eventId, Long sessionId) {
        this.eventId = eventId;
        this.sessionId = sessionId;
        this.processedAt = LocalDateTime.now();
    }
}
