package com.servhere.avis;

import com.servhere.demande.Demande;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter @NoArgsConstructor
public class Evaluation {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int note; // 1 à 5

    @Column(nullable = false, length = 1000)
    private String commentaire;

    // unique : une seule évaluation par demande
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_id", nullable = false, unique = true)
    private Demande demande;
}
