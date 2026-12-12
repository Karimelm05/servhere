# ServHere

Plateforme de mise en relation clients / prestataires de services (projet GP&GL, Sprint 1 et 2).
Stack : Spring Boot 4 · Thymeleaf · Spring Security · JPA · PostgreSQL (tests : H2) · Java 21.

## Lancer

```bash
# PostgreSQL : base, utilisateur et mot de passe « servhere » (voir application.properties)
./mvnw spring-boot:run      # http://localhost:8080
./mvnw test                 # 46 tests, base H2 en mémoire
```

Comptes de démonstration (mot de passe `Test1234!`) :
`client@servhere.ma`, `prestataire@servhere.ma`, `admin@servhere.ma`.

## User stories livrées

| US | Sprint | Fonction | Où | Tests |
|----|--------|----------|----|-------|
| US01 | 1 | Inscription (client / prestataire) + connexion auto | `/inscription` | `InscriptionTest` |
| US05 | 1 | Publier une offre (prestataire) | `/offres/nouvelle` | `PublicationOffreTest` |
| US09 | 1 | Rechercher dans le catalogue (mot-clé, catégorie) | `/offres` | `RechercheOffreTest` |
| US12 | 2 | Envoyer une demande (client) | `/offres/{id}/demande` | `EnvoiDemandeTest` |
| US13 | 2 | Accepter / refuser une demande (prestataire) | `/demandes` | `TraitementDemandeTest` |
| US18 | 2 | Noter et commenter après service « Terminée » | `/demandes/{id}/evaluation` | `EvaluationTest` |
| US19 | 2 | Note moyenne visible | catalogue, fiche offre, `/prestataires/{id}` | `EvaluationTest` |

## Choix de conception

- Un seul `Utilisateur` avec un `Role` (CLIENT, PRESTATAIRE, ADMINISTRATEUR) au lieu de sous-classes UML.
- Statuts en `enum` : `StatutOffre`, `StatutDemande` (En attente → Acceptée / Refusée → Terminée), `StatutCompte`.
- C'est le prestataire qui marque la demande « Terminée » ; le client peut alors l'évaluer (une évaluation par demande).
- Hors périmètre : notifications (US17, priorité Could), dates, messagerie, modération.
