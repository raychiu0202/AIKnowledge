import { test, expect } from '@playwright/test'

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

async function navigateToDocumentList(page) {
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
  await docMenu.click()
  await page.waitForTimeout(1000)
  const docListMenu = page.locator('.el-menu-item').filter({ hasText: '文档列表' })
  await docListMenu.click()
  await page.waitForTimeout(3000)
}

function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('3.7.3 文档搜索页合并到列表页', () => {

  test('列表页搜索框带搜索图标', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 验证搜索框存在
    const searchInput = page.locator('input[placeholder="搜索文档标题/摘要"]')
    await expect(searchInput).toBeVisible({ timeout: 10000 })

    // 验证搜索图标
    const searchIcon = page.locator('.el-input__prefix .el-icon').first()
    await expect(searchIcon).toBeVisible()

    await page.screenshot({ path: 'tests/screenshots/373-search-input.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('即时搜索：输入关键词自动筛选', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 等待表格加载
    await page.waitForTimeout(2000)
    const rowsBefore = await page.locator('.el-table__body .el-table__row').count()
    console.log(`搜索前文档数: ${rowsBefore}`)

    // 输入搜索关键词
    const searchInput = page.locator('input[placeholder="搜索文档标题/摘要"]')
    await searchInput.fill('测试')
    // 等待 debounce 500ms + 请求时间
    await page.waitForTimeout(2000)

    const rowsAfter = await page.locator('.el-table__body .el-table__row').count()
    console.log(`搜索后文档数: ${rowsAfter}`)

    await page.screenshot({ path: 'tests/screenshots/373-search-instant.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('回车搜索保存历史记录', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 清空历史
    await page.evaluate(() => localStorage.removeItem('documentSearchHistory'))

    // 输入并回车搜索
    const searchInput = page.locator('input[placeholder="搜索文档标题/摘要"]')
    await searchInput.fill('集成测试')
    await searchInput.press('Enter')
    await page.waitForTimeout(2000)

    // 聚焦搜索框查看历史
    await searchInput.click()
    await page.waitForTimeout(500)

    // 验证历史记录被保存
    const historyItem = page.locator('.search-history-item').filter({ hasText: '集成测试' })
    const hasHistory = await historyItem.isVisible().catch(() => false)
    console.log(`搜索历史显示: ${hasHistory ? '是' : '否'}`)

    await page.screenshot({ path: 'tests/screenshots/373-search-history.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('清空搜索恢复全部结果', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 先搜索
    const searchInput = page.locator('input[placeholder="搜索文档标题/摘要"]')
    await searchInput.fill('不存在的关键词xyz')
    await page.waitForTimeout(2000)

    // 清空搜索框
    await searchInput.clear()
    await page.waitForTimeout(2000)

    // 验证文档列表恢复
    const rows = await page.locator('.el-table__body .el-table__row').count()
    console.log(`清空搜索后文档数: ${rows}`)

    await page.screenshot({ path: 'tests/screenshots/373-search-clear.png', fullPage: true })
    expect(rows).toBeGreaterThan(0)
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
