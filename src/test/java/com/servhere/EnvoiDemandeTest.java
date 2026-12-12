package com.servhere;

import com.servhere.demande.StatutDemande;
import com.servhere.offre.StatutOffre;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US12 : envoyer une demande de service. */
class EnvoiDemandeTest extends WebTestBase {

    @Test
    void ficheOffre_estPubliqueEtAfficheLeBoutonDemande() throws Exception {
        var o = offreActive("Réparation fuite");
        var html = mvc.perform(get("/offres/" + o.getId()))
                .andExpect(status().isOk())
                .andExpect(view().name("offres/detail"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(html).contains("Réparation fuite").contains("Envoyer une demande");
    }

    @Test
    void ficheOffreInactive_estIntrouvable() throws Exception {
        var o = offre(compte(PRESTATAIRE), "Offre masquée", StatutOffre.INACTIVE);
        mvc.perform(get("/offres/" + o.getId())).andExpect(status().isNotFound());
    }

    @Test
    void visiteur_estRedirigeVersLaConnexion() throws Exception {
        var o = offreActive("Montage");
        mvc.perform(get("/offres/" + o.getId() + "/demande"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void client_accedeAuFormulaire() throws Exception {
        var o = offreActive("Montage");
        mvc.perform(get("/offres/" + o.getId() + "/demande").with(user(CLIENT).roles("CLIENT")))
                .andExpect(status().isOk())
                .andExpect(view().name("demandes/nouvelle"));
    }

    @Test
    void prestataire_nePeutPasEnvoyerDeDemande() throws Exception {
        var o = offreActive("Montage");
        mvc.perform(get("/offres/" + o.getId() + "/demande").with(user(PRESTATAIRE).roles("PRESTATAIRE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void demandeValide_estCreeeEnAttenteEtVisibleDesDeuxCotes() throws Exception {
        var o = offreActive("Peinture salon");

        mvc.perform(post("/offres/" + o.getId() + "/demande").with(csrf())
                        .with(user(CLIENT).roles("CLIENT"))
                        .param("besoin", "Peindre un salon de 20 m²"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/demandes"));

        var d = demandes.findByClientIdOrderByIdDesc(compte(CLIENT).getId()).get(0);
        assertThat(d.getStatut()).isEqualTo(StatutDemande.EN_ATTENTE);
        assertThat(d.getOffre().getId()).isEqualTo(o.getId());

        var cote_client = mvc.perform(get("/demandes").with(user(CLIENT).roles("CLIENT")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(cote_client).contains("Peindre un salon de 20 m²").contains("En attente");

        var cote_prestataire = mvc.perform(get("/demandes").with(user(PRESTATAIRE).roles("PRESTATAIRE")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(cote_prestataire).contains("Peindre un salon de 20 m²").contains("Accepter").contains("Refuser");
    }

    @Test
    void besoinVide_afficheUneErreurEtNeCreeRien() throws Exception {
        var o = offreActive("Peinture salon");
        long avant = demandes.count();
        mvc.perform(post("/offres/" + o.getId() + "/demande").with(csrf())
                        .with(user(CLIENT).roles("CLIENT"))
                        .param("besoin", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("demandes/nouvelle"))
                .andExpect(model().attributeHasFieldErrors("form", "besoin"));
        assertThat(demandes.count()).isEqualTo(avant);
    }

    @Test
    void offreInactive_refuseLaDemande() throws Exception {
        var o = offre(compte(PRESTATAIRE), "Offre masquée", StatutOffre.INACTIVE);
        mvc.perform(post("/offres/" + o.getId() + "/demande").with(csrf())
                        .with(user(CLIENT).roles("CLIENT"))
                        .param("besoin", "Test"))
                .andExpect(status().isConflict());
    }
}
