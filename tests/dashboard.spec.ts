import { test, expect } from '@playwright/test'

// 登录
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

test.describe('AI 知识库首页', () => {
  test('首页正常渲染，无 JavaScript 错误', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    // 首页就是登录后的默认页面
    await page.waitForTimeout(3000)

    // 验证欢迎文字
    await expect(page.locator('.greeting')).toBeVisible({ timeout: 10000 })

    // 验证搜索框
    await expect(page.locator('.search-input')).toBeVisible()

    // 验证统计卡片
    await expect(page.locator('.stat-card').first()).toBeVisible()

    // 验证快捷入口
    await expect(page.locator('.shortcut-item').first()).toBeVisible()

    // 断言无 JS 错误
    expect(pageErrors).toHaveLength(0)
  })

  test('首页搜索跳转到文档搜索页', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await page.waitForTimeout(3000)

    // 在首页搜索框输入关键词
    const searchInput = page.locator('.search-input input').first()
    await searchInput.fill('测试文档')
    await page.locator('.search-input .el-button').filter({ hasText: /搜索/ }).click()
    await page.waitForTimeout(3000)

    // 验证跳转到搜索页
    expect(page.url()).toContain('/document/search')
    expect(page.url()).toContain('keyword=%E6%B5%8B%E8%AF%95')

    // 断言无 JS 错误
    expect(pageErrors).toHaveLength(0)
  })

  test('首页最近文档可见', async ({ page }) => {
    await login(page)
    await page.waitForTimeout(3000)

    // 验证最近文档卡片标题可见
    await expect(page.locator('text=最近文档')).toBeVisible({ timeout: 10000 })
  })

  test('首页图表区域渲染', async ({ page }) => {
    await login(page)
    await page.waitForTimeout(5000)

    // 验证图表标题可见
    await expect(page.locator('text=密级分布')).toBeVisible({ timeout: 10000 })
    await expect(page.locator('text=文件类型分布')).toBeVisible({ timeout: 10000 })
  })
})
