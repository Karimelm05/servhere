package com.servhere;

import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.StatutCompte;
import com.servhere.utilisateur.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** US01 : inscription d'un client ou d'un prestataire. */
@SpringBootTest
@Transactional
class InscriptionTest {

    @Autowired WebApplicationContext contexte;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired PasswordEncoder encoder;
    MockMvc mvc;

    @BeforeEach
    void init() {
        mvc = MockMvcBuilders.webAppContextSetup(contexte).apply(springSecurity()).build();
    }

    private MockHttpServletRequestBuilder inscription(String nom, String email, String mdp, String role) {
        return post("/inscription").with(csrf())
                .param("nom", nom).param("email", email)
                .param("motDePasse", mdp).param("role", role);
    }

    @Test
    void inscriptionValide_enregistreLeCompteAvecMotDePasseHacheEtRedirigeVersEspace() throws Exception {
        var resultat = mvc.perform(inscription("Sara", "sara@test.ma", "motdepasse1", "CLIENT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/espace"))
                .andReturn();

        var u = utilisateurs.findByEmail("sara@test.ma").orElseThrow();
        assertThat(u.getMotDePasse()).isNotEqualTo("motdepasse1");
        assertThat(encoder.matches("motdepasse1", u.getMotDePasse())).isTrue();
        assertThat(u.getRole()).isEqualTo(Role.CLIENT);
        assertThat(u.getStatut()).isEqualTo(StatutCompte.ACTIVE);
        // connexion automatique : la session contient le contexte de sécurité
        assertThat(resultat.getRequest().getSession()
                .getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY)).isNotNull();
    }

    @Test
    void inscriptionPrestataire_estAcceptee() throws Exception {
        mvc.perform(inscription("Omar", "omar@test.ma", "motdepasse1", "PRESTATAIRE"))
                .andExpect(redirectedUrl("/espace"));
        assertThat(utilisateurs.findByEmail("omar@test.ma").orElseThrow().getRole())
                .isEqualTo(Role.PRESTATAIRE);
    }

    @Test
    void emailDejaUtilise_afficheUneErreurEtNeCreeRien() throws Exception {
        long avant = utilisateurs.count();
        mvc.perform(inscription("Autre", "client@servhere.ma", "motdepasse1", "CLIENT"))
                .andExpect(status().isOk())
                .andExpect(view().name("inscription"))
                .andExpect(model().attributeHasFieldErrors("form", "email"));
        assertThat(utilisateurs.count()).isEqualTo(avant);
    }

    @Test
    void champsInvalides_afficheDesErreurs() throws Exception {
        long avant = utilisateurs.count();
        mvc.perform(inscription("", "pas-un-email", "123", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("inscription"))
                .andExpect(model().attributeHasFieldErrors("form", "nom", "email", "motDePasse", "role"));
        assertThat(utilisateurs.count()).isEqualTo(avant);
    }

    @Test
    void inscriptionAdministrateur_estRefusee() throws Exception {
        mvc.perform(inscription("Pirate", "pirate@test.ma", "motdepasse1", "ADMINISTRATEUR"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "role"));
        assertThat(utilisateurs.existsByEmail("pirate@test.ma")).isFalse();
    }
}
