package com.skillloop.session_service.repository;

import com.skillloop.session_service.entity.EtatSeance;
import com.skillloop.session_service.entity.SessionEchange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SessionEchangeRepository extends JpaRepository<SessionEchange, Long> {

    List<SessionEchange> findByDemandeurIdOrMentorId(String demandeurId, String mentorId);

    List<SessionEchange> findByEtat(EtatSeance etat);

    // Le mentor a-t-il déjà une séance qui chevauche ce créneau ?
    @Query("""
        select case when count(s) > 0 then true else false end
        from SessionEchange s
        where s.mentorId = :mentorId
          and s.etat in :etats
          and s.creneau.debut < :fin
          and s.creneau.fin > :debut
        """)
    boolean existeConflitPourMentor(@Param("mentorId") String mentorId,
                                    @Param("debut") LocalDateTime debut,
                                    @Param("fin") LocalDateTime fin,
                                    @Param("etats") Collection<EtatSeance> etats);
    boolean existsByPropositionMatchingIdAndEtatNot(String propositionMatchingId, EtatSeance etat);
    @Query("""
    select s from SessionEchange s
    where (s.demandeurId = :id or s.mentorId = :id)
      and s.etat in :etats
      and s.creneau.debut > :maintenant
    """)
    List<SessionEchange> trouverAVenirDe(@Param("id") String utilisateurId,
                                         @Param("etats") Collection<EtatSeance> etats,
                                         @Param("maintenant") LocalDateTime maintenant);
}