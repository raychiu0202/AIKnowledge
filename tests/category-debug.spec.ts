import { test, expect } from '@playwright/test'

// Helper: login to the system
async function login(page: any) {
  await page.goto('http://localhost:84/#/login')
  const loginForm = page.locator('.login-form').first()
  await loginForm.waitFor({ state: 'visible', timeout: 20000 })
  const tenantInput = loginForm.locator('input[placeholder*="租户"]').first()
  if (await tenantInput.isVisible()) {
    await tenantInput.clear()
    await tenantInput.fill('芋道源码')
  }
  await loginForm.locator('input[placeholder*="用户名"]').first().fill('admin')
  await loginForm.locator('input[placeholder*="密码"]').first().fill('admin123')
  await loginForm.locator('button').filter({ hasText: /登录/ }).first().click()
  await page.waitForSelector('.el-menu', { timeout: 15000 })
  await page.waitForTimeout(3000)
}

test.describe('分类管理调试测试', () => {
  test('调试：检查分类页面实际内容', async ({ page }) => {
    // Collect all console messages
    const consoleMsgs: string[] = []
    page.on('console', msg => consoleMsgs.push(`${msg.type()}: ${msg.text()}`))
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // Navigate via menu
    const menu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ }).first()
    await menu.click()
    await page.waitForTimeout(1000)
    const subItem = page.locator('.el-menu-item').filter({ hasText: /文档分类/ }).first()
    await subItem.click()
    await page.waitForTimeout(5000)

    // Log current URL
    console.log('Current URL:', page.url())

    // Screenshot
    await page.screenshot({ path: 'tests/screenshots/debug-01-category-menu.png', fullPage: true })

    // Check what's actually on the page
    const bodyText = await page.locator('body').innerText()
    console.log('Page body text (first 500 chars):', bodyText.substring(0, 500))

    // Check for any card elements
    const cards = await page.locator('.el-card').count()
    console.log('el-card count:', cards)

    const cardHeaders = await page.locator('.el-card__header').count()
    console.log('el-card__header count:', cardHeaders)

    const buttons = await page.locator('button').count()
    console.log('button count:', buttons)

    // Get all button texts
    for (let i = 0; i < Math.min(buttons, 20); i++) {
      const text = await page.locator('button').nth(i).innerText().catch(() => '(empty)')
      console.log(`button[${i}]:`, text)
    }

    // Check for tree
    const trees = await page.locator('.el-tree').count()
    console.log('el-tree count:', trees)

    // Check for empty state
    const empties = await page.locator('.el-empty').count()
    console.log('el-empty count:', empties)

    // Print console messages
    console.log('\n=== Console Messages ===')
    consoleMsgs.forEach(m => console.log(m))

    console.log('\n=== Page Errors ===')
    pageErrors.forEach(e => console.log(e))

    // Check network requests
    const responses: string[] = []
    page.on('response', resp => {
      if (resp.url().includes('/document/category')) {
        responses.push(`${resp.status()} ${resp.url()}`)
      }
    })

    // Reload and capture network
    await page.reload()
    await page.waitForTimeout(5000)

    console.log('\n=== Category API Responses ===')
    responses.forEach(r => console.log(r))

    await page.screenshot({ path: 'tests/screenshots/debug-02-category-reload.png', fullPage: true })
  })
})
