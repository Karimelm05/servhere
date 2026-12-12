package com.servhere.config;

import com.servhere.categorie.Categorie;
import com.servhere.categorie.CategorieRepository;
import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.Utilisateur;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategorieRepository categories;
    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encoder;

    public DataInitializer(CategorieRepository categories, UtilisateurRepository utilisateurs,
                           PasswordEncoder encoder) {
        this.categories = categories;
        this.utilisateurs = utilisateurs;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (categories.count() == 0) {
            categories.saveAll(List.of(
                new Categorie("Plomberie"), new Categorie("Électricité"), new Categorie("Ménage"),
                new Categorie("Informatique"), new Categorie("Cours particuliers")));
        }
        creerSiAbsent("Client Test", "client@servhere.ma", Role.CLIENT);
        creerSiAbsent("Prestataire Test", "prestataire@servhere.ma", Role.PRESTATAIRE);
        creerSiAbsent("Admin Test", "admin@servhere.ma", Role.ADMINISTRATEUR);
    }

    private void creerSiAbsent(String nom, String email, Role role) {
        if (utilisateurs.existsByEmail(email)) return;
        var u = new Utilisateur();
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(encoder.encode("Test1234!"));
        u.setRole(role);
        utilisateurs.save(u);
    }
}
