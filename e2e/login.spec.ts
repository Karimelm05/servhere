import { test, expect } from '@playwright/test';

test('login rejects invalid credentials and authenticates a demo client', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill('client@servhere.ma');
  await page.getByLabel('Mot de passe').fill('wrong-password');
  await page.getByRole('button', { name: 'Se connecter' }).click();

  await expect(page.getByRole('alert')).toContainText('Identifiants invalides');

  await page.goto('/login');
  await page.getByLabel('E-mail').fill('client@servhere.ma');
  await page.getByLabel('Mot de passe').fill('Test1234!');
  await page.getByRole('button', { name: 'Se connecter' }).click();

  await expect(page).toHaveURL(/\/espace$/);
  await expect(page.getByRole('heading')).toContainText('Bonjour');
  await expect(page.getByText('Rôle :')).toContainText('CLIENT');

  await page.getByRole('button', { name: 'Déconnexion' }).click();
  await expect(page).toHaveURL(/\/$/);
});
