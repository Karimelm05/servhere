package com.servhere.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    /** Sert à ouvrir la session juste après l'inscription (connexion automatique). */
    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                // pages publiques
                .requestMatchers("/", "/offres", "/offres/{id:\\d+}", "/prestataires/{id:\\d+}",
                        "/inscription", "/login", "/error", "/css/**", "/fonts/**", "/img/**").permitAll()
                // publication d'offre : prestataires seulement (US05)
                .requestMatchers("/offres/nouvelle").hasRole("PRESTATAIRE")
                // envoi d'une demande : clients seulement ; un visiteur est redirigé vers /login (US12)
                .requestMatchers("/offres/*/demande").hasRole("CLIENT")
                // traitement des demandes : prestataires seulement (US13)
                .requestMatchers("/demandes/*/accepter", "/demandes/*/refuser", "/demandes/*/terminer")
                    .hasRole("PRESTATAIRE")
                // évaluation : clients seulement (US18)
                .requestMatchers("/demandes/*/evaluation").hasRole("CLIENT")
                .anyRequest().authenticated())
            .formLogin(f -> f
                .loginPage("/login")
                // revient à la page demandée avant la connexion, sinon /espace
                .defaultSuccessUrl("/espace")
                .permitAll())
            .logout(l -> l.logoutSuccessUrl("/"));
        return http.build();
    }
}
