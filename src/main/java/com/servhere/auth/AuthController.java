package com.servhere.auth;

import com.servhere.utilisateur.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.List;

@Controller
public class AuthController {

    private static final List<Role> ROLES_INSCRIPTION = List.of(Role.CLIENT, Role.PRESTATAIRE);

    private final InscriptionService inscriptionService;
    private final CompteUserDetailsService userDetailsService;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(InscriptionService inscriptionService,
                          CompteUserDetailsService userDetailsService,
                          SecurityContextRepository securityContextRepository) {
        this.inscriptionService = inscriptionService;
        this.userDetailsService = userDetailsService;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/")
    public String accueil() { return "accueil"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/espace")
    public String espace() { return "espace"; }

    @GetMapping("/inscription")
    public String formulaire(Model model) {
        model.addAttribute("form", new InscriptionForm());
        model.addAttribute("roles", ROLES_INSCRIPTION);
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("form") InscriptionForm form,
                           BindingResult resultat, Model model,
                           HttpServletRequest request, HttpServletResponse response) {
        if (form.getRole() == Role.ADMINISTRATEUR) {
            resultat.rejectValue("role", "role.interdit", "Rôle non autorisé");
        }
        if (!resultat.hasFieldErrors("email") && inscriptionService.emailUtilise(form.getEmail())) {
            resultat.rejectValue("email", "email.utilise", "Cette adresse e-mail est déjà utilisée");
        }
        if (resultat.hasErrors()) {
            model.addAttribute("roles", ROLES_INSCRIPTION);
            return "inscription";
        }
        inscriptionService.inscrire(form);
        connecter(form.getEmail().trim(), request, response);
        return "redirect:/espace";
    }

    /** Connexion automatique après inscription. */
    private void connecter(String email, HttpServletRequest request, HttpServletResponse response) {
        var details = userDetailsService.loadUserByUsername(email);
        var authentification = UsernamePasswordAuthenticationToken.authenticated(
                details, null, details.getAuthorities());
        var contexte = SecurityContextHolder.createEmptyContext();
        contexte.setAuthentication(authentification);
        SecurityContextHolder.setContext(contexte);
        securityContextRepository.saveContext(contexte, request, response);
    }
}
