package com.servhere.auth;

import com.servhere.utilisateur.StatutCompte;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CompteUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurs;

    public CompteUserDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        var u = utilisateurs.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
        return User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())                        // ROLE_CLIENT, ROLE_PRESTATAIRE...
                .disabled(u.getStatut() == StatutCompte.SUSPENDU) // compte suspendu = connexion refusée
                .build();
    }
}
