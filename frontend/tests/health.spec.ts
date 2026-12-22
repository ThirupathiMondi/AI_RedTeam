import { expect, test } from '@playwright/test'

test.beforeEach(async ({ context }) => {
  await context.route('**/*', route => {
    const url = new URL(route.request().url())
    return url.origin === 'http://127.0.0.1:8080' ? route.continue() : route.abort()
  })
})

test('renders live health and restores keyboard focus', async ({ page }) => {
  await page.goto('/')
  await expect(page.getByText('Backend operational')).toBeVisible()
  await expect(page.getByText('Up', { exact: true })).toHaveCount(3)
  const about = page.getByRole('button', { name: 'What’s included?' })
  await about.focus()
  await page.keyboard.press('Enter')
  await expect(page.getByRole('dialog')).toBeVisible()
  await page.keyboard.press('Escape')
  await expect(about).toBeFocused()
  await page.setViewportSize({ width: 360, height: 800 })
  await expect(page.getByRole('heading', { name: 'Backend health' })).toBeVisible()
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(360)
})

test('invalid response stays unknown and refresh recovers', async ({ page }) => {
  await page.route('**/q/health/ready', route =>
    route.fulfill({ json: { status: 'untrusted-marker' } }), { times: 1 })
  await page.goto('/')
  await expect(page.getByText('Health unconfirmed')).toBeVisible()
  await expect(page.getByText('Unknown', { exact: true })).toBeVisible()
  await expect(page.getByText('untrusted-marker')).toHaveCount(0)
  await page.getByRole('button', { name: 'Refresh' }).click()
  await expect(page.getByText('Backend operational')).toBeVisible()
})

test('an unavailable check cannot appear healthy', async ({ page }) => {
  await page.route('**/q/health/live', route =>
    route.fulfill({ status: 503, json: { status: 'DOWN', checks: [{ name: 'test', status: 'DOWN' }] } }))
  await page.goto('/')
  await expect(page.getByText('Service interruption')).toBeVisible()
  await expect(page.getByText('Down', { exact: true })).toBeVisible()
})

const unconfirmed = [
  { label: 'missing checks', body: { status: 'UP' } },
  { label: 'non-array checks', body: { status: 'UP', checks: {} } },
  { label: 'missing name', body: { status: 'UP', checks: [{ status: 'UP' }] } },
  { label: 'unknown status', body: { status: 'UP', checks: [{ name: 'test', status: 'OTHER' }] } },
  { label: 'invalid data', body: { status: 'UP', checks: [{ name: 'test', status: 'UP', data: [] }] } },
  { label: 'contradictory status', body: { status: 'UP', checks: [{ name: 'test', status: 'DOWN' }] } },
  { label: 'wrong media type', body: { status: 'UP', checks: [] }, type: 'text/notjson' },
  { label: 'missing checks on failure', body: { status: 'DOWN' }, code: 503 },
  { label: 'wrong HTTP status', body: { status: 'UP', checks: [] }, code: 503 },
]
for (const example of unconfirmed) {
  test(`unconfirmed readiness: ${example.label}`, async ({ page }) => {
    await page.route('**/q/health/ready', route => route.fulfill({
      status: example.code ?? 200, contentType: example.type ?? 'application/json',
      body: JSON.stringify(example.body),
    }))
    await page.goto('/')
    await expect(page.getByText('Health unconfirmed')).toBeVisible()
    await expect(page.getByText('Unknown', { exact: true })).toBeVisible()
    await expect(page.getByText('Backend operational')).toHaveCount(0)
  })
}
