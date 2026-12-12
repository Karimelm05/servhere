import { test, expect } from '@playwright/test';

test('registration creates a unique client and starts an authenticated session', async ({ page }) => {
  const suffix = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  const email = `e2e-client-${suffix}@example.test`;

  await page.goto('/inscription');
  await page.getByLabel('Nom').fill(`E2E Client ${suffix}`);
  await page.getByLabel('E-mail').fill(email);
  await page.getByLabel('Mot de passe').fill('Test1234!');
  await page.getByText('Client', { exact: true }).click();
  await page.getByRole('button', { name: 'Créer mon compte' }).click();

  await expect(page).toHaveURL(/\/espace$/);
  await expect(page.getByRole('heading')).toContainText(`E2E Client ${suffix}`);
  await expect(page.getByText('Rôle :')).toContainText('CLIENT');

  await page.reload();
  await expect(page.getByRole('heading')).toContainText(`E2E Client ${suffix}`);
});
