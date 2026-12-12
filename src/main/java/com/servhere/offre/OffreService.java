package com.servhere.offre;

import com.servhere.categorie.Categorie;
import com.servhere.categorie.CategorieRepository;
import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
public class OffreService {

    private final OffreRepository offres;
    private final CategorieRepository categories;
    private final UtilisateurRepository utilisateurs;

    public OffreService(OffreRepository offres, CategorieRepository categories,
                        UtilisateurRepository utilisateurs) {
        this.offres = offres;
        this.categories = categories;
        this.utilisateurs = utilisateurs;
    }

    public List<Categorie> categories() {
        return categories.findAll(Sort.by("nom"));
    }

    /** Offres ACTIVES uniquement, filtrées par mot-clé (titre ou description) et/ou catégorie. */
    public List<Offre> rechercher(String motCle, Long categorieId) {
        String motif = "%" + (motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT)) + "%";
        return categorieId == null
                ? offres.rechercher(StatutOffre.ACTIVE, motif)
                : offres.rechercherParCategorie(StatutOffre.ACTIVE, categorieId, motif);
    }

    /** Fiche d'une offre : 404 si elle n'existe pas ou n'est pas active. */
    public Offre trouverActive(Long id) {
        var offre = offres.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));
        if (offre.getStatut() != StatutOffre.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable");
        }
        return offre;
    }

    @Transactional
    public Offre publier(OffreForm form, String emailPrestataire) {
        var prestataire = utilisateurs.findByEmail(emailPrestataire)
                .orElseThrow(() -> new AccessDeniedException("Compte introuvable"));
        if (prestataire.getRole() != Role.PRESTATAIRE) {
            throw new AccessDeniedException("Réservé aux prestataires");
        }
        var categorie = categories.findById(form.getCategorieId())
                .orElseThrow(() -> new IllegalArgumentException("Catégorie inconnue"));

        var offre = new Offre();
        offre.setTitre(form.getTitre().trim());
        offre.setDescription(form.getDescription().trim());
        offre.setTarif(form.getTarif());
        offre.setCategorie(categorie);
        offre.setPrestataire(prestataire);
        offre.setStatut(StatutOffre.ACTIVE); // visible dans le catalogue public
        return offres.save(offre);
    }
}
