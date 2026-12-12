package com.servhere;

import com.servhere.categorie.CategorieRepository;
import com.servhere.demande.Demande;
import com.servhere.demande.DemandeRepository;
import com.servhere.demande.StatutDemande;
import com.servhere.offre.Offre;
import com.servhere.offre.OffreRepository;
import com.servhere.offre.StatutOffre;
import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.Utilisateur;
import com.servhere.utilisateur.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/** Socle commun des tests Sprint 2 : MockMvc + Spring Security et fabriques de données. */
@SpringBootTest
@Transactional
abstract class WebTestBase {

    static final String CLIENT = "client@servhere.ma";
    static final String PRESTATAIRE = "prestataire@servhere.ma";
    private static final AtomicInteger SEQ = new AtomicInteger();

    @Autowired WebApplicationContext contexte;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired CategorieRepository categories;
    @Autowired OffreRepository offres;
    @Autowired DemandeRepository demandes;
    MockMvc mvc;

    @BeforeEach
    void initMvc() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
    }

    Utilisateur compte(String email) {
        return utilisateurs.findByEmail(email).orElseThrow();
    }

    /** Crée un compte supplémentaire (autre client / autre prestataire). */
    Utilisateur nouveauCompte(Role role) {
        var u = new Utilisateur();
        int n = SEQ.incrementAndGet();
        u.setNom("Autre " + role.name().toLowerCase() + " " + n);
        u.setEmail("autre" + n + "@servhere.ma");
        u.setMotDePasse("x");
        u.setRole(role);
        return utilisateurs.saveAndFlush(u);
    }

    Offre offre(Utilisateur prestataire, String titre, StatutOffre statut) {
        var o = new Offre();
        o.setTitre(titre);
        o.setDescription("Description de " + titre);
        o.setTarif(new BigDecimal("100.00"));
        o.setStatut(statut);
        o.setPrestataire(prestataire);
        o.setCategorie(categories.findAll().get(0));
        return offres.saveAndFlush(o);
    }

    Offre offreActive(String titre) {
        return offre(compte(PRESTATAIRE), titre, StatutOffre.ACTIVE);
    }

    Demande demande(Offre offre, Utilisateur client, StatutDemande statut) {
        var d = new Demande();
        d.setBesoin("J'ai besoin d'aide pour " + offre.getTitre());
        d.setClient(client);
        d.setOffre(offre);
        d.setStatut(statut);
        return demandes.saveAndFlush(d);
    }
}
