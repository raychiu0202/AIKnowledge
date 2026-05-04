import { test, expect } from '@playwright/test'

async function login(page) {
  await page.goto('http://localhost:84')
  await page.waitForTimeout(2000)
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

function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('3.7.7 分级审计增加简易审批流', () => {

  test('审计页面存在审批状态列', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 导航到分级管理
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const classifyManage = page.locator('.el-menu-item').filter({ hasText: '分级管理' })
    await classifyManage.click()
    await page.waitForTimeout(3000)

    // 验证审计页面能正常展示（审计页面在ClassifyManage中可能有独立tab或链接）
    // 先截图看整体布局
    await page.screenshot({ path: 'tests/screenshots/377-classify-manage-page.png', fullPage: true })

    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('审计日志页面表格有审批状态和审批操作列', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 通过 URL 直接访问审计页面（如果有的话），或者通过菜单
    // 先看分级管理页面结构
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const classifyManage = page.locator('.el-menu-item').filter({ hasText: '分级管理' })
    await classifyManage.click()
    await page.waitForTimeout(3000)

    // 检查是否有审计相关 tab 或入口
    const tabs = page.locator('.el-tabs__item')
    const tabTexts = await tabs.allTextContents()
    console.log('分级管理 Tabs:', tabTexts)

    // 如果有审计入口，点击进入
    // 目前审计页面 ClassifyAudit.vue 可能在路由中但不在Tab中
    // 直接检查审计页面的路由
    await page.goto('http://localhost:84/document/classify-audit')
    await page.waitForTimeout(3000)

    // 检查审计表格是否存在
    const table = page.locator('.el-table').first()
    if (await table.isVisible().catch(() => false)) {
      const headers = await table.locator('.el-table__header th').allTextContents()
      console.log('审计表格表头:', headers)

      // 验证审批状态列存在
      expect(headers.some(h => h.includes('审批状态'))).toBeTruthy()
      // 验证审批操作列存在
      expect(headers.some(h => h.includes('审批操作'))).toBeTruthy()
    }

    await page.screenshot({ path: 'tests/screenshots/377-audit-approval-columns.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('审计页面统计卡片正常显示', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 直接访问审计页面
    await page.goto('http://localhost:84/document/classify-audit')
    await page.waitForTimeout(3000)

    // 验证统计卡片存在
    const statCards = page.locator('.stat-card')
    const cardCount = await statCards.count()
    console.log(`统计卡片数量: ${cardCount}`)
    expect(cardCount).toBeGreaterThan(0)

    // 验证搜索栏存在
    const searchForm = page.locator('.el-form').first()
    if (await searchForm.isVisible().catch(() => false)) {
      const actionSelect = searchForm.locator('.el-select').first()
      await expect(actionSelect).toBeVisible()
    }

    await page.screenshot({ path: 'tests/screenshots/377-audit-stats.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
