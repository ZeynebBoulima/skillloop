package esprit.tn.skilloop.messaging;

import java.util.List;

public class SessionCompletedEvent {

    private String eventId;
    private Long sessionId;
    private List<Participant> participants;

    public SessionCompletedEvent() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Participant> participants) {
        this.participants = participants;
    }

    public static class Participant {

        private Long userId;
        private Boolean attended;

        public Participant() {
        }

        public Participant(Long userId, Boolean attended) {
            this.userId = userId;
            this.attended = attended;
        }

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Boolean getAttended() {
            return attended;
        }

        public void setAttended(Boolean attended) {
            this.attended = attended;
        }
    }
}
