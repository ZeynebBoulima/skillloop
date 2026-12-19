package esprit.tn.skilloop.repository;

import esprit.tn.skilloop.domain.Avis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvisRepository extends JpaRepository<Avis, String> {

    List<Avis> findByTargetUserId(String targetUserId);

    List<Avis> findByTargetUserIdOrderByCreatedAtDesc(String targetUserId);
}
