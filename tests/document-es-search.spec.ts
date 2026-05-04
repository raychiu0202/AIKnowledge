import { test, expect } from '@playwright/test'

// 登录函数
async function login(page) {
  await page.goto('http://localhost:84/login')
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

test.describe('模块4: 文档搜索功能（ES全文检索）', () => {

  test('搜索页面正常渲染，无 JavaScript 错误', async ({ page }) => {
    test.setTimeout(30000)
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.goto('http://localhost:84/document/search')
    await page.waitForTimeout(3000)

    // 验证搜索输入框可见
    await expect(page.locator('input[placeholder*="关键词"]')).toBeVisible({ timeout: 10000 })

    // 验证同步索引按钮可见
    await expect(page.locator('button').filter({ hasText: /同步索引/ }).first()).toBeVisible({ timeout: 5000 })

    // 无 JS 错误
    const realErrors = pageErrors.filter(e => e !== 'error')
    expect(realErrors).toHaveLength(0)
  })

  test('关键词搜索返回结果', async ({ page }) => {
    test.setTimeout(60000)
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.goto('http://localhost:84/document/search')
    await page.waitForTimeout(3000)

    // 输入搜索关键词
    const searchInput = page.locator('input[placeholder*="关键词"]')
    await searchInput.fill('测试')

    // 按 Enter 搜索
    await searchInput.press('Enter')
    await page.waitForTimeout(3000)

    // 验证有搜索结果
    const resultItems = page.locator('.result-item')
    await expect(resultItems.first()).toBeVisible({ timeout: 5000 })
    const count = await resultItems.count()
    expect(count).toBeGreaterThan(0)

    const realErrors = pageErrors.filter(e => e !== 'error')
    expect(realErrors).toHaveLength(0)
  })

  test('搜索历史显示', async ({ page }) => {
    test.setTimeout(45000)
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.goto('http://localhost:84/document/search')
    await page.waitForTimeout(3000)

    // 执行搜索
    const searchInput = page.locator('input[placeholder*="关键词"]')
    await searchInput.fill('历史测试')
    await searchInput.press('Enter')
    await page.waitForTimeout(3000)

    // 检查本地搜索历史被保存
    const hasHistory = await page.evaluate(() => {
      return !!localStorage.getItem('document_search_history')
    })
    expect(hasHistory).toBeTruthy()

    const realErrors = pageErrors.filter(e => e !== 'error')
    expect(realErrors).toHaveLength(0)
  })

  test('同步索引功能', async ({ page }) => {
    test.setTimeout(30000)
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.goto('http://localhost:84/document/search')
    await page.waitForTimeout(3000)

    // 点击同步索引
    const syncButton = page.locator('button').filter({ hasText: /同步索引/ }).first()
    await expect(syncButton).toBeVisible()
    await syncButton.click()
    await page.waitForTimeout(3000)

    // 验证成功消息
    const msg = page.locator('.el-message--success')
    await expect(msg).toBeVisible({ timeout: 5000 })

    const realErrors = pageErrors.filter(e => e !== 'error')
    expect(realErrors).toHaveLength(0)
  })

  test('搜索页面筛选功能', async ({ page }) => {
    test.setTimeout(30000)
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.goto('http://localhost:84/document/search')
    await page.waitForTimeout(3000)

    // 展开筛选
    const filterToggle = page.locator('button').filter({ hasText: /展开筛选/ }).first()
    await filterToggle.click()
    await page.waitForTimeout(500)

    // 验证筛选区域可见
    const filterArea = page.locator('.filter-area')
    await expect(filterArea).toBeVisible()

    const realErrors = pageErrors.filter(e => e !== 'error')
    expect(realErrors).toHaveLength(0)
  })

})
