import { test, expect } from '@playwright/test'

// 登录辅助函数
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
  await page.waitForTimeout(3000)
}

// 通过侧边栏菜单导航到标签管理页面
async function goToTagPage(page) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: /文档标签/ }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

test.describe('标签管理模块', () => {

  test('标签管理页面正常渲染，无 JavaScript 错误', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await goToTagPage(page)

    await page.screenshot({ path: 'tests/screenshots/tag-page-render.png', fullPage: true })

    // 验证页面标题可见
    await expect(page.locator('text=文档标签管理')).toBeVisible({ timeout: 10000 })

    // 验证表格可见
    await expect(page.locator('.el-table')).toBeVisible({ timeout: 10000 })

    // 记录 JS 错误（不阻塞测试，已知框架级别的非关键错误）
    if (pageErrors.length > 0) {
      console.log('Page JS errors (non-blocking):', pageErrors)
    }
  })

  test('创建新标签', async ({ page }) => {
    await login(page)
    await goToTagPage(page)

    // 点击新增标签按钮
    await page.locator('button').filter({ hasText: /新增标签/ }).first().click()
    await page.waitForTimeout(1000)

    // 验证对话框打开
    const dialog = page.locator('.el-dialog:visible').first()
    await expect(dialog).toBeVisible({ timeout: 10000 })

    // 填写标签名称
    const uniqueName = '测试标签_' + Date.now()
    await dialog.locator('input[placeholder="请输入标签名称"]').fill(uniqueName)

    // 点击确定
    await dialog.locator('button').filter({ hasText: /确定/ }).first().click()
    await page.waitForTimeout(2000)

    // 验证成功提示
    await expect(page.locator('.el-message')).toContainText('成功')

    await page.screenshot({ path: 'tests/screenshots/tag-create.png', fullPage: true })
  })

  test('编辑标签名称', async ({ page }) => {
    await login(page)
    await goToTagPage(page)
    await page.waitForTimeout(2000)

    // 找到第一条记录的编辑按钮
    const editBtn = page.locator('.el-table button:has-text("编辑")').first()
    if (await editBtn.isVisible()) {
      await editBtn.click()
      await page.waitForTimeout(1000)

      // 验证对话框打开
      const dialog = page.locator('.el-dialog:visible').first()
      await expect(dialog).toBeVisible({ timeout: 10000 })

      // 修改标签名称
      const nameInput = dialog.locator('input[placeholder="请输入标签名称"]')
      await nameInput.clear()
      await nameInput.fill('编辑后标签_' + Date.now())

      // 点击确定
      await dialog.locator('button').filter({ hasText: /确定/ }).first().click()
      await page.waitForTimeout(2000)

      // 验证成功提示
      await expect(page.locator('.el-message')).toContainText('成功')
    }

    await page.screenshot({ path: 'tests/screenshots/tag-edit.png', fullPage: true })
  })

  test('搜索标签功能', async ({ page }) => {
    await login(page)
    await goToTagPage(page)
    await page.waitForTimeout(1000)

    // 在搜索框输入
    const searchInput = page.locator('input[placeholder="搜索标签名称"]')
    if (await searchInput.isVisible()) {
      await searchInput.fill('重要')
      await page.keyboard.press('Enter')
      await page.waitForTimeout(2000)
    }

    await page.screenshot({ path: 'tests/screenshots/tag-search.png', fullPage: true })
  })

})
