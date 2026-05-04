import { test, expect } from '@playwright/test'

// 登录函数
async function login(page) {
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
  await page.waitForTimeout(2000)
}

test.describe('AI 管理菜单验证', () => {

  test('侧边栏应显示 AI 大模型菜单', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 查找 AI 大模型菜单
    const aiMenu = page.locator('.el-menu-item, .el-sub-menu__title').filter({ hasText: /AI 大模型|AI大模型/ }).first()
    await expect(aiMenu).toBeVisible({ timeout: 10000 })

    await page.screenshot({ path: 'tests/screenshots/ai-menu-sidebar.png', fullPage: false })
    expect(pageErrors).toHaveLength(0)
  })

  test('AI 模型管理页面可访问', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 展开 AI 大模型菜单
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI 大模型|AI大模型/ }).first()
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }

    // 点击 AI 模型管理
    const modelMenu = page.locator('.el-menu-item').filter({ hasText: /AI 模型管理|模型管理/ }).first()
    await expect(modelMenu).toBeVisible({ timeout: 5000 })
    await modelMenu.click()
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/ai-model-page.png', fullPage: true })
    expect(pageErrors).toHaveLength(0)
  })

  test('API 密钥管理页面可访问', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 展开 AI 大模型菜单
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI 大模型|AI大模型/ }).first()
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }

    // 点击 API 密钥管理
    const apiKeyMenu = page.locator('.el-menu-item').filter({ hasText: /API 密钥管理|密钥管理/ }).first()
    await expect(apiKeyMenu).toBeVisible({ timeout: 5000 })
    await apiKeyMenu.click()
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/ai-apikey-page.png', fullPage: true })
    expect(pageErrors).toHaveLength(0)
  })

  test('聊天角色管理页面可访问', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 直接 URL 访问
    await page.goto('http://localhost:84/#/ai/chat-role')
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/ai-chat-role-page.png', fullPage: true })
    expect(pageErrors).toHaveLength(0)
  })

  test('AI 工具管理页面可访问', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 直接 URL 访问
    await page.goto('http://localhost:84/#/ai/tool')
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/ai-tool-page.png', fullPage: true })
    expect(pageErrors).toHaveLength(0)
  })

  test('AI 对话管理页面可访问', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 直接 URL 访问
    await page.goto('http://localhost:84/#/ai/chat-manager')
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/ai-chat-manager-page.png', fullPage: true })
    expect(pageErrors).toHaveLength(0)
  })
})
