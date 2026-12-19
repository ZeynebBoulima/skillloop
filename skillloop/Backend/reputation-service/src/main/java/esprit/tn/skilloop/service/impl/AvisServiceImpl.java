package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.event.AvisChangedEvent;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.service.AvisService;
import esprit.tn.skilloop.service.ReputationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AvisServiceImpl implements AvisService {

    private final AvisRepository avisRepository;
    private final ReputationService reputationService;
    private final ApplicationEventPublisher eventPublisher;

    public AvisServiceImpl(
            AvisRepository avisRepository,
            ReputationService reputationService,
            ApplicationEventPublisher eventPublisher) {
        this.avisRepository = avisRepository;
        this.reputationService = reputationService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Avis create(Avis avis) {
        if (avis.getRating() < 1 || avis.getRating() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La note doit être comprise entre 1 et 5");
        }
        if (avis.getAuthorId() != null && avis.getAuthorId().equals(avis.getTargetUserId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'auteur ne peut pas évaluer lui-même");
        }

        Avis savedAvis = avisRepository.save(avis);
        reputationService.recalculate(savedAvis.getTargetUserId());
        return savedAvis;
    }

    @Override
    public Avis update(String id, Avis updatedAvis) {
        Avis avis = findById(id);
        String oldTargetUserId = avis.getTargetUserId();
        avis.setSessionId(updatedAvis.getSessionId());
        avis.setAuthorId(updatedAvis.getAuthorId());
        avis.setTargetUserId(updatedAvis.getTargetUserId());
        avis.setRating(updatedAvis.getRating());
        avis.setComment(updatedAvis.getComment());
        Avis savedAvis = avisRepository.save(avis);
        publishReputationChange(oldTargetUserId, savedAvis.getTargetUserId());
        return savedAvis;
    }

    @Override
    @Transactional(readOnly = true)
    public Avis findById(String id) {
        return avisRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Avis introuvable avec l'id : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Avis> findAll() {
        return avisRepository.findAll();
    }

    @Override
    public void delete(String id) {
        Avis avis = findById(id);
        String targetUserId = avis.getTargetUserId();
        avisRepository.delete(avis);
        publishReputationChange(targetUserId);
    }

    private void publishReputationChange(String... userIds) {
        Set<String> affectedUserIds = new LinkedHashSet<>();
        for (String userId : userIds) {
            if (userId != null) {
                affectedUserIds.add(userId);
            }
        }
        if (!affectedUserIds.isEmpty()) {
            eventPublisher.publishEvent(new AvisChangedEvent(affectedUserIds));
        }
    }
}
