import { test, expect } from '@playwright/test';

test('public catalogue filters offers by keyword and category', async ({ page }) => {
  await page.goto('/offres');
  await page.getByLabel('Mot-clé').fill('offre-inexistante-e2e');
  await page.getByRole('button', { name: 'Rechercher' }).click();

  await expect(page).toHaveURL(/\/offres\?.*q=/);
  await expect(page.getByText('Aucun résultat trouvé')).toBeVisible();

  await page.goto('/offres');
  await page.getByLabel('Catégorie').selectOption({ label: 'Informatique' });
  await page.getByRole('button', { name: 'Rechercher' }).click();
  await expect(page).toHaveURL(/categorie=/);
});

test('protected provider and client routes enforce role access', async ({ page }) => {
  await page.goto('/offres/nouvelle');
  await expect(page).toHaveURL(/\/login$/);

  await page.goto('/login');
  await page.getByLabel('E-mail').fill('client@servhere.ma');
  await page.getByLabel('Mot de passe').fill('Test1234!');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/offres\/nouvelle(?:\?.*)?$/);

  const forbidden = await page.goto('/offres/nouvelle');
  expect(forbidden?.status()).toBe(403);
  await expect(page.locator('body')).not.toContainText('Publier une offre');
});
