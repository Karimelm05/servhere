package com.servhere;

import com.servhere.categorie.Categorie;
import com.servhere.categorie.CategorieRepository;
import com.servhere.offre.Offre;
import com.servhere.offre.OffreRepository;
import com.servhere.offre.StatutOffre;
import com.servhere.utilisateur.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** US09 : recherche par mot-clé et/ou catégorie (offres actives uniquement). */
@SpringBootTest
@Transactional
class RechercheOffreTest {

    @Autowired WebApplicationContext contexte;
    @Autowired OffreRepository offres;
    @Autowired CategorieRepository categories;
    @Autowired UtilisateurRepository utilisateurs;
    MockMvc mvc;
    Categorie plomberie, informatique, cours;

    @BeforeEach
    void init() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
        plomberie = categorie("Plomberie");
        informatique = categorie("Informatique");
        cours = categorie("Cours particuliers");

        creer("Reparation de fuite", "Intervention rapide a domicile", plomberie, StatutOffre.ACTIVE);
        creer("Cours de Java", "Initiation a la programmation", cours, StatutOffre.ACTIVE);
        creer("Depannage PC", "Installation de logiciels Java et antivirus", informatique, StatutOffre.ACTIVE);
        creer("Offre masquee", "fuite fuite fuite", plomberie, StatutOffre.INACTIVE);
    }

    private Categorie categorie(String nom) {
        return categories.findAll().stream().filter(c -> c.getNom().equals(nom)).findFirst().orElseThrow();
    }

    private void creer(String titre, String description, Categorie categorie, StatutOffre statut) {
        var o = new Offre();
        o.setTitre(titre);
        o.setDescription(description);
        o.setTarif(new BigDecimal("100.00"));
        o.setCategorie(categorie);
        o.setPrestataire(utilisateurs.findByEmail("prestataire@servhere.ma").orElseThrow());
        o.setStatut(statut);
        offres.save(o);
    }

    private String page(String q, Long categorieId) throws Exception {
        var requete = get("/offres");
        if (q != null) requete.param("q", q);
        if (categorieId != null) requete.param("categorie", String.valueOf(categorieId));
        return mvc.perform(requete).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void sansFiltre_afficheToutesLesOffresActivesSeulement() throws Exception {
        var html = page(null, null);
        assertThat(html).contains("Reparation de fuite", "Cours de Java", "Depannage PC")
                .doesNotContain("Offre masquee");
    }

    @Test
    void motCle_chercheDansLeTitreEtLaDescription_sansTenirCompteDeLaCasse() throws Exception {
        var html = page("JAVA", null);
        assertThat(html).contains("Cours de Java")      // titre
                .contains("Depannage PC")               // description
                .doesNotContain("Reparation de fuite");
    }

    @Test
    void offreNonActive_neSortJamais() throws Exception {
        var html = page("fuite", null);
        assertThat(html).contains("Reparation de fuite").doesNotContain("Offre masquee");
    }

    @Test
    void categorie_filtreLesResultats() throws Exception {
        var html = page(null, plomberie.getId());
        assertThat(html).contains("Reparation de fuite")
                .doesNotContain("Cours de Java", "Depannage PC");
    }

    @Test
    void motCleEtCategorie_sontCombinables() throws Exception {
        var html = page("java", informatique.getId());
        assertThat(html).contains("Depannage PC")
                .doesNotContain("Cours de Java", "Reparation de fuite");
    }

    @Test
    void aucunResultat_afficheLeMessage() throws Exception {
        assertThat(page("zzzzzz", null)).contains("Aucun résultat trouvé");
    }
}
