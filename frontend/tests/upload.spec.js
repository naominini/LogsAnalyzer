
import { test, expect } from '@playwright/test'

const email = `upload-${Date.now()}@example.com`
const parola = 'TestPassword123!'

test('utilizatorul poate încărca un fișier de log', async ({ page }) => {
    await page.goto('/')

    await page.getByRole('button', { name: 'Înregistrează-te' }).click()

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

    await page.getByRole('button', { name: 'Toate fișierele' }).click()

    await page.locator('input[type="file"]').setInputFiles({
        name: 'test-e2e.log',
        mimeType: 'text/plain',
        buffer: Buffer.from(
            '2026-12-31 10:00:00 INFO Application started\n' +
            '2026-12-31 10:01:00 WARN Something happened\n' +
            '2026-12-31 10:02:00 ERROR Something failed\n'
        )
    })

    await page.getByRole('button', { name: 'Încarcă' }).click()

    await expect(
        page.getByText('Fișierul a fost încărcat și procesat cu succes!')
    ).toBeVisible({ timeout: 15000 })

    await expect(page.getByText('test-e2e.log')).toBeVisible()
})

test('utilizatorul poate șterge un fișier încărcat', async ({ page }) => {
    const emailStergere = `delete-${Date.now()}@example.com`

    await page.goto('/')

    await page.getByRole('button', { name: 'Înregistrează-te' }).click()

    await page.getByPlaceholder('Introdu adresa de email').fill(emailStergere)
    await page.getByPlaceholder('Introdu parola').fill(parola)
    await page.getByRole('button', { name: 'Creează cont' }).click()

    await expect(
        page.getByText('Cont creat cu succes! Acum te poți autentifica.')
    ).toBeVisible()

    await page.getByPlaceholder('Introdu adresa de email').fill(emailStergere)
    await page.getByPlaceholder('Introdu parola').fill(parola)
    await page.getByRole('button', { name: 'Autentificare' }).click()

    await expect(page.getByText(`Autentificat ca: ${emailStergere}`)).toBeVisible()

    await page.getByRole('button', { name: 'Toate fișierele' }).click()

    await page.locator('input[type="file"]').setInputFiles({
        name: 'test-delete-e2e.log',
        mimeType: 'text/plain',
        buffer: Buffer.from(
            '2026-12-31 10:00:00 INFO Application started\n' +
            '2026-12-31 10:01:00 ERROR Something failed\n'
        )
    })

    await page.getByRole('button', { name: 'Încarcă' }).click()

    await expect(
        page.getByText('Fișierul a fost încărcat și procesat cu succes!')
    ).toBeVisible({ timeout: 15000 })

    const rand = page.getByRole('row').filter({
        hasText: 'test-delete-e2e.log'
    })

    await expect(rand).toBeVisible()

    await rand.getByRole('button', { name: 'Șterge' }).click()

    await expect(page.getByText('Ștergere fișier')).toBeVisible()

    await page.getByRole('button', { name: 'Șterge', exact: true }).last().click()

    await expect(rand).not.toBeVisible()
})