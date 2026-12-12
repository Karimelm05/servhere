package com.servhere.demande;

import com.servhere.offre.Offre;
import com.servhere.utilisateur.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Entité « DemandeService » du diagramme de classes. */
@Entity
@Table(name = "demande_service")
@Getter @Setter @NoArgsConstructor
public class Demande {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2000)
    private String besoin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Utilisateur client;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Offre offre;
}
