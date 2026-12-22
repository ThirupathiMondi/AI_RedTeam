import { defineConfig } from '@playwright/test'

export default defineConfig({
  testDir: 'tests',
  workers: 1,
  retries: 0,
  reporter: 'line',
  use: {
    baseURL: 'http://127.0.0.1:8080',
    channel: 'chrome',
    serviceWorkers: 'block',
    launchOptions: { args: ['--disable-background-networking', '--disable-component-update'] },
  },
})
