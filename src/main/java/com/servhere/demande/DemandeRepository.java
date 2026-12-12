package com.servhere.demande;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DemandeRepository extends JpaRepository<Demande, Long> {

    @Override
    @EntityGraph(attributePaths = {"offre", "offre.prestataire", "client"})
    Optional<Demande> findById(Long id);

    @EntityGraph(attributePaths = {"offre", "offre.prestataire", "client"})
    List<Demande> findByClientIdOrderByIdDesc(Long clientId);

    @EntityGraph(attributePaths = {"offre", "offre.prestataire", "client"})
    List<Demande> findByOffrePrestataireIdOrderByIdDesc(Long prestataireId);
}
