package esprit.tn.skilloop.service.impl;

import esprit.tn.skilloop.domain.Avis;
import esprit.tn.skilloop.repository.AvisRepository;
import esprit.tn.skilloop.service.AvisService;
import esprit.tn.skilloop.service.ReputationService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AvisServiceImpl implements AvisService {

    private final AvisRepository avisRepository;
    private final ReputationService reputationService;

    public AvisServiceImpl(AvisRepository avisRepository, ReputationService reputationService) {
        this.avisRepository = avisRepository;
        this.reputationService = reputationService;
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
        avis.setSessionId(updatedAvis.getSessionId());
        avis.setAuthorId(updatedAvis.getAuthorId());
        avis.setTargetUserId(updatedAvis.getTargetUserId());
        avis.setRating(updatedAvis.getRating());
        avis.setComment(updatedAvis.getComment());
        return avisRepository.save(avis);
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
        avisRepository.delete(findById(id));
    }
}
