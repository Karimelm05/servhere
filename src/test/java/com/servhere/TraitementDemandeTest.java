package com.servhere;

import com.servhere.demande.StatutDemande;
import com.servhere.utilisateur.Role;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US13 : accepter ou refuser une demande (+ clôture « Terminée » par le prestataire). */
class TraitementDemandeTest extends WebTestBase {

    private com.servhere.demande.Demande demandeEnAttente() {
        return demande(offreActive("Dépannage"), compte(CLIENT), StatutDemande.EN_ATTENTE);
    }

    private org.springframework.test.web.servlet.ResultActions action(String action, Long id, String email, String role)
            throws Exception {
        return mvc.perform(post("/demandes/" + id + "/" + action).with(csrf()).with(user(email).roles(role)));
    }

    @Test
    void prestataire_accepteUneDemande_leClientLeVoit() throws Exception {
        var d = demandeEnAttente();

        action("accepter", d.getId(), PRESTATAIRE, "PRESTATAIRE")
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/demandes"));

        assertThat(demandes.findById(d.getId()).orElseThrow().getStatut()).isEqualTo(StatutDemande.ACCEPTEE);
        var html = mvc.perform(get("/demandes").with(user(CLIENT).roles("CLIENT")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(html).contains("Acceptée");
    }

    @Test
    void prestataire_refuseUneDemande_leClientLeVoit() throws Exception {
        var d = demandeEnAttente();

        action("refuser", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().is3xxRedirection());

        assertThat(demandes.findById(d.getId()).orElseThrow().getStatut()).isEqualTo(StatutDemande.REFUSEE);
        var html = mvc.perform(get("/demandes").with(user(CLIENT).roles("CLIENT")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(html).contains("Refusée");
    }

    @Test
    void client_nePeutPasAccepter() throws Exception {
        var d = demandeEnAttente();
        action("accepter", d.getId(), CLIENT, "CLIENT").andExpect(status().isForbidden());
        assertThat(demandes.findById(d.getId()).orElseThrow().getStatut()).isEqualTo(StatutDemande.EN_ATTENTE);
    }

    @Test
    void autrePrestataire_nePeutPasTraiterLaDemande() throws Exception {
        var d = demandeEnAttente();
        var autre = nouveauCompte(Role.PRESTATAIRE);
        action("accepter", d.getId(), autre.getEmail(), "PRESTATAIRE").andExpect(status().isForbidden());
        assertThat(demandes.findById(d.getId()).orElseThrow().getStatut()).isEqualTo(StatutDemande.EN_ATTENTE);
    }

    @Test
    void demandeDejaTraitee_nePeutPasEtreRetraitee() throws Exception {
        var d = demandeEnAttente();
        action("accepter", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().is3xxRedirection());
        action("refuser", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().isConflict());
        action("accepter", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().isConflict());
    }

    @Test
    void terminer_neFonctionneQueDepuisAcceptee() throws Exception {
        var d = demandeEnAttente();
        action("terminer", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().isConflict());

        action("accepter", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().is3xxRedirection());
        action("terminer", d.getId(), PRESTATAIRE, "PRESTATAIRE").andExpect(status().is3xxRedirection());

        assertThat(demandes.findById(d.getId()).orElseThrow().getStatut()).isEqualTo(StatutDemande.TERMINEE);
    }

    @Test
    void demandeInconnue_donne404() throws Exception {
        action("accepter", 999_999L, PRESTATAIRE, "PRESTATAIRE").andExpect(status().isNotFound());
    }

    @Test
    void visiteur_estRedirigeVersLaConnexion() throws Exception {
        var d = demandeEnAttente();
        mvc.perform(post("/demandes/" + d.getId() + "/accepter").with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }
}
