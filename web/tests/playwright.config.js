const { defineConfig, devices } = require('@playwright/test');

module.exports = defineConfig({
  testDir: '.',
  timeout: 30_000,
  fullyParallel: true,
  retries: 0,
  use: {
    ...devices['iPhone 13'],
    // Chromium aux dimensions d'un iPhone : le moteur de Safari n'est pas nécessaire pour ces gestes.
    defaultBrowserType: 'chromium',
    baseURL: 'http://127.0.0.1:8126/',
    locale: 'fr-FR',
    timezoneId: 'Europe/Paris',
    serviceWorkers: 'block',
    actionTimeout: 8_000,
    launchOptions: process.env.CHROMIUM ? { executablePath: process.env.CHROMIUM } : {},
  },
  webServer: { command: 'node serveur.js', url: 'http://127.0.0.1:8126/' },
});
