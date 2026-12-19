package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.domain.Reputation;
import esprit.tn.skilloop.domain.ReputationLevel;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.repository.ReputationRepository;
import esprit.tn.skilloop.service.ReputationService;
import esprit.tn.skilloop.web.dto.ReputationDetailsResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ReputationServiceImpl implements ReputationService {

    private final ReputationRepository reputationRepository;
    private final AvisRepository avisRepository;

    public ReputationServiceImpl(ReputationRepository reputationRepository, AvisRepository avisRepository) {
        this.reputationRepository = reputationRepository;
        this.avisRepository = avisRepository;
    }

    @Override
    public Reputation create(Reputation reputation) {
        return reputationRepository.save(reputation);
    }

    @Override
    public Reputation recalculate(String userId) {
        List<Avis> avisList = avisRepository.findByTargetUserId(userId);
        double averageRating = avisList.stream()
                .mapToInt(Avis::getRating)
                .average()
                .orElse(0.0);
        int score = (int) Math.round(averageRating * 20);
        ReputationLevel level = score < 60
                ? ReputationLevel.NEWCOMER
                : score < 85 ? ReputationLevel.RELIABLE : ReputationLevel.TOP;

        Reputation reputation = reputationRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Reputation newReputation = new Reputation();
                    newReputation.setUserId(userId);
                    return newReputation;
                });
        reputation.setAverageRating(averageRating);
        reputation.setReviewsCount(avisList.size());
        reputation.setScore(score);
        reputation.setLevel(level);
        reputation.setUpdatedAt(LocalDateTime.now());
        return reputationRepository.save(reputation);
    }

    @Override
    public Reputation recordCompletedSession(String userId) {
        Reputation reputation = reputationRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Reputation newReputation = new Reputation();
                    newReputation.setUserId(userId);
                    newReputation.setLevel(ReputationLevel.NEWCOMER);
                    return newReputation;
                });
        reputation.setCompletedSessions(reputation.getCompletedSessions() + 1);
        reputation.setUpdatedAt(LocalDateTime.now());
        return reputationRepository.save(reputation);
    }

    @Override
    @Transactional(readOnly = true)
    public ReputationDetailsResponse getDetails(String userId) {
        Reputation reputation = reputationRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Réputation introuvable pour l'utilisateur : " + userId));

        List<ReputationDetailsResponse.Review> reviews =
                avisRepository.findByTargetUserIdOrderByCreatedAtDesc(userId).stream()
                        .map(avis -> new ReputationDetailsResponse.Review(
                                avis.getId(),
                                avis.getSessionId(),
                                avis.getAuthorId(),
                                avis.getRating(),
                                avis.getComment(),
                                avis.getCreatedAt()))
                        .toList();

        return new ReputationDetailsResponse(
                reputation.getUserId(),
                reputation.getAverageRating(),
                reputation.getReviewsCount(),
                reputation.getCompletedSessions(),
                reputation.getScore(),
                reputation.getLevel(),
                reputation.getUpdatedAt(),
                reviews);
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
