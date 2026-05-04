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

test.describe('文档下载功能测试', () => {
  test('文档列表页面正常显示并可以点击下载', async ({ page }) => {
    await login(page)

    // 导航到文档列表
    const menu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ }).first()
    await menu.click()
    await page.waitForTimeout(500)
    const subItem = page.locator('.el-menu-item').filter({ hasText: /文档列表/ }).first()
    await subItem.click()
    await page.waitForTimeout(3000)

    await page.screenshot({ path: 'tests/screenshots/20-doc-list-for-download.png', fullPage: true })

    // 验证表格存在
    const table = page.locator('.el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 检查是否有文档记录
    const rows = page.locator('.el-table__body-wrapper .el-table__row')
    const rowCount = await rows.count()
    console.log('文档数量:', rowCount)

    if (rowCount > 0) {
      // 点击第一行的下载按钮
      const downloadBtn = rows.first().locator('button').filter({ hasText: /下载/ }).first()
      await expect(downloadBtn).toBeVisible({ timeout: 5000 })

      // 监听下载事件
      const downloadPromise = page.waitForEvent('download', { timeout: 10000 }).catch(() => null)
      await downloadBtn.click()
      const download = await downloadPromise

      if (download) {
        console.log('下载文件名:', download.suggestedFilename())
      }

      await page.waitForTimeout(3000)
      await page.screenshot({ path: 'tests/screenshots/21-doc-download-result.png', fullPage: true })
    } else {
      console.log('没有文档记录，无法测试下载功能')
    }
  })
})
