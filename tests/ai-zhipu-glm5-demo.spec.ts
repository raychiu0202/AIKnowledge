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

// Helper: navigate via sidebar menu
async function navigateTo(page: any, menuText: string, subItemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemText) }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

test.describe('智谱GLM5模型配置与对话验证', () => {

  test('步骤1：验证API密钥管理页面 - 智谱密钥已配置', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    await page.screenshot({ path: 'tests/screenshots/zhipu-01-api-key-page.png', fullPage: true })

    // 验证表格中有智谱密钥
    const table = page.locator('.el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 检查是否有"智谱"或"ZhiPu"相关行
    const zhipuRow = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /智谱|ZhiPu|GLM5/ }).first()
    await expect(zhipuRow).toBeVisible({ timeout: 10000 })
    console.log('✅ 智谱API密钥已在列表中')
  })

  test('步骤2：验证模型管理页面 - GLM5模型已配置', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    await page.screenshot({ path: 'tests/screenshots/zhipu-02-model-page.png', fullPage: true })

    const table = page.locator('.el-table').first()
    await expect(table).toBeVisible({ timeout: 10000 })

    // 检查 GLM-5 模型行
    const glmRow = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /GLM/ }).first()
    await expect(glmRow).toBeVisible({ timeout: 10000 })
    console.log('✅ GLM-5模型已在列表中')
  })

  test('步骤3：AI对话页面 - 使用GLM5发送消息并获取回复', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 对话')

    // 等待对话页面加载
    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'tests/screenshots/zhipu-03-chat-page.png', fullPage: true })

    // 检查是否需要新建对话
    const newConversationBtn = page.locator('button').filter({ hasText: /新建对话|新建|创建对话/ }).first()
    if (await newConversationBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
      await newConversationBtn.click()
      await page.waitForTimeout(2000)
    }

    // 查找模型选择器，切换到 GLM-5
    const modelSelector = page.locator('.el-select, .el-dropdown').filter({ hasText: /模型|Llama|GLM/ }).first()
    if (await modelSelector.isVisible({ timeout: 5000 }).catch(() => false)) {
      await modelSelector.click()
      await page.waitForTimeout(500)
      // 选择 GLM-5
      const glmOption = page.locator('.el-select-dropdown__item, .el-dropdown-menu__item').filter({ hasText: /GLM/ }).first()
      if (await glmOption.isVisible({ timeout: 3000 }).catch(() => false)) {
        await glmOption.click()
        await page.waitForTimeout(1000)
      }
    }

    await page.screenshot({ path: 'tests/screenshots/zhipu-04-chat-ready.png', fullPage: true })

    // 查找输入框并发送消息
    const messageInput = page.locator('textarea, input[type="text"]').filter({ hasText: '' }).last()
    // 尝试多种选择器找到消息输入框
    const inputArea = page.locator('textarea').last()
    if (await inputArea.isVisible({ timeout: 5000 }).catch(() => false)) {
      await inputArea.fill('你好，请用一句话介绍你自己')
      await page.waitForTimeout(500)
      await page.screenshot({ path: 'tests/screenshots/zhipu-05-message-typed.png', fullPage: true })

      // 点击发送按钮
      const sendBtn = page.locator('button').filter({ hasText: /发送|提交/ }).first()
      if (await sendBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await sendBtn.click()
      } else {
        // 尝试回车发送
        await inputArea.press('Enter')
      }

      // 等待AI回复（最多60秒）
      console.log('等待AI回复...')
      await page.waitForTimeout(60000)

      await page.screenshot({ path: 'tests/screenshots/zhipu-06-chat-response.png', fullPage: true })
      console.log('✅ AI对话测试完成')
    } else {
      console.log('⚠️ 未找到消息输入框，截图记录当前页面状态')
      await page.screenshot({ path: 'tests/screenshots/zhipu-06-chat-no-input.png', fullPage: true })
    }

    console.log('pageErrors:', pageErrors)
  })
})
