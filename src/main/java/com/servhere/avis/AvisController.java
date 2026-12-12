package com.servhere.avis;

import com.servhere.offre.OffreRepository;
import com.servhere.offre.StatutOffre;
import com.servhere.utilisateur.Role;
import com.servhere.utilisateur.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AvisController {

    private final AvisService avisService;
    private final UtilisateurRepository utilisateurs;
    private final OffreRepository offres;

    public AvisController(AvisService avisService, UtilisateurRepository utilisateurs,
                          OffreRepository offres) {
        this.avisService = avisService;
        this.utilisateurs = utilisateurs;
        this.offres = offres;
    }

    // ----- US18 : noter et commenter après un service terminé -----

    @GetMapping("/demandes/{id}/evaluation")
    public String formulaire(@PathVariable Long id, Authentication authentification, Model model) {
        model.addAttribute("demande", avisService.demandeEvaluable(id, authentification.getName()));
        model.addAttribute("form", new EvaluationForm());
        return "avis/nouvelle";
    }

    @PostMapping("/demandes/{id}/evaluation")
    public String envoyer(@PathVariable Long id,
                          @Valid @ModelAttribute("form") EvaluationForm form, BindingResult resultat,
                          Authentication authentification, Model model, RedirectAttributes flash) {
        var demande = avisService.demandeEvaluable(id, authentification.getName());
        if (resultat.hasErrors()) {
            model.addAttribute("demande", demande);
            return "avis/nouvelle";
        }
        avisService.evaluer(id, form, authentification.getName());
        flash.addFlashAttribute("succes", "Merci, votre avis a été publié sur le profil du prestataire.");
        return "redirect:/demandes";
    }

    // ----- US19 : profil public avec note moyenne et avis -----

    @GetMapping("/prestataires/{id}")
    public String profil(@PathVariable Long id, Model model) {
        var prestataire = utilisateurs.findById(id)
                .filter(u -> u.getRole() == Role.PRESTATAIRE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestataire introuvable"));
        model.addAttribute("prestataire", prestataire);
        model.addAttribute("note", avisService.note(id));
        model.addAttribute("avis", avisService.avis(id));
        model.addAttribute("offres", offres.findByPrestataireIdAndStatutOrderByIdDesc(id, StatutOffre.ACTIVE));
        return "avis/prestataire";
    }
}
