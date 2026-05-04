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

test.describe('3.7.9 文档列表批量操作', () => {

  test('表格存在多选列（Checkbox）', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 验证表格可见
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证存在多选列（Checkbox）
    const checkboxHeader = table.locator('.el-table__header .el-checkbox').first()
    await expect(checkboxHeader).toBeVisible()

    await page.screenshot({ path: 'tests/screenshots/379-table-checkbox.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('勾选文档后显示批量操作按钮', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 检查是否有文档行
    const rows = table.locator('.el-table__body .el-table__row')
    const rowCount = await rows.count()

    if (rowCount > 0) {
      // 勾选第一行
      const firstRowCheckbox = rows.first().locator('.el-checkbox')
      await firstRowCheckbox.click()
      await page.waitForTimeout(500)

      // 验证批量操作按钮出现
      await expect(page.locator('button:has-text("批量修改密级")')).toBeVisible()
      await expect(page.locator('button:has-text("批量修改分类")')).toBeVisible()
      await expect(page.locator('button:has-text("批量删除")')).toBeVisible()

      // 验证选中计数
      await expect(page.locator('text=已选 1 项')).toBeVisible()

      // 如果有第二行，勾选它
      if (rowCount > 1) {
        const secondRowCheckbox = rows.nth(1).locator('.el-checkbox')
        await secondRowCheckbox.click()
        await page.waitForTimeout(500)
        await expect(page.locator('text=已选 2 项')).toBeVisible()
      }
    }

    await page.screenshot({ path: 'tests/screenshots/379-batch-buttons.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('点击批量修改密级弹出选择弹窗', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    const rows = table.locator('.el-table__body .el-table__row')
    const rowCount = await rows.count()

    if (rowCount > 0) {
      // 勾选第一行
      await rows.first().locator('.el-checkbox').click()
      await page.waitForTimeout(500)

      // 点击批量修改密级
      await page.locator('button:has-text("批量修改密级")').click()
      await page.waitForTimeout(1000)

      // 验证弹窗出现
      const dialog = page.locator('.el-dialog').filter({ hasText: '批量修改密级' })
      await expect(dialog).toBeVisible()

      // 验证弹窗内容
      await expect(dialog.locator('text=已选文档')).toBeVisible()
      await expect(dialog.locator('text=目标密级')).toBeVisible()

      // 验证密级下拉存在
      const select = dialog.locator('.el-select')
      await expect(select).toBeVisible()

      // 关闭弹窗
      await dialog.locator('button:has-text("取消")').click()
    }

    await page.screenshot({ path: 'tests/screenshots/379-batch-secret-level.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('点击批量修改分类弹出选择弹窗', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    const rows = table.locator('.el-table__body .el-table__row')
    const rowCount = await rows.count()

    if (rowCount > 0) {
      // 勾选第一行
      await rows.first().locator('.el-checkbox').click()
      await page.waitForTimeout(500)

      // 点击批量修改分类
      await page.locator('button:has-text("批量修改分类")').click()
      await page.waitForTimeout(1000)

      // 验证弹窗出现
      const dialog = page.locator('.el-dialog').filter({ hasText: '批量修改分类' })
      await expect(dialog).toBeVisible()

      // 验证弹窗内容
      await expect(dialog.locator('text=目标分类')).toBeVisible()

      // 验证分类选择器存在（el-tree-select renders as el-select wrapper）
      const selectWrapper = dialog.locator('.el-select')
      await expect(selectWrapper).toBeVisible()

      // 关闭弹窗
      await dialog.locator('button:has-text("取消")').click()
    }

    await page.screenshot({ path: 'tests/screenshots/379-batch-category.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('点击批量删除弹出确认弹窗', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    const rows = table.locator('.el-table__body .el-table__row')
    const rowCount = await rows.count()

    if (rowCount > 0) {
      // 勾选第一行
      await rows.first().locator('.el-checkbox').click()
      await page.waitForTimeout(500)

      // 点击批量删除
      await page.locator('button:has-text("批量删除")').click()
      await page.waitForTimeout(1000)

      // 验证确认弹窗出现
      const confirmDialog = page.locator('.el-message-box').filter({ hasText: '批量删除' })
      await expect(confirmDialog).toBeVisible()
      await expect(confirmDialog.locator('text=此操作不可恢复')).toBeVisible()

      // 取消删除
      await confirmDialog.locator('button:has-text("取消")').click()
    }

    await page.screenshot({ path: 'tests/screenshots/379-batch-delete-confirm.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
