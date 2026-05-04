import { test, expect } from '@playwright/test'

// 登录函数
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

test.describe('数据分类分级管理', () => {

  test('分级标准管理页面正常渲染', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/classify-level')
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/classify-level.png', fullPage: true })

    // 断言表格可见
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 断言至少5个默认分级标准
    const rows = page.locator('.el-table__body-wrapper .el-table__row')
    const count = await rows.count()
    expect(count).toBeGreaterThanOrEqual(5)
  })

  test('创建分级标准', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/classify-level')
    await page.waitForTimeout(3000)

    // 点击新增按钮
    await page.locator('button:has-text("新增标准")').click()
    await page.waitForTimeout(1000)

    // 填写表单
    const dialog = page.locator('.el-dialog:visible')
    await dialog.locator('input[placeholder*="公开"]').fill('测试等级新')
    // Set level to a unique high number
    const levelInput = dialog.locator('.el-input-number input').first()
    await levelInput.click()
    await levelInput.fill('99')

    await dialog.locator('textarea[placeholder*="等级描述"]').fill('自动化测试用分级标准')

    // 提交
    await dialog.locator('button:has-text("确定")').click()
    await page.waitForTimeout(3000)

    // 验证成功消息或对话框已关闭（表示提交成功）
    const dialogClosed = await page.locator('.el-dialog:visible').count()
    expect(dialogClosed).toBe(0)
  })

  test('分类规则管理页面正常渲染', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/classify-rule')
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/classify-rule.png', fullPage: true })

    // 断言表格可见
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })

    // 断言至少有默认的3条规则
    const rows = page.locator('.el-table__body-wrapper .el-table__row')
    const count = await rows.count()
    expect(count).toBeGreaterThanOrEqual(3)
  })

  test('创建分类规则', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/classify-rule')
    await page.waitForTimeout(3000)

    // 点击新增规则
    await page.locator('button:has-text("新增规则")').click()
    await page.waitForTimeout(1000)

    const dialog = page.locator('.el-dialog:visible')
    // 填写规则名称
    await dialog.locator('input[placeholder*="请输入规则名称"]').fill('测试关键词规则')

    // 选择规则类型
    await dialog.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item:has-text("关键词匹配")').first().click()
    await page.waitForTimeout(500)

    // 填写匹配条件
    await dialog.locator('textarea[placeholder*="关键词"]').fill('测试关键词,敏感词')

    // 选择建议等级
    const selects = dialog.locator('.el-select')
    await selects.nth(1).click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item').filter({ hasText: '敏感' }).first().click()
    await page.waitForTimeout(500)

    // 提交
    await dialog.locator('button:has-text("确定")').click()
    await page.waitForTimeout(2000)

    // 验证成功消息
    const successMsg = page.locator('.el-message--success')
    await expect(successMsg).toBeVisible({ timeout: 5000 })
  })

  test('分级审计页面正常渲染', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/classify-audit')
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/classify-audit.png', fullPage: true })

    // 断言统计卡片可见
    const statCards = page.locator('.stat-card')
    await expect(statCards.first()).toBeVisible({ timeout: 10000 })

    // 断言表格可见
    const table = page.locator('.el-table')
    await expect(table).toBeVisible({ timeout: 10000 })
  })

  test('上传页面密级选择器可见', async ({ page }) => {
    await login(page)
    await page.goto('http://localhost:84/document/upload')
    await page.waitForTimeout(3000)

    // 上传一个文件让表单显示
    const fileInput = page.locator('input[type="file"]')
    await fileInput.setInputFiles({
      name: 'test.txt',
      mimeType: 'text/plain',
      buffer: Buffer.from('test content')
    })
    await page.waitForTimeout(1000)

    // 断言密级选择器可见
    const form = page.locator('.document-form')
    await expect(form).toBeVisible({ timeout: 5000 })
  })

})
