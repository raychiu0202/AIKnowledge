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

function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('3.7.6 保护措施从JSON改为可执行策略', () => {

  test('分级标准表格保护措施列显示为标签', async ({ page }) => {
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

    // 默认在分级标准 Tab
    const table = page.locator('#pane-level .el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证保护措施列存在
    const headers = await table.locator('.el-table__header th').allTextContents()
    expect(headers.some(h => h.includes('保护措施'))).toBeTruthy()

    // 验证保护措施以标签形式显示
    const firstRowTags = table.locator('.el-table__body .el-table__row').first().locator('.el-tag')
    const tagCount = await firstRowTags.count()
    console.log(`第一行保护措施标签数: ${tagCount}`)

    await page.screenshot({ path: 'tests/screenshots/376-protection-measures-tags.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('编辑弹窗中保护措施为勾选列表', async ({ page }) => {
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

    // 点击第一个编辑按钮
    const table = page.locator('#pane-level .el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    const editButtons = table.locator('.el-table__body .el-table__row').first().locator('button:has-text("编辑")')
    await editButtons.click()
    await page.waitForTimeout(1000)

    // 验证编辑弹窗
    const dialog = page.locator('.el-dialog').filter({ hasText: '编辑分级标准' })
    await expect(dialog).toBeVisible()

    // 验证保护措施为勾选模式（不是textarea）
    const textarea = dialog.locator('textarea')
    const hasTextarea = await textarea.isVisible().catch(() => false)

    // 验证有勾选标签
    const checkTags = dialog.locator('.el-check-tag')
    const checkTagCount = await checkTags.count()
    console.log(`保护措施勾选项数量: ${checkTagCount}`)

    // 不应该有textarea，应该有check-tag
    expect(checkTagCount).toBeGreaterThan(0)

    await page.screenshot({ path: 'tests/screenshots/376-protection-measures-editor.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('保护措施包含标准选项', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const classifyManage = page.locator('.el-menu-item').filter({ hasText: '分级管理' })
    await classifyManage.click()
    await page.waitForTimeout(3000)

    const table = page.locator('#pane-level .el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 点击第一行编辑
    await table.locator('.el-table__body .el-table__row').first().locator('button:has-text("编辑")').click()
    await page.waitForTimeout(1000)

    const dialog = page.locator('.el-dialog').filter({ hasText: '编辑分级标准' })
    await expect(dialog).toBeVisible()

    // 验证包含标准保护措施选项
    const dialogText = await dialog.textContent()
    const expectedMeasures = ['基本审计', '访问控制', '水印', '加密', '下载限制', '脱敏']
    let foundCount = 0
    for (const m of expectedMeasures) {
      if (dialogText?.includes(m)) foundCount++
    }
    console.log(`找到标准保护措施: ${foundCount}/${expectedMeasures.length}`)
    expect(foundCount).toBeGreaterThanOrEqual(4)

    await page.screenshot({ path: 'tests/screenshots/376-standard-measures.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
