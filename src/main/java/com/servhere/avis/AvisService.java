package com.servhere.avis;

import com.servhere.demande.Demande;
import com.servhere.demande.DemandeRepository;
import com.servhere.demande.StatutDemande;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AvisService {

    private final EvaluationRepository evaluations;
    private final DemandeRepository demandes;

    public AvisService(EvaluationRepository evaluations, DemandeRepository demandes) {
        this.evaluations = evaluations;
        this.demandes = demandes;
    }

    /** US19 : note moyenne et nombre d'avis par prestataire (absent de la map = « Aucun avis »). */
    public Map<Long, NoteMoyenne> notes(Collection<Long> prestataireIds) {
        if (prestataireIds.isEmpty()) return Map.of();
        return evaluations.notesPour(prestataireIds).stream()
                .collect(Collectors.toMap(NoteMoyenne::getPrestataireId, Function.identity()));
    }

    /** @return la note du prestataire, ou null s'il n'a aucun avis */
    public NoteMoyenne note(Long prestataireId) {
        return notes(List.of(prestataireId)).get(prestataireId);
    }

    public List<Evaluation> avis(Long prestataireId) {
        return evaluations.avisDuPrestataire(prestataireId);
    }

    public Set<Long> demandesEvaluees(Collection<Long> demandeIds) {
        if (demandeIds.isEmpty()) return Set.of();
        return new HashSet<>(evaluations.demandesEvaluees(demandeIds));
    }

    /** US18 : la demande doit être celle du client, « Terminée » et pas encore évaluée. */
    public Demande demandeEvaluable(Long demandeId, String emailClient) {
        var d = demandes.findById(demandeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (!d.getClient().getEmail().equals(emailClient)) {
            throw new AccessDeniedException("Cette demande n'est pas la vôtre");
        }
        if (d.getStatut() != StatutDemande.TERMINEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "L'évaluation n'est possible que pour une demande terminée");
        }
        if (evaluations.existsByDemandeId(demandeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà été évaluée");
        }
        return d;
    }

    @Transactional
    public Evaluation evaluer(Long demandeId, EvaluationForm form, String emailClient) {
        var demande = demandeEvaluable(demandeId, emailClient);
        var e = new Evaluation();
        e.setNote(form.getNote());
        e.setCommentaire(form.getCommentaire().trim());
        e.setDemande(demande);
        return evaluations.save(e);
    }
}
