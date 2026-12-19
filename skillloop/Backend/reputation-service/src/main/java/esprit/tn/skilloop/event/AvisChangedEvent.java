package esprit.tn.skilloop.event;

import java.util.Set;

public record AvisChangedEvent(Set<String> userIds) {
}
