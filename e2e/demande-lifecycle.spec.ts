import { test, expect } from '@playwright/test';

async function login(page: import('@playwright/test').Page, email: string) {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Mot de passe').fill('Test1234!');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/espace$/);
}

test('client request is accepted, completed, and evaluated by the client', async ({ page }) => {
  const title = `E2E Demande ${Date.now()}`;
  const need = `Besoin e2e ${Date.now()}`;

  await login(page, 'prestataire@servhere.ma');
  await page.goto('/offres/nouvelle');
  await page.getByLabel('Titre').fill(title);
  await page.getByLabel('Description').fill('Offre créée pour le cycle complet de demande.');
  await page.getByLabel('Catégorie').selectOption({ label: 'Informatique' });
  await page.getByLabel('Tarif (MAD)').fill('175');
  await page.getByRole('button', { name: 'Publier' }).click();
  await expect(page).toHaveURL(/\/offres$/);

  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await login(page, 'client@servhere.ma');

  await page.goto('/offres');
  await page.getByLabel('Mot-clé').fill(title);
  await page.getByRole('button', { name: 'Rechercher' }).click();
  await page.getByRole('heading', { name: title }).getByRole('link').click();

  await page.getByRole('link', { name: 'Envoyer une demande' }).click();
  await page.getByLabel('Votre besoin').fill(need);
  await page.getByRole('button', { name: 'Envoyer la demande' }).click();
  await expect(page).toHaveURL(/\/demandes$/);
  await expect(page.getByRole('heading', { name: title })).toBeVisible();
  await expect(page.getByText(need)).toBeVisible();
  const clientArticle = page.getByRole('article').filter({
    has: page.getByRole('heading', { name: title }),
  });
  await expect(clientArticle.getByText('En attente', { exact: true })).toBeVisible();

  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await login(page, 'prestataire@servhere.ma');
  await page.goto('/demandes');
  await expect(page.getByRole('heading', { name: title })).toBeVisible();
  const providerArticle = page.getByRole('article').filter({
    has: page.getByRole('heading', { name: title }),
  });
  await providerArticle.getByRole('button', { name: 'Accepter' }).click();
  await expect(page.getByText('Demande acceptée.')).toBeVisible();

  const providerCompletedArticle = page.getByRole('article').filter({
    has: page.getByRole('heading', { name: title }),
  });
  await providerCompletedArticle.getByRole('button', { name: 'Marquer comme terminée' }).click();
  await expect(page.getByText('Demande marquée comme terminée')).toBeVisible();

  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await login(page, 'client@servhere.ma');
  await page.goto('/demandes');
  await expect(page.getByRole('heading', { name: title })).toBeVisible();
  const evaluationArticle = page.getByRole('article').filter({
    has: page.getByRole('heading', { name: title }),
  });
  await evaluationArticle.getByRole('link', { name: 'Évaluer ce prestataire' }).click();

  await page.getByText('5 ★', { exact: true }).click();
  await page.getByLabel('Votre commentaire').fill('Excellent service validé en E2E.');
  await page.getByRole('button', { name: 'Publier mon avis' }).click();
  await expect(page).toHaveURL(/\/demandes$/);
  await expect(page.getByText('Merci, votre avis a été publié')).toBeVisible();
  await expect(page.getByText('Avis envoyé')).toBeVisible();
});
