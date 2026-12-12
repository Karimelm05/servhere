package com.servhere.avis;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    boolean existsByDemandeId(Long demandeId);

    @Query("""
            select new com.servhere.avis.NoteMoyenne(
                e.demande.offre.prestataire.id, avg(e.note), count(e))
            from Evaluation e
            where e.demande.offre.prestataire.id in :ids
            group by e.demande.offre.prestataire.id
            """)
    List<NoteMoyenne> notesPour(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = {"demande", "demande.client"})
    @Query("""
            select e from Evaluation e
            where e.demande.offre.prestataire.id = :prestataireId
            order by e.id desc
            """)
    List<Evaluation> avisDuPrestataire(@Param("prestataireId") Long prestataireId);

    @Query("select e.demande.id from Evaluation e where e.demande.id in :ids")
    List<Long> demandesEvaluees(@Param("ids") Collection<Long> ids);
}
