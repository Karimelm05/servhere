package com.servhere;

import com.servhere.categorie.CategorieRepository;
import com.servhere.offre.OffreRepository;
import com.servhere.offre.StatutOffre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US05 : publication d'une offre par un prestataire. */
@SpringBootTest
@Transactional
class PublicationOffreTest {

    @Autowired WebApplicationContext contexte;
    @Autowired OffreRepository offres;
    @Autowired CategorieRepository categories;
    MockMvc mvc;
    Long categorieId;

    @BeforeEach
    void init() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
        categorieId = categories.findAll().get(0).getId();
    }

    private MockHttpServletRequestBuilder publication(String role, String titre, String description, String tarif) {
        return post("/offres/nouvelle").with(csrf())
                .with(user("prestataire@servhere.ma").roles(role))
                .param("titre", titre).param("description", description)
                .param("categorieId", String.valueOf(categorieId)).param("tarif", tarif);
    }

    @Test
    void visiteurNonConnecte_estRedirigeVersLaConnexion() throws Exception {
        mvc.perform(get("/offres/nouvelle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void client_nAPasAccesAuFormulaire() throws Exception {
        mvc.perform(get("/offres/nouvelle").with(user("client@servhere.ma").roles("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void prestataire_accedeAuFormulaire() throws Exception {
        mvc.perform(get("/offres/nouvelle").with(user("prestataire@servhere.ma").roles("PRESTATAIRE")))
                .andExpect(status().isOk())
                .andExpect(view().name("offres/nouvelle"));
    }

    @Test
    void offreValide_estActiveEtVisibleDansLeCatalogue() throws Exception {
        mvc.perform(publication("PRESTATAIRE", "Montage de meubles", "Montage rapide", "150.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/offres"));

        var offre = offres.findAll().stream()
                .filter(o -> o.getTitre().equals("Montage de meubles")).findFirst().orElseThrow();
        assertThat(offre.getStatut()).isEqualTo(StatutOffre.ACTIVE);
        assertThat(offre.getPrestataire().getEmail()).isEqualTo("prestataire@servhere.ma");

        // visible pour un visiteur anonyme
        var page = mvc.perform(get("/offres")).andExpect(status().isOk()).andReturn()
                .getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(page).contains("Montage de meubles");
    }

    @Test
    void tarifNulOuNegatif_estRefuse() throws Exception {
        long avant = offres.count();
        for (String tarif : new String[]{"0", "0.00", "-5"}) {
            mvc.perform(publication("PRESTATAIRE", "Titre", "Description", tarif))
                    .andExpect(status().isOk())
                    .andExpect(view().name("offres/nouvelle"))
                    .andExpect(model().attributeHasFieldErrors("form", "tarif"));
        }
        assertThat(offres.count()).isEqualTo(avant);
    }

    @Test
    void champsObligatoiresManquants_sontRefuses() throws Exception {
        long avant = offres.count();
        mvc.perform(post("/offres/nouvelle").with(csrf())
                        .with(user("prestataire@servhere.ma").roles("PRESTATAIRE")))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "titre", "description", "categorieId", "tarif"));
        assertThat(offres.count()).isEqualTo(avant);
    }

    @Test
    void client_nePeutPasPublier() throws Exception {
        long avant = offres.count();
        mvc.perform(publication("CLIENT", "Titre", "Description", "10"))
                .andExpect(status().isForbidden());
        assertThat(offres.count()).isEqualTo(avant);
    }
}
