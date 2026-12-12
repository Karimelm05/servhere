package com.servhere;

import com.servhere.avis.AvisService;
import com.servhere.avis.EvaluationRepository;
import com.servhere.demande.Demande;
import com.servhere.demande.StatutDemande;
import com.servhere.utilisateur.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US18 : noter / commenter après un service terminé ; US19 : note moyenne visible. */
class EvaluationTest extends WebTestBase {

    @Autowired AvisService avisService;
    @Autowired EvaluationRepository evaluations;

    private Demande terminee(String titre) {
        return demande(offreActive(titre), compte(CLIENT), StatutDemande.TERMINEE);
    }

    private ResultActions evaluer(Long demandeId, String email, String note, String commentaire) throws Exception {
        return mvc.perform(post("/demandes/" + demandeId + "/evaluation").with(csrf())
                .with(user(email).roles("CLIENT"))
                .param("note", note).param("commentaire", commentaire));
    }

    private String page(String url) throws Exception {
        return mvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    // ---------- US18 ----------

    @Test
    void formulaire_disponiblePourUneDemandeTerminee() throws Exception {
        var d = terminee("Plomberie A");
        mvc.perform(get("/demandes/" + d.getId() + "/evaluation").with(user(CLIENT).roles("CLIENT")))
                .andExpect(status().isOk()).andExpect(view().name("avis/nouvelle"));
    }

    @Test
    void formulaire_refuseSiLaDemandeNEstPasTerminee() throws Exception {
        for (var statut : new StatutDemande[]{StatutDemande.EN_ATTENTE, StatutDemande.ACCEPTEE, StatutDemande.REFUSEE}) {
            var d = demande(offreActive("Offre " + statut), compte(CLIENT), statut);
            mvc.perform(get("/demandes/" + d.getId() + "/evaluation").with(user(CLIENT).roles("CLIENT")))
                    .andExpect(status().isConflict());
        }
    }

    @Test
    void evaluationValide_estEnregistreeEtLeBoutonDisparait() throws Exception {
        var d = terminee("Plomberie A");

        evaluer(d.getId(), CLIENT, "4", "Très bon travail")
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/demandes"));

        assertThat(evaluations.existsByDemandeId(d.getId())).isTrue();
        var html = mvc.perform(get("/demandes").with(user(CLIENT).roles("CLIENT")))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(html).contains("Avis envoyé").doesNotContain("Évaluer ce prestataire");
    }

    @Test
    void noteHorsBornes_ouCommentaireVide_sontRefuses() throws Exception {
        var d = terminee("Plomberie A");
        evaluer(d.getId(), CLIENT, "0", "ok").andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "note"));
        evaluer(d.getId(), CLIENT, "6", "ok").andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "note"));
        evaluer(d.getId(), CLIENT, "3", "  ").andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "commentaire"));
        mvc.perform(post("/demandes/" + d.getId() + "/evaluation").with(csrf())
                        .with(user(CLIENT).roles("CLIENT")).param("commentaire", "Sans note"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "note"));
        assertThat(evaluations.existsByDemandeId(d.getId())).isFalse();
    }

    @Test
    void uneSeuleEvaluationParDemande() throws Exception {
        var d = terminee("Plomberie A");
        evaluer(d.getId(), CLIENT, "5", "Parfait").andExpect(status().is3xxRedirection());
        evaluer(d.getId(), CLIENT, "1", "Finalement non").andExpect(status().isConflict());
        assertThat(evaluations.count()).isEqualTo(1);
    }

    @Test
    void unAutreClient_nePeutPasEvaluer() throws Exception {
        var d = terminee("Plomberie A");
        var autre = nouveauCompte(Role.CLIENT);
        evaluer(d.getId(), autre.getEmail(), "5", "Intrus").andExpect(status().isForbidden());
    }

    @Test
    void prestataire_nePeutPasEvaluer() throws Exception {
        var d = terminee("Plomberie A");
        mvc.perform(post("/demandes/" + d.getId() + "/evaluation").with(csrf())
                        .with(user(PRESTATAIRE).roles("PRESTATAIRE"))
                        .param("note", "5").param("commentaire", "Moi-même"))
                .andExpect(status().isForbidden());
    }

    // ---------- US19 ----------

    @Test
    void sansAvis_leProfilEtLeCatalogueAfficheAucunAvis() throws Exception {
        offreActive("Sans avis");
        var presta = compte(PRESTATAIRE);
        assertThat(avisService.note(presta.getId())).isNull();
        assertThat(page("/prestataires/" + presta.getId())).contains("Aucun avis");
        assertThat(page("/offres")).contains("Aucun avis");
    }

    @Test
    void noteMoyenne_estRecalculeeApresChaqueAvis() throws Exception {
        var presta = compte(PRESTATAIRE);
        var d1 = terminee("Service 1");
        var d2 = terminee("Service 2");

        evaluer(d1.getId(), CLIENT, "5", "Excellent").andExpect(status().is3xxRedirection());
        var n1 = avisService.note(presta.getId());
        assertThat(n1.getNombre()).isEqualTo(1);
        assertThat(n1.getMoyenne()).isCloseTo(5.0, within(0.001));

        evaluer(d2.getId(), CLIENT, "2", "Moyen").andExpect(status().is3xxRedirection());
        var n2 = avisService.note(presta.getId());
        assertThat(n2.getNombre()).isEqualTo(2);
        assertThat(n2.getMoyenne()).isCloseTo(3.5, within(0.001));
    }

    @Test
    void profilPublic_afficheLesAvisEtLaNote() throws Exception {
        var presta = compte(PRESTATAIRE);
        var d = terminee("Service 1");
        evaluer(d.getId(), CLIENT, "4", "Ponctuel et propre").andExpect(status().is3xxRedirection());

        var profil = page("/prestataires/" + presta.getId());
        assertThat(profil).contains("Ponctuel et propre").contains("★").contains("1 avis");
        assertThat(profil).doesNotContain("Aucun avis pour le moment");
        assertThat(page("/offres")).contains("1 avis");
    }

    @Test
    void profilInconnuOuNonPrestataire_donne404() throws Exception {
        mvc.perform(get("/prestataires/999999")).andExpect(status().isNotFound());
        mvc.perform(get("/prestataires/" + compte(CLIENT).getId())).andExpect(status().isNotFound());
    }
}
