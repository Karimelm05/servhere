import { test, expect } from '@playwright/test';

test('provider can publish an offer and read it back from the catalogue', async ({ page }) => {
  const title = `E2E Support ${Date.now()}`;

  await page.goto('/login');
  await page.getByLabel('E-mail').fill('prestataire@servhere.ma');
  await page.getByLabel('Mot de passe').fill('Test1234!');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/espace$/);

  await page.goto('/offres/nouvelle');
  await page.getByLabel('Titre').fill(title);
  await page.getByLabel('Description').fill('Description de validation automatique.');
  await page.getByLabel('Catégorie').selectOption({ label: 'Informatique' });
  await page.getByLabel('Tarif (MAD)').fill('150');
  await page.getByRole('button', { name: 'Publier' }).click();

  await expect(page).toHaveURL(/\/offres$/);
  await expect(page.getByRole('status')).toContainText('Votre offre a été publiée');

  await page.getByLabel('Mot-clé').fill(title);
  await page.getByRole('button', { name: 'Rechercher' }).click();
  await expect(page.getByRole('heading', { name: title })).toBeVisible();
  await expect(page.getByText('150')).toBeVisible();
});
