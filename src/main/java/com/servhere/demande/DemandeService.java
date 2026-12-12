package com.servhere.demande;

import com.servhere.offre.OffreRepository;
import com.servhere.offre.StatutOffre;
import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.Utilisateur;
import com.servhere.utilisateur.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class DemandeService {

    private final DemandeRepository demandes;
    private final OffreRepository offres;
    private final UtilisateurRepository utilisateurs;

    public DemandeService(DemandeRepository demandes, OffreRepository offres,
                          UtilisateurRepository utilisateurs) {
        this.demandes = demandes;
        this.offres = offres;
        this.utilisateurs = utilisateurs;
    }

    /** US12 : le client envoie une demande sur une offre active ; statut initial « En attente ». */
    public Demande creer(Long offreId, DemandeForm form, String emailClient) {
        var client = utilisateur(emailClient);
        if (client.getRole() != Role.CLIENT) {
            throw new AccessDeniedException("Réservé aux clients");
        }
        var offre = offres.findById(offreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offre introuvable"));
        if (offre.getStatut() != StatutOffre.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette offre n'est plus active");
        }
        var demande = new Demande();
        demande.setBesoin(form.getBesoin().trim());
        demande.setClient(client);
        demande.setOffre(offre);
        demande.setStatut(StatutDemande.EN_ATTENTE);
        return demandes.save(demande);
    }

    /** Demandes envoyées (client) ou reçues (prestataire), les « En attente » d'abord. */
    @Transactional(readOnly = true)
    public List<Demande> demandesDe(String email) {
        var u = utilisateur(email);
        List<Demande> liste = switch (u.getRole()) {
            case CLIENT -> demandes.findByClientIdOrderByIdDesc(u.getId());
            case PRESTATAIRE -> demandes.findByOffrePrestataireIdOrderByIdDesc(u.getId());
            case ADMINISTRATEUR -> List.of();
        };
        var triee = new ArrayList<>(liste);
        triee.sort(Comparator.comparing(d -> d.getStatut() != StatutDemande.EN_ATTENTE));
        return triee;
    }

    /** US13 : accepter une demande en attente. */
    public Demande accepter(Long id, String emailPrestataire) {
        var d = pourPrestataire(id, emailPrestataire);
        exiger(d, StatutDemande.EN_ATTENTE);
        d.setStatut(StatutDemande.ACCEPTEE);
        return d;
    }

    /** US13 : refuser une demande en attente. */
    public Demande refuser(Long id, String emailPrestataire) {
        var d = pourPrestataire(id, emailPrestataire);
        exiger(d, StatutDemande.EN_ATTENTE);
        d.setStatut(StatutDemande.REFUSEE);
        return d;
    }

    /** Le prestataire clôture une demande acceptée (rend l'évaluation possible, US18). */
    public Demande terminer(Long id, String emailPrestataire) {
        var d = pourPrestataire(id, emailPrestataire);
        exiger(d, StatutDemande.ACCEPTEE);
        d.setStatut(StatutDemande.TERMINEE);
        return d;
    }

    private Demande pourPrestataire(Long id, String emailPrestataire) {
        var d = demandes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (!d.getOffre().getPrestataire().getEmail().equals(emailPrestataire)) {
            throw new AccessDeniedException("Cette demande ne concerne pas vos offres");
        }
        return d;
    }

    private void exiger(Demande d, StatutDemande attendu) {
        if (d.getStatut() != attendu) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Action impossible : la demande est « " + d.getStatut().getLibelle() + " »");
        }
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurs.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Compte introuvable"));
    }
}
