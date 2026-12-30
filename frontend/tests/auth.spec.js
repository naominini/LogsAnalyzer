
import { test, expect } from '@playwright/test'

const email = `test-${Date.now()}@example.com`
const parola = 'TestPassword123!'

test('utilizatorul se poate înregistra și autentifica', async ({ page }) => {
    await page.goto('/')

    await page.getByRole('button', { name: 'Înregistrează-te' }).click()

    await expect(
        page.getByRole('heading', { name: 'Creează un cont' })
    ).toBeVisible()

    await page.getByPlaceholder('Introdu adresa de email').fill(email)
    await page.getByPlaceholder('Introdu parola').fill(parola)

    await page.getByRole('button', { name: 'Creează cont' }).click()

    await expect(
        page.getByText('Cont creat cu succes! Acum te poți autentifica.')
    ).toBeVisible()

    await page.getByPlaceholder('Introdu adresa de email').fill(email)
    await page.getByPlaceholder('Introdu parola').fill(parola)

    await page.getByRole('button', { name: 'Autentificare' }).click()

    await expect(page.getByText(`Autentificat ca: ${email}`)).toBeVisible()
    await expect(page.getByRole('button', { name: 'Logout' })).toBeVisible()
})

test('autentificarea eșuează cu date incorecte', async ({ page }) => {
    await page.goto('/')

    await page.getByPlaceholder('Introdu adresa de email').fill('gresit@example.com')
    await page.getByPlaceholder('Introdu parola').fill('ParolaGresita123!')

    await page.getByRole('button', { name: 'Autentificare' }).click()

    await expect(
        page.getByText('Email sau parola incorecta.')
    ).toBeVisible()

})
