package esprit.tn.skilloop.repository;

import esprit.tn.skilloop.domain.Reputation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReputationRepository extends JpaRepository<Reputation, String> {
}
