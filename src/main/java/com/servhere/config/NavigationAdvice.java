package com.servhere.config;

import com.servhere.utilisateur.Utilisateur;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Ajoute à chaque page : connecte, nomUtilisateur, role (pour le menu). */
@ControllerAdvice
public class NavigationAdvice {

    private final UtilisateurRepository utilisateurs;

    public NavigationAdvice(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @ModelAttribute
    public void ajouterUtilisateur(Model model) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            model.addAttribute("connecte", false);
            return;
        }
        model.addAttribute("connecte", true);
        model.addAttribute("nomUtilisateur",
                utilisateurs.findByEmail(auth.getName()).map(Utilisateur::getNom).orElse(auth.getName()));
        model.addAttribute("role", auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst().orElse("").replace("ROLE_", ""));
    }
}
