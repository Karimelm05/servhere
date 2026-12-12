package com.servhere.offre;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface OffreRepository extends JpaRepository<Offre, Long> {

    @Override
    @EntityGraph(attributePaths = {"categorie", "prestataire"})
    Optional<Offre> findById(Long id);

    @EntityGraph(attributePaths = {"categorie", "prestataire"})
    List<Offre> findByPrestataireIdAndStatutOrderByIdDesc(Long prestataireId, StatutOffre statut);

    // motCle est déjà au format "%mot%" en minuscules ("%" seul = pas de filtre mot-clé)
    @EntityGraph(attributePaths = {"categorie", "prestataire"})
    @Query("""
            select o from Offre o
            where o.statut = :statut
              and (lower(o.titre) like :motCle or lower(o.description) like :motCle)
            order by o.id desc
            """)
    List<Offre> rechercher(@Param("statut") StatutOffre statut, @Param("motCle") String motCle);

    @EntityGraph(attributePaths = {"categorie", "prestataire"})
    @Query("""
            select o from Offre o
            where o.statut = :statut
              and o.categorie.id = :categorieId
              and (lower(o.titre) like :motCle or lower(o.description) like :motCle)
            order by o.id desc
            """)
    List<Offre> rechercherParCategorie(@Param("statut") StatutOffre statut,
                                       @Param("categorieId") Long categorieId,
                                       @Param("motCle") String motCle);
}
