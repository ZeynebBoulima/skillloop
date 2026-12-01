package esprit.tn.skilloop.service;

import esprit.tn.skilloop.domain.Avis;

import java.util.List;

public interface AvisService {

    Avis create(Avis avis);

    Avis update(String id, Avis avis);

    Avis findById(String id);

    List<Avis> findAll();

    void delete(String id);
}
