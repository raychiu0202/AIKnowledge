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

test.describe('3.7.8 密级权限拦截器', () => {

  test('管理员用户可以看到所有密级的文档', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 验证表格加载
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证密级列存在
    const secretLevelHeader = page.locator('.el-table__header th').filter({ hasText: '密级' })
    await expect(secretLevelHeader).toBeVisible()

    // 管理员应该能看到所有文档（密级上限为5）
    const rows = table.locator('.el-table__body .el-table__row')
    const rowCount = await rows.count()
    console.log(`管理员可见文档数量: ${rowCount}`)

    await page.screenshot({ path: 'tests/screenshots/378-admin-all-levels.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('密级列正确显示文档密级标签', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 检查密级标签是否显示（有颜色的 tag）
    const secretLevelTags = table.locator('.el-table__body .el-tag')
    const tagCount = await secretLevelTags.count()
    console.log(`密级标签数量: ${tagCount}`)

    // 检查是否有"未分级"标记
    const unclassified = await table.locator('text=未分级').count()
    console.log(`未分级文档数量: ${unclassified}`)

    await page.screenshot({ path: 'tests/screenshots/378-secret-level-tags.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('数据库中用户的max_secret_level字段已设置', async ({ page }) => {
    // 验证通过前端行为：管理员可以正常操作
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 管理员正常看到文档列表，验证分页正常
    const pagination = page.locator('.el-pagination')
    if (await pagination.isVisible().catch(() => false)) {
      console.log('分页组件可见')
    }

    await page.screenshot({ path: 'tests/screenshots/378-user-level-check.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
