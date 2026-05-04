import { test, expect } from '@playwright/test'

// 登录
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
  await page.waitForTimeout(2000)
}

test.describe('AI 标签推荐功能', () => {
  test('文档列表页正常，上传弹窗可打开', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/#/document/list')
    await page.waitForTimeout(3000)

    // 验证文档列表
    const table = page.locator('.el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 点击上传按钮
    const uploadBtn = page.locator('button').filter({ hasText: /上传文档/ }).first()
    await expect(uploadBtn).toBeVisible()
    await uploadBtn.click()
    await page.waitForTimeout(2000)

    // 验证弹窗出现
    const dialog = page.locator('.el-dialog__header').filter({ hasText: /上传文档/ }).first()
    await expect(dialog).toBeVisible({ timeout: 10000 })

    await page.screenshot({ path: 'tests/screenshots/ai-tag-upload-dialog.png', fullPage: true })
  })
})
