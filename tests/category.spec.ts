import { test, expect } from '@playwright/test'

// Helper: login to the system
async function login(page: any) {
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

// Helper: navigate to category page via sidebar menu
async function goToCategoryPage(page: any) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: /文档分类/ }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

test.describe('文档分类管理功能测试', () => {

  test('分类管理页面正常渲染，无白屏', async ({ page }) => {
    await login(page)
    await goToCategoryPage(page)

    await page.screenshot({ path: 'tests/screenshots/10-category-page.png', fullPage: true })

    // 验证"文档分类管理"标题可见
    const cardHeader = page.locator('.el-card__header').first()
    await expect(cardHeader).toBeVisible({ timeout: 15000 })

    // 验证"新增分类"按钮可见
    const addBtn = page.locator('button').filter({ hasText: /新增分类/ }).first()
    await expect(addBtn).toBeVisible({ timeout: 15000 })

    // 验证树形组件可见
    const tree = page.locator('.el-tree').first()
    await expect(tree).toBeVisible({ timeout: 15000 })
  })

  test('分类树形数据正确展示', async ({ page }) => {
    await login(page)
    await goToCategoryPage(page)

    // 验证树形节点存在（至少有默认分类和之前创建的分类）
    const treeNodes = page.locator('.el-tree-node')
    const nodeCount = await treeNodes.count()
    console.log('树形节点数量:', nodeCount)
    expect(nodeCount).toBeGreaterThanOrEqual(1)

    await page.screenshot({ path: 'tests/screenshots/11-category-tree-data.png', fullPage: true })
  })

  test('创建新分类', async ({ page }) => {
    await login(page)
    await goToCategoryPage(page)
    await page.waitForTimeout(2000)

    const uniqueName = '测试分类_' + Date.now()

    // 点击新增分类按钮
    const addBtn = page.locator('button').filter({ hasText: /新增分类/ }).first()
    await addBtn.click()
    await page.waitForTimeout(1000)

    // 验证对话框出现
    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 10000 })

    // 填写分类名称
    const nameInput = dialog.locator('input[placeholder*="分类名称"]').first()
    await nameInput.fill(uniqueName)

    // 填写描述
    const descTextarea = dialog.locator('textarea[placeholder*="描述"]').first()
    await descTextarea.fill('Playwright自动化测试创建的分类')

    await page.screenshot({ path: 'tests/screenshots/12-category-create-form.png', fullPage: true })

    // 点击确定按钮
    const confirmBtn = dialog.locator('button').filter({ hasText: /确定/ }).first()
    await confirmBtn.click()
    await page.waitForTimeout(3000)

    // 验证对话框已关闭（说明操作成功）
    await expect(dialog).not.toBeVisible({ timeout: 5000 })

    await page.screenshot({ path: 'tests/screenshots/13-category-create-result.png', fullPage: true })
  })

  test('编辑分类名称', async ({ page }) => {
    await login(page)
    await goToCategoryPage(page)
    await page.waitForTimeout(2000)

    // 悬停到第一个树节点以显示操作按钮
    const firstNode = page.locator('.el-tree-node').first()
    await firstNode.hover()
    await page.waitForTimeout(500)

    // 点击编辑按钮
    const editBtn = firstNode.locator('button').filter({ hasText: /编辑/ }).first()
    await expect(editBtn).toBeVisible({ timeout: 5000 })
    await editBtn.click()
    await page.waitForTimeout(1000)

    // 验证对话框出现
    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 10000 })

    // 修改分类名称
    const nameInput = dialog.locator('input[placeholder*="分类名称"]').first()
    await nameInput.clear()
    await nameInput.fill('编辑后_' + Date.now())

    await page.screenshot({ path: 'tests/screenshots/14-category-edit-form.png', fullPage: true })

    // 点击确定
    const confirmBtn = dialog.locator('button').filter({ hasText: /确定/ }).first()
    await confirmBtn.click()
    await page.waitForTimeout(3000)

    // 验证对话框已关闭（说明操作成功）
    await expect(dialog).not.toBeVisible({ timeout: 5000 })

    await page.screenshot({ path: 'tests/screenshots/15-category-edit-result.png', fullPage: true })
  })

})
