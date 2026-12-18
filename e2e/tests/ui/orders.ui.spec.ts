import { test, expect } from '@playwright/test';

const STUDENT_ID = '202310825';

test.describe('Orders UI', () => {
  test('submits a valid order and displays PAID confirmation', async ({ page }) => {
    await page.goto('/');

    await page.getByLabel('Customer ID').fill('ui-' + STUDENT_ID);
    await page.getByLabel('Quantity').fill('2');
    await page.getByLabel('Unit price').fill('25');

    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText(/Order PAID - total 50/)).toBeVisible();
  });

  test('displays error message when quantity is invalid', async ({ page }) => {
    await page.goto('/');

    await page.getByLabel('Customer ID').fill('ui-err-' + STUDENT_ID);
    await page.getByLabel('Quantity').fill('0');
    await page.getByLabel('Unit price').fill('20');

    await page.getByRole('button', { name: 'Place order' }).click();

    await expect(page.getByText(/Request rejected: Quantity must be positive/)).toBeVisible();
  });
});