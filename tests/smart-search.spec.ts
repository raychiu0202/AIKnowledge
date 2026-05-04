import { test, expect } from '@playwright/test'

// 登录函数
async function login(page) {
  await page.goto('http://localhost:84')
  await page.waitForTimeout(2000)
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

// 通过菜单导航到智能搜索页面
async function navigateToSmartSearch(page) {
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
  await docMenu.click()
  await page.waitForTimeout(1000)
  const searchMenu = page.locator('.el-menu-item').filter({ hasText: '智能搜索' })
  await searchMenu.click()
  await page.waitForTimeout(3000)
}

test.describe('智能搜索功能测试', () => {

  test('智能搜索页面正常渲染，无 JavaScript 错误', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToSmartSearch(page)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/smart-search-page.png', fullPage: true })

    // 验证搜索输入框可见（placeholder 包含 "问题"）
    const searchInput = page.locator('input[placeholder*="问题"]').first()
    await expect(searchInput).toBeVisible({ timeout: 10000 })

    // 验证搜索按钮可见
    const searchBtn = page.locator('button').filter({ hasText: /搜索/ }).first()
    await expect(searchBtn).toBeVisible()

    // 验证无 JS 错误（排除通用 "error" 字符串）
    const criticalErrors = pageErrors.filter(e => e !== 'error')
    expect(criticalErrors).toHaveLength(0)
  })

  test('智能搜索 — 输入关键词搜索并验证结果', async ({ page }) => {
    test.setTimeout(120000) // AI 回答需要等待 Ollama 响应

    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToSmartSearch(page)

    // 输入搜索关键词
    const searchInput = page.locator('input[placeholder*="问题"]').first()
    await expect(searchInput).toBeVisible({ timeout: 10000 })
    await searchInput.fill('测试')

    // 点击搜索按钮
    const searchBtn = page.locator('button').filter({ hasText: /搜索/ }).first()
    await searchBtn.click()

    // 等待搜索结果（最多等 30 秒，Ollama 可能需要时间）
    await page.waitForTimeout(20000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/smart-search-results.png', fullPage: true })

    // 验证 AI 回答区域或文档列表或无结果提示至少出现一个
    const aiAnswerSection = page.locator('.ai-answer-section')
    const searchResults = page.locator('.search-results')
    const emptyResult = page.locator('.el-empty')

    const hasAiAnswer = await aiAnswerSection.isVisible().catch(() => false)
    const hasResults = await searchResults.isVisible().catch(() => false)
    const hasEmpty = await emptyResult.isVisible().catch(() => false)

    expect(hasAiAnswer || hasResults || hasEmpty).toBeTruthy()

    // 验证无 JS 错误
    const criticalErrors = pageErrors.filter(e => e !== 'error')
    expect(criticalErrors).toHaveLength(0)
  })

  test('菜单验证 — 「智能搜索」菜单存在，「AI 知识库」菜单已隐藏', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.waitForTimeout(2000)

    // 先展开「文档管理」菜单
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)

    // 验证「智能搜索」菜单可见
    const smartSearchMenu = page.locator('.el-menu-item').filter({ hasText: '智能搜索' })
    await expect(smartSearchMenu.first()).toBeVisible({ timeout: 5000 })

    // 验证「AI 知识库」菜单不可见
    const knowledgeMenu = page.locator('.el-menu-item').filter({ hasText: /^AI 知识库$/ })
    const knowledgeMenuCount = await knowledgeMenu.count()
    for (let i = 0; i < knowledgeMenuCount; i++) {
      const isVisible = await knowledgeMenu.nth(i).isVisible().catch(() => false)
      expect(isVisible).toBeFalsy()
    }

    // 验证无 JS 错误
    const criticalErrors = pageErrors.filter(e => e !== 'error')
    expect(criticalErrors).toHaveLength(0)
  })

  test('通过菜单导航到智能搜索页面', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.waitForTimeout(2000)

    // 展开「文档管理」菜单
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)

    // 点击「智能搜索」菜单
    const smartSearchMenu = page.locator('.el-menu-item').filter({ hasText: '智能搜索' }).first()
    await smartSearchMenu.click()
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/smart-search-via-menu.png', fullPage: true })

    // 验证搜索输入框可见
    const searchInput = page.locator('input[placeholder*="问题"]').first()
    await expect(searchInput).toBeVisible({ timeout: 10000 })

    // 验证无 JS 错误
    const criticalErrors = pageErrors.filter(e => e !== 'error')
    expect(criticalErrors).toHaveLength(0)
  })

})
