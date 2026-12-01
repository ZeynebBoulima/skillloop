package esprit.tn.skilloop.service;

import esprit.tn.skilloop.domain.Reputation;

import java.util.List;

public interface ReputationService {

    Reputation create(Reputation reputation);

    Reputation update(String id, Reputation reputation);

    Reputation findById(String id);

    List<Reputation> findAll();

    void delete(String id);
}
