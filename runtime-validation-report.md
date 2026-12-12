# Runtime Validation Report

**Generated**: 2026-12-12T19:17:36Z
**Target**: `/home/rachid/Desktop/servhere`

## Scope

This report covers startup verification, the canonical Maven test suite, Playwright Chromium flows, and manual integrated-browser validation of ServHere.

The application was run with an H2 in-memory test database because Docker was unavailable. Product code was not modified for validation.

## Summary

| Step | Status | Exit Code | Details |
|------|--------|-----------|---------|
| Canonical Maven tests | PASS | 0 | 46 tests, 0 failures, 0 errors, 0 skipped |
| Startup | PASS | 0 | H2 test-runtime startup; Tomcat started on port 8080 in 10.695s; `/` returned HTTP 200 |
| Integration tests | PASS | 0 | Existing Spring Boot MockMvc suite; 46 tests across 7 test classes |
| E2E tests | PASS | 0 | 6 Playwright flows passed in Chromium |
| Integrated browser checks | PASS | 0 | 13 verified user-interface and role flows passed |

**Overall**: PASS

## Environment

- Docker: UNAVAILABLE — `docker info` failed/daemon unavailable.
- Node.js: AVAILABLE — `v26.14.0`.
- Playwright: AVAILABLE — Chromium and headless shell downloaded successfully; Playwright 6-flow suite passed.
- Infra tier: FALLBACK(H2 in-memory) — Docker is unavailable.
- Browser tier: PRIMARY(Playwright) — Node.js and Chromium are available.

### Environment Evidence

- Java: OpenJDK 21.0.13.1
- Maven: 3.10.3
- Node.js: v26.14.0
- Spring Boot: 4.2.0
- Database: H2 2.5.252 in memory
- Browser: Playwright Chromium headless
- Runtime URL: `http://localhost:8080`

## Legacy Test Assets

| Decision | Source | Details |
|---|---|---|
| reuse-with-edits | discovered | Existing MockMvc/Spring Security suites in `src/test/java/com/servhere/` cover the application flows and were run unchanged |

No existing Playwright or Cypress suite was discovered, so no browser legacy mapping or change log applies.

## Journey Coverage

| User journey | Automated Maven | Playwright | Integrated browser | Status |
|--------------|-----------------|------------|--------------------|--------|
| Application startup | - | - | Homepage and `/` HTTP 200 | PASS |
| Invalid login | - | Login flow | Invalid credentials error | PASS |
| Client and provider login | Existing security tests | Login flow | Client and provider sessions | PASS |
| User registration | InscriptionTest | Registration flow | Browser registration | PASS |
| Offer publication | PublicationOffreTest | Publish-offer flow | Provider publication | PASS |
| Catalogue search | RechercheOffreTest | Search flow | Keyword and empty-result checks | PASS |
| Role authorization | Security-related integration tests | Protected-route flow | Client 403 on provider route | PASS |
| Send request | EnvoiDemandeTest | Demand lifecycle | Client request submission | PASS |
| Accept request | TraitementDemandeTest | Demand lifecycle | Provider acceptance | PASS |
| Complete request | TraitementDemandeTest | Demand lifecycle | Provider completion | PASS |
| Evaluate provider | EvaluationTest | Demand lifecycle | 5-star review submission | PASS |
| Public rating | EvaluationTest | Demand lifecycle | 5.0 profile rating | PASS |
| Session persistence | Existing security tests | Registration/login flows | Reload and relogin checks | PASS |

## Browser Test Evidence

The integrated browser was used against the live server at `http://localhost:8080`.

- Homepage loaded successfully.
- Client login succeeded and the `/espace` role view showed `CLIENT`.
- Catalogue search returned the expected `Aucun résultat trouvé` state.
- Provider login succeeded and the `/espace` role view showed `PRESTATAIRE`.
- Provider offer publication succeeded and the catalogue displayed the new `Support intégré 2026` offer at `175.00 MAD`.
- Invalid login returned `/login?error` and displayed `Identifiants invalides ou compte suspendu.`
- Public registration created `Browser Client`, assigned `CLIENT`, and automatically opened `/espace`.
- A client attempting `/offres/nouvelle` received HTTP 403, confirming provider-only route protection.
- Reloading `/espace` preserved the authenticated client session.
- Client submitted a demand; it was displayed as `En attente` and persisted in `/demandes`.
- Provider accepted the demand, changed it to `Acceptée`, and marked it `Terminée`.
- Client submitted a 5-star review and comment after completion.
- Public provider profile showed average `5.0 / 5` with 1 review and the active offer.

- `e2e/login.spec.ts`: invalid credentials followed by valid demo-client login and logout.
- `e2e/registration.spec.ts`: unique client registration, automatic session, and reload persistence.
- `e2e/publish-offer.spec.ts`: provider login, offer publication, catalogue search, and read-back.
- `e2e/search-and-access.spec.ts`: public catalogue filtering and protected-route role enforcement.
- `e2e/demande-lifecycle.spec.ts`: request creation, provider acceptance/completion, and client evaluation.

## Issues Found

No product defects were found.

One test-state issue was found and fixed during validation: the login E2E test reset to `/login` before submitting valid credentials after an invalid-login attempt. The corrected test was rerun successfully.

## Final Counts

| Category | Passed | Failed |
|----------|--------|--------|
| Maven/Spring integration tests | 46 | 0 |
| Playwright browser tests | 6 | 0 |
| Integrated browser checks | 13 | 0 |

## Known Gaps

- Docker was unavailable, so PostgreSQL infrastructure fidelity was not exercised; H2 was used for startup and tests.
- The Playwright suite ran in headless Chromium, not in other browsers or mobile viewport configurations.
- The report does not replace PostgreSQL-specific integration verification.

## Final Verdict

- **Overall**: PASS
- **Maven exit code**: 0
- **Playwright exit code**: 0
- **Application startup**: PASS
- **Application defects found**: 0
- **Test-code issues found**: 1 test-state issue, corrected and rerun successfully
