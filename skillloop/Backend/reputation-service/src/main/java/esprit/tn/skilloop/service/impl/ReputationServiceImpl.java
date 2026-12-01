package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Reputation;
import esprit.tn.skilloop.repository.ReputationRepository;
import esprit.tn.skilloop.service.ReputationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ReputationServiceImpl implements ReputationService {

    private final ReputationRepository reputationRepository;

    public ReputationServiceImpl(ReputationRepository reputationRepository) {
        this.reputationRepository = reputationRepository;
    }

    @Override
    public Reputation create(Reputation reputation) {
        return reputationRepository.save(reputation);
    }

    @Override
    public Reputation update(String id, Reputation updatedReputation) {
        Reputation reputation = findById(id);
        reputation.setUserId(updatedReputation.getUserId());
        reputation.setAverageRating(updatedReputation.getAverageRating());
        reputation.setReviewsCount(updatedReputation.getReviewsCount());
        reputation.setCompletedSessions(updatedReputation.getCompletedSessions());
        reputation.setScore(updatedReputation.getScore());
        reputation.setLevel(updatedReputation.getLevel());
        return reputationRepository.save(reputation);
    }

    @Override
    @Transactional(readOnly = true)
    public Reputation findById(String id) {
        return reputationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reputation introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reputation> findAll() {
        return reputationRepository.findAll();
    }

    @Override
    public void delete(String id) {
        reputationRepository.delete(findById(id));
    }
}
