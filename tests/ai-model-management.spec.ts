import { test, expect } from '@playwright/test'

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

async function navigateTo(page: any, menuText: string, subItemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemText) }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

test.describe('AI模型管理功能验证', () => {

  test('1. API密钥列表 - 显示已配置的密钥', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-01-apikey-list.png', fullPage: true })

    const rows = page.locator('.el-table__body-wrapper tr')
    const count = await rows.count()
    console.log(`密钥列表: ${count} 条（含 Ollama + 智谱）`)
    expect(count).toBeGreaterThanOrEqual(2)
  })

  test('2. API密钥 - 新增弹窗（19个平台可选）', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-02-apikey-form.png', fullPage: false })

    // 点击平台下拉
    await dialog.locator('.el-select').first().click()
    await page.waitForTimeout(800)

    const options = page.locator('.el-select-dropdown__item:visible')
    const optCount = await options.count()
    console.log(`平台选项: ${optCount} 个`)
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-03-apikey-platforms.png', fullPage: false })
    expect(optCount).toBeGreaterThanOrEqual(10)

    // 按 ESC 关闭下拉
    await page.keyboard.press('Escape')
    await page.waitForTimeout(300)
    // 关闭弹窗
    await dialog.locator('button').filter({ hasText: /取 消/ }).first().click()
    console.log('✅ API密钥新增弹窗验证通过')
  })

  test('3. 模型列表 - 显示已配置的模型', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-06-model-list.png', fullPage: true })

    const rows = page.locator('.el-table__body-wrapper tr')
    const count = await rows.count()
    console.log(`模型列表: ${count} 条（含 Llama3.2 + GLM-5）`)
    expect(count).toBeGreaterThanOrEqual(2)
  })

  test('4. 模型 - 新增弹窗表单', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-07-model-form.png', fullPage: false })

    // 验证关键表单字段
    await expect(dialog.locator('.el-form-item__label').filter({ hasText: 'API 秘钥' }).first()).toBeVisible()
    await expect(dialog.locator('.el-form-item__label').filter({ hasText: '所属平台' }).first()).toBeVisible()
    await expect(dialog.locator('.el-form-item__label').filter({ hasText: '模型标识' }).first()).toBeVisible()

    await dialog.locator('button').filter({ hasText: /取 消/ }).first().click()
    console.log('✅ 模型新增弹窗验证通过')
  })

  test('5. 聊天角色管理页面', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', '聊天角色管理')
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-08-role-list.png', fullPage: true })
    await expect(page.locator('.el-table').first()).toBeVisible({ timeout: 10000 })
    console.log('✅ 聊天角色管理正常')
  })

  test('6. AI工具管理页面', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 工具管理')
    await page.screenshot({ path: 'tests/screenshots/ai-mgmt-09-tool-list.png', fullPage: true })
    await expect(page.locator('.el-table').first()).toBeVisible({ timeout: 10000 })
    console.log('✅ AI工具管理正常')
  })
})
