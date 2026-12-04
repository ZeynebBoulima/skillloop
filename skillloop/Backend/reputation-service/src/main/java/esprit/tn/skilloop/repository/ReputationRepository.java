package esprit.tn.skilloop.repository;

import esprit.tn.skilloop.domain.Reputation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReputationRepository extends JpaRepository<Reputation, String> {

    Optional<Reputation> findByUserId(String userId);
}
