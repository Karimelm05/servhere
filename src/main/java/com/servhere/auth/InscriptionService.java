package com.servhere.auth;

import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.StatutCompte;
import com.servhere.utilisateur.Utilisateur;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class InscriptionService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encoder;

    public InscriptionService(UtilisateurRepository utilisateurs, PasswordEncoder encoder) {
        this.utilisateurs = utilisateurs;
        this.encoder = encoder;
    }

    public boolean emailUtilise(String email) {
        return utilisateurs.existsByEmail(email.trim());
    }

    public Utilisateur inscrire(InscriptionForm form) {
        if (form.getRole() == Role.ADMINISTRATEUR) {
            throw new IllegalArgumentException("Inscription administrateur interdite");
        }
        var u = new Utilisateur();
        u.setNom(form.getNom().trim());
        u.setEmail(form.getEmail().trim());
        u.setMotDePasse(encoder.encode(form.getMotDePasse())); // jamais en clair
        u.setRole(form.getRole());
        u.setStatut(StatutCompte.ACTIVE);
        return utilisateurs.save(u);
    }
}
