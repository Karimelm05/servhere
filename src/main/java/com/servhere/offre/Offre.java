package com.servhere.offre;

import com.servhere.categorie.Categorie;
import com.servhere.utilisateur.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Getter @Setter @NoArgsConstructor
public class Offre {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tarif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOffre statut = StatutOffre.ACTIVE;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Utilisateur prestataire;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Categorie categorie;
}
