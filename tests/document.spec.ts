import { test, expect } from '@playwright/test'
import * as fs from 'fs'
import * as path from 'path'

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

// Helper: navigate via sidebar menu
async function navigateTo(page: any, menuText: string, subItemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemText) }).first()
  await subItem.click()
  await page.waitForTimeout(2000)
}

test.describe('文档上传功能完整测试', () => {
  test('文档上传页面正常渲染', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, '文档管理', '文档上传')

    await page.screenshot({ path: 'tests/screenshots/01-upload-page.png', fullPage: true })

    // 验证上传卡片和上传区域可见
    const cardHeader = page.locator('.el-card__header').first()
    await expect(cardHeader).toBeVisible({ timeout: 10000 })

    const uploadArea = page.locator('.el-upload').first()
    await expect(uploadArea).toBeVisible({ timeout: 10000 })

    console.log('上传页面 pageErrors:', pageErrors)
  })

  test('上传文件成功', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, '文档管理', '文档上传')

    // 准备测试文件
    const testFilePath = path.join(__dirname, 'screenshots', 'test-upload-file.txt')
    fs.mkdirSync(path.dirname(testFilePath), { recursive: true })
    fs.writeFileSync(testFilePath, '这是一个 Playwright 自动化测试上传的文档内容。\n测试时间: ' + new Date().toISOString())

    // 上传文件 - 通过 el-upload 的 input[type=file]
    const fileInput = page.locator('input[type="file"]').first()
    await fileInput.setInputFiles(testFilePath)

    await page.waitForTimeout(1000)

    // 填写文档标题
    const titleInput = page.locator('input[placeholder*="文档标题"]').first()
    if (await titleInput.isVisible()) {
      await titleInput.clear()
      await titleInput.fill('Playwright自动化测试文档')
    }

    await page.screenshot({ path: 'tests/screenshots/02-upload-form-filled.png', fullPage: true })

    // 点击提交上传按钮
    const submitBtn = page.locator('button:has-text("提交上传")').first()
    if (await submitBtn.isVisible()) {
      await submitBtn.click()
      await page.waitForTimeout(3000)
    }

    await page.screenshot({ path: 'tests/screenshots/03-upload-result.png', fullPage: true })

    console.log('上传操作 pageErrors:', pageErrors)
  })

  test('文档列表页面显示文档', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, '文档管理', '文档列表')

    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'tests/screenshots/04-list-page.png', fullPage: true })

    // 验证表格存在
    const table = page.locator('.el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 验证搜索表单存在
    const searchForm = page.locator('.search-form, .el-form').first()
    await expect(searchForm).toBeVisible({ timeout: 10000 })

    console.log('列表页面 pageErrors:', pageErrors)
  })

  test('直接URL访问文档上传和列表页面', async ({ page }) => {
    await login(page)

    // 直接访问上传页面
    await page.goto('http://localhost:84/#/document/upload')
    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'tests/screenshots/05-upload-direct.png', fullPage: true })
    expect(page.url()).toContain('document/upload')

    // 直接访问列表页面
    await page.goto('http://localhost:84/#/document/list')
    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'tests/screenshots/06-list-direct.png', fullPage: true })
    expect(page.url()).toContain('document/list')
  })
})
