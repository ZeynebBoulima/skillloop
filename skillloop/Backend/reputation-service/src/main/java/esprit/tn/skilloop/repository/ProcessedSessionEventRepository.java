package esprit.tn.skilloop.repository;

import esprit.tn.skilloop.domain.ProcessedSessionEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedSessionEventRepository extends JpaRepository<ProcessedSessionEvent, String> {
}
