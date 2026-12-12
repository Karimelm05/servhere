package com.servhere.demande;

import com.servhere.avis.AvisService;
import com.servhere.offre.OffreService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
public class DemandeController {

    private final DemandeService demandeService;
    private final OffreService offreService;
    private final AvisService avisService;

    public DemandeController(DemandeService demandeService, OffreService offreService,
                             AvisService avisService) {
        this.demandeService = demandeService;
        this.offreService = offreService;
        this.avisService = avisService;
    }

    // ----- US12 : envoyer une demande -----

    @GetMapping("/offres/{offreId}/demande")
    public String formulaire(@PathVariable Long offreId, Model model) {
        model.addAttribute("offre", offreService.trouverActive(offreId));
        model.addAttribute("form", new DemandeForm());
        return "demandes/nouvelle";
    }

    @PostMapping("/offres/{offreId}/demande")
    public String envoyer(@PathVariable Long offreId,
                          @Valid @ModelAttribute("form") DemandeForm form, BindingResult resultat,
                          Authentication authentification, Model model, RedirectAttributes flash) {
        if (resultat.hasErrors()) {
            model.addAttribute("offre", offreService.trouverActive(offreId));
            return "demandes/nouvelle";
        }
        demandeService.creer(offreId, form, authentification.getName());
        flash.addFlashAttribute("succes",
                "Votre demande a été envoyée. Elle est en attente de réponse du prestataire.");
        return "redirect:/demandes";
    }

    // ----- espace client / prestataire -----

    @GetMapping("/demandes")
    public String liste(Authentication authentification, Model model) {
        var demandes = demandeService.demandesDe(authentification.getName());
        model.addAttribute("demandes", demandes);
        model.addAttribute("evaluees", avisService.demandesEvaluees(
                demandes.stream().map(Demande::getId).collect(Collectors.toSet())));
        return "demandes/liste";
    }

    // ----- US13 : accepter / refuser ; puis terminer -----

    @PostMapping("/demandes/{id}/accepter")
    public String accepter(@PathVariable Long id, Authentication authentification, RedirectAttributes flash) {
        demandeService.accepter(id, authentification.getName());
        flash.addFlashAttribute("succes", "Demande acceptée.");
        return "redirect:/demandes";
    }

    @PostMapping("/demandes/{id}/refuser")
    public String refuser(@PathVariable Long id, Authentication authentification, RedirectAttributes flash) {
        demandeService.refuser(id, authentification.getName());
        flash.addFlashAttribute("succes", "Demande refusée.");
        return "redirect:/demandes";
    }

    @PostMapping("/demandes/{id}/terminer")
    public String terminer(@PathVariable Long id, Authentication authentification, RedirectAttributes flash) {
        demandeService.terminer(id, authentification.getName());
        flash.addFlashAttribute("succes", "Demande marquée comme terminée : le client peut maintenant l'évaluer.");
        return "redirect:/demandes";
    }
}
