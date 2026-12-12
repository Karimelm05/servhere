package com.servhere.offre;

import com.servhere.avis.AvisService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/offres")
public class OffreController {

    private final OffreService offreService;
    private final AvisService avisService;

    public OffreController(OffreService offreService, AvisService avisService) {
        this.offreService = offreService;
        this.avisService = avisService;
    }

    @GetMapping
    public String catalogue(@RequestParam(required = false) String q,
                            @RequestParam(name = "categorie", required = false) Long categorieId,
                            Model model) {
        var resultats = offreService.rechercher(q, categorieId);
        model.addAttribute("offres", resultats);
        model.addAttribute("notes", avisService.notes(resultats.stream()
                .map(o -> o.getPrestataire().getId()).collect(Collectors.toSet())));
        model.addAttribute("categories", offreService.categories());
        model.addAttribute("q", q);
        model.addAttribute("categorieId", categorieId);
        model.addAttribute("rechercheActive", (q != null && !q.isBlank()) || categorieId != null);
        return "offres/catalogue";
    }

    /** Fiche détaillée d'une offre active. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var offre = offreService.trouverActive(id);
        model.addAttribute("offre", offre);
        model.addAttribute("note", avisService.note(offre.getPrestataire().getId()));
        return "offres/detail";
    }

    @GetMapping("/nouvelle")
    public String formulaire(Model model) {
        model.addAttribute("form", new OffreForm());
        model.addAttribute("categories", offreService.categories());
        return "offres/nouvelle";
    }

    @PostMapping("/nouvelle")
    public String publier(@Valid @ModelAttribute("form") OffreForm form, BindingResult resultat,
                          Authentication authentification, Model model, RedirectAttributes flash) {
        if (resultat.hasErrors()) {
            model.addAttribute("categories", offreService.categories());
            return "offres/nouvelle";
        }
        offreService.publier(form, authentification.getName());
        flash.addFlashAttribute("succes", "Votre offre a été publiée et est visible dans le catalogue.");
        return "redirect:/offres";
    }
}
