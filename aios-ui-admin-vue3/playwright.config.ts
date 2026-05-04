import { defineConfig, devices } from '@playwright/test'

export default defineConfig({
  testDir: './tests',
  testMatch: '**/*.{spec,test}.ts',
  fullyParallel: false, // 串行运行，避免干扰
  forbidOnly: !!process.env.CI,
  retries: 1,
  workers: 1,
  reporter: [['html'], ['list']],
  use: {
    baseURL: 'http://localhost:84',
    trace: 'retain-on-failure',
    screenshot: 'always',
    video: 'retain-on-failure',
    headless: false, // 显示浏览器
    launchOptions: {
      slowMo: 500 // 减慢操作，便于观察
    }
  },
  projects: [
    {
      name: 'chromium',
      use: {
        ...devices['Desktop Chrome'],
      },
    },
  ],
  webServer: {
    command: 'npm run dev',
    url: 'http://localhost:84',
    reuseExistingServer: !process.env.CI,
    timeout: 120000,
  },
})
