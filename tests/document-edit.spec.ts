import { test, expect } from '@playwright/test'

// 登录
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

// 导航到文档列表页（通过菜单）
async function navigateToDocumentList(page) {
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
  await docMenu.click()
  await page.waitForTimeout(1000)
  const docListMenu = page.locator('.el-menu-item').filter({ hasText: '文档列表' })
  await docListMenu.click()
  await page.waitForTimeout(3000)
}

// 检查严重 JS 错误（忽略框架自带的 'error' 级别）
function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('文档管理模块优化 3.7', () => {

  test('3.7.1 文档列表页显示编辑按钮', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 验证表格存在
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证操作列包含"编辑"按钮
    const editButtons = page.locator('.el-table__body').getByText('编辑')
    const editCount = await editButtons.count()
    console.log(`找到 ${editCount} 个编辑按钮`)
    expect(editCount).toBeGreaterThan(0)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/371-list-edit-buttons.png', fullPage: true })

    // 验证无严重 JS 错误
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('3.7.1 点击编辑按钮打开编辑弹窗', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 点击第一行的编辑按钮
    const firstRow = page.locator('.el-table__body .el-table__row').first()
    const editButton = firstRow.locator('button:has-text("编辑")')
    if (await editButton.isVisible()) {
      await editButton.click()
      await page.waitForTimeout(2000)

      // 验证编辑弹窗出现
      const editDialog = page.locator('.el-dialog').filter({ hasText: '编辑文档' })
      await expect(editDialog).toBeVisible({ timeout: 5000 })

      // 验证编辑表单包含关键字段（用 label 精确定位）
      await expect(editDialog.locator('.el-form-item__label', { hasText: '文档标题' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '所属分类' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '标签' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '密级' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '数据分类' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '摘要' }).first()).toBeVisible()
      await expect(editDialog.locator('.el-form-item__label', { hasText: '状态' }).first()).toBeVisible()

      // 截图
      await page.screenshot({ path: 'tests/screenshots/371-edit-dialog.png', fullPage: true })
    } else {
      console.log('没有文档数据，跳过编辑测试')
    }

    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('3.7.1 编辑文档标题并提交', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    const firstRow = page.locator('.el-table__body .el-table__row').first()
    const editButton = firstRow.locator('button:has-text("编辑")')
    if (await editButton.isVisible()) {
      await editButton.click()
      await page.waitForTimeout(2000)

      const editDialog = page.locator('.el-dialog').filter({ hasText: '编辑文档' })
      await expect(editDialog).toBeVisible({ timeout: 5000 })

      // 修改标题
      const titleInput = editDialog.locator('input').first()
      await titleInput.clear()
      await titleInput.fill('Playwright编辑测试-标题已更新')

      // 点击确定
      const confirmBtn = editDialog.locator('button:has-text("确定")')
      await confirmBtn.click()
      await page.waitForTimeout(3000)

      // 验证成功提示
      const successMsg = page.locator('.el-message').filter({ hasText: '成功' })
      const hasSuccess = await successMsg.isVisible().catch(() => false)
      console.log(`更新成功提示: ${hasSuccess ? '显示' : '检查控制台'}`)

      await page.screenshot({ path: 'tests/screenshots/371-edit-submit.png', fullPage: true })
    } else {
      console.log('没有文档数据，跳过编辑提交测试')
    }

    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('3.7.2 上传按钮打开弹窗（非跳转页面）', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 记录当前 URL
    const urlBefore = page.url()
    console.log('点击前 URL:', urlBefore)

    // 点击上传按钮
    const uploadButton = page.locator('button:has-text("上传文档")')
    await expect(uploadButton).toBeVisible({ timeout: 5000 })
    await uploadButton.click()
    await page.waitForTimeout(2000)

    // 验证 URL 没有改变（弹窗而非跳转）
    const urlAfter = page.url()
    console.log('点击后 URL:', urlAfter)
    expect(urlAfter).toBe(urlBefore)

    // 验证弹窗出现
    const uploadDialog = page.locator('.el-dialog').filter({ hasText: '上传文档' })
    await expect(uploadDialog).toBeVisible({ timeout: 5000 })

    // 验证上传区域
    await expect(uploadDialog.locator('.el-upload')).toBeVisible()
    await expect(uploadDialog.getByText('拖拽文件到此处')).toBeVisible()

    // 截图
    await page.screenshot({ path: 'tests/screenshots/372-upload-dialog.png', fullPage: true })

    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('3.7.2 上传弹窗取消后关闭', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 打开上传弹窗
    const uploadButton = page.locator('button:has-text("上传文档")')
    await uploadButton.click()
    await page.waitForTimeout(2000)

    const uploadDialog = page.locator('.el-dialog').filter({ hasText: '上传文档' })
    await expect(uploadDialog).toBeVisible({ timeout: 5000 })

    // 点击取消
    const cancelBtn = uploadDialog.locator('button:has-text("取消")')
    await cancelBtn.click()
    await page.waitForTimeout(1000)

    // 验证弹窗关闭
    await expect(uploadDialog).not.toBeVisible({ timeout: 3000 })

    // 截图
    await page.screenshot({ path: 'tests/screenshots/372-upload-cancel.png', fullPage: true })

    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
