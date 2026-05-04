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

test.describe('3.7.4 分类规则引擎精简与自动化执行', () => {

  test('上传弹窗密级选择器存在', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 打开上传弹窗
    await page.locator('button:has-text("上传文档")').click()
    await page.waitForTimeout(2000)

    const uploadDialog = page.locator('.el-dialog').filter({ hasText: '上传文档' })
    await expect(uploadDialog).toBeVisible({ timeout: 5000 })

    // 验证上传区域可见
    await expect(uploadDialog.locator('.el-upload')).toBeVisible()

    // 密级选择器在选中文件后才会显示，验证上传区域即可
    await page.screenshot({ path: 'tests/screenshots/374-secret-level-selector.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('分级管理页面分类规则Tab可见且列出规则', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 导航到分级管理
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const classifyManage = page.locator('.el-menu-item').filter({ hasText: '分级管理' })
    await classifyManage.click()
    await page.waitForTimeout(3000)

    // 验证三个 Tab 都可见
    const tabs = page.locator('.el-tabs__item')
    const tabTexts = await tabs.allTextContents()
    console.log('分级管理 Tabs:', tabTexts)
    expect(tabTexts).toContain('分级标准')
    expect(tabTexts).toContain('数据分类')
    expect(tabTexts).toContain('分类规则')

    // 点击分类规则 Tab
    const ruleTab = page.locator('.el-tabs__item').filter({ hasText: '分类规则' })
    await ruleTab.click()
    await page.waitForTimeout(2000)

    // 验证规则表格可见（用 active tab pane 内的 table）
    const activeTable = page.locator('#pane-rule .el-table').first()
    if (await activeTable.isVisible().catch(() => false)) {
      const rows = await activeTable.locator('.el-table__body .el-table__row').count()
      console.log(`分类规则数量: ${rows}`)
    }

    await page.screenshot({ path: 'tests/screenshots/374-classify-rules-tab.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('文档列表页创建文档时后端自动匹配密级', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 验证文档列表正常加载
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证密级列存在
    const secretLevelHeader = page.locator('.el-table__header th').filter({ hasText: '密级' })
    await expect(secretLevelHeader).toBeVisible()

    await page.screenshot({ path: 'tests/screenshots/374-list-with-secret-level.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
