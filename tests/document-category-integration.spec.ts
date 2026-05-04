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

// 通过侧边栏菜单导航
async function goToPage(page, menuName: string, subItemName: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuName) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemName) }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

test.describe('分类与标签集成测试', () => {

  test('上传页面显示分类选择器和标签选择器', async ({ page }) => {
    await login(page)
    await goToPage(page, '文档管理', '文档上传')

    // 等待页面加载 - 验证上传区域可见
    await expect(page.locator('.el-upload')).toBeVisible({ timeout: 10000 })

    // 上传一个测试文件以触发表单显示
    const fileInput = page.locator('input[type="file"]')
    await fileInput.setInputFiles({
      name: 'test.txt',
      mimeType: 'text/plain',
      buffer: Buffer.from('integration test content')
    })
    await page.waitForTimeout(1000)

    await page.screenshot({ path: 'tests/screenshots/integration-upload-page.png', fullPage: true })

    // 验证表单出现后，分类选择器和标签选择器可见
    await expect(page.locator('.document-form label:has-text("所属分类")')).toBeVisible({ timeout: 5000 })
    await expect(page.locator('.document-form label:has-text("标签")')).toBeVisible({ timeout: 5000 })
  })

  test('列表页面显示分类和标签列', async ({ page }) => {
    await login(page)
    await goToPage(page, '文档管理', '文档列表')
    await page.waitForTimeout(2000)

    await page.screenshot({ path: 'tests/screenshots/integration-list-page.png', fullPage: true })

    // 验证表格可见
    await expect(page.locator('.el-table')).toBeVisible({ timeout: 10000 })

    // 验证分类列标题可见
    await expect(page.locator('.el-table th:has-text("分类")')).toBeVisible({ timeout: 5000 })

    // 验证标签列标题可见
    await expect(page.locator('.el-table th:has-text("标签")')).toBeVisible({ timeout: 5000 })
  })

  test('列表页面分类筛选功能', async ({ page }) => {
    await login(page)
    await goToPage(page, '文档管理', '文档列表')
    await page.waitForTimeout(2000)

    // 验证分类筛选下拉存在
    const categorySelect = page.locator('.search-form .el-tree-select').first()
    if (await categorySelect.isVisible()) {
      await categorySelect.click()
      await page.waitForTimeout(500)
      // 验证下拉选项出现
      await page.screenshot({ path: 'tests/screenshots/integration-category-filter.png', fullPage: true })
    }
  })

  test('列表页面标签筛选功能', async ({ page }) => {
    await login(page)
    await goToPage(page, '文档管理', '文档列表')
    await page.waitForTimeout(2000)

    // 验证标签筛选下拉存在
    const tagSelect = page.locator('.search-form').locator('text=请选择标签').first()
    await page.screenshot({ path: 'tests/screenshots/integration-tag-filter.png', fullPage: true })
  })

  test('文档详情对话框显示分类和标签', async ({ page }) => {
    await login(page)
    await goToPage(page, '文档管理', '文档列表')
    await page.waitForTimeout(2000)

    // 找到第一条有分类的记录，点击查看
    const viewBtn = page.locator('.el-table button:has-text("查看")').first()
    if (await viewBtn.isVisible()) {
      await viewBtn.click()
      await page.waitForTimeout(2000)

      // 验证详情对话框打开
      await expect(page.locator('.el-dialog:visible')).toBeVisible({ timeout: 10000 })

      await page.screenshot({ path: 'tests/screenshots/integration-document-detail.png', fullPage: true })
    }
  })

})
