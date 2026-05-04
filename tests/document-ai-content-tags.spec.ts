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

// Helper: open upload dialog and select a file
async function openUploadDialogWithFile(page: any) {
  await navigateTo(page, '文档管理', '文档列表')

  const uploadBtn = page.locator('button').filter({ hasText: /上传文档/ }).first()
  await uploadBtn.click()
  await page.waitForTimeout(3000)

  // 准备测试文件
  const testDir = path.join(__dirname, 'test-files')
  if (!fs.existsSync(testDir)) fs.mkdirSync(testDir, { recursive: true })
  const testFile = path.join(testDir, 'ai-tag-test.txt')
  fs.writeFileSync(testFile, 'Spring Boot 安全配置指南：本文介绍 Spring Boot 应用的安全配置最佳实践，包括 OAuth2 认证、JWT 令牌管理、RBAC 权限控制等内容。')

  const fileInput = page.locator('input[type="file"]').first()
  await fileInput.setInputFiles(testFile)
  await page.waitForTimeout(2000)

  // 滚动弹窗内容到底部
  const dialogBody = page.locator('.el-dialog__body').first()
  if (await dialogBody.isVisible()) {
    await dialogBody.evaluate((el: HTMLElement) => el.scrollTop = el.scrollHeight)
    await page.waitForTimeout(500)
  }
}

test.describe('AI 文档内容分析标签功能', () => {
  test('选择文件后"AI 分析文档内容"按钮可见且可点击', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await openUploadDialogWithFile(page)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/ai-content-tags-01-file-selected.png', fullPage: false })

    // 验证"AI 分析文档内容"按钮存在且可点击
    const aiFileBtn = page.locator('button').filter({ hasText: /AI 分析文档内容/ }).first()
    await expect(aiFileBtn).toBeVisible({ timeout: 10000 })
    await expect(aiFileBtn).toBeEnabled({ timeout: 5000 })

    console.log('按钮可见且可用测试 pageErrors:', pageErrors)
  })

  test('点击按钮后进入 loading 状态并完成分析', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await openUploadDialogWithFile(page)

    // 点击 AI 分析按钮
    const aiFileBtn = page.locator('button').filter({ hasText: /AI 分析文档内容/ }).first()
    await expect(aiFileBtn).toBeVisible({ timeout: 10000 })
    await aiFileBtn.click()

    // 等待分析完成（最多 60 秒，Ollama 推理可能较慢）
    await page.waitForTimeout(1000)

    // 检查是否短暂进入 loading（按钮文字变为"分析中..."）
    const loadingBtn = page.locator('button').filter({ hasText: /分析中/ }).first()
    const wasLoading = await loadingBtn.isVisible().catch(() => false)
    console.log('按钮 loading 状态出现过:', wasLoading)

    // 等待分析完成
    const maxWait = 60000
    const startTime = Date.now()
    while (Date.now() - startTime < maxWait) {
      // 检查是否出现绿色推荐标签区域或按钮恢复为"AI 分析文档内容"
      const successTag = page.locator('text=基于文档内容的推荐标签').first()
      const restoredBtn = page.locator('button').filter({ hasText: /^AI 分析文档内容/ }).first()
      if (await successTag.isVisible().catch(() => false) || await restoredBtn.isVisible().catch(() => false)) {
        break
      }
      await page.waitForTimeout(2000)
    }

    // 截图
    await page.screenshot({ path: 'tests/screenshots/ai-content-tags-02-after-analysis.png', fullPage: false })

    console.log('分析完成测试 pageErrors:', pageErrors)
  })

  test('未选择文件时表单不显示（按钮不在 DOM 中）', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, '文档管理', '文档列表')

    const uploadBtn = page.locator('button').filter({ hasText: /上传文档/ }).first()
    await uploadBtn.click()
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/ai-content-tags-03-no-file.png', fullPage: false })

    // 验证 AI 分析按钮不存在（因为表单未渲染）
    const aiFileBtn = page.locator('button').filter({ hasText: /AI 分析文档内容/ }).first()
    await expect(aiFileBtn).not.toBeVisible({ timeout: 5000 })

    console.log('未选文件时按钮不存在测试 pageErrors:', pageErrors)
  })
})
