/**
 * 知识图谱真实使用演示 — 有头模式
 * 展示知识图谱如何隐式为用户提供价值：浏览文档 → 自动推荐相关文档
 */
import { test, expect, Page } from '@playwright/test'

const BASE = 'http://localhost:84'
const API = 'http://localhost:48080/admin-api'

// 辅助：登录
async function login(page: Page) {
  await page.goto(BASE)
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
  await page.locator('button').filter({ hasText: /登录/ }).first().click()
  await page.waitForSelector('.el-menu', { timeout: 15000 })
  await page.waitForTimeout(3000)
}

// 辅助：截图
async function show(page: Page, name: string, pauseMs = 3000) {
  await page.screenshot({ path: `tests/screenshots/real-${name}.png`, fullPage: false })
  console.log(`📸 ${name}`)
  await page.waitForTimeout(pauseMs)
}

// 辅助：导航到指定菜单
async function navigateTo(page: Page, menuName: string, itemName: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuName) })
  if (await menu.isVisible()) {
    await menu.click()
    await page.waitForTimeout(1000)
  }
  const item = page.locator('.el-menu-item').filter({ hasText: new RegExp(itemName) })
  await item.click()
  await page.waitForTimeout(3000)
}

test.describe('知识图谱真实使用演示', () => {

  test('完整流程: 浏览文档 → 查看相关文档推荐', async ({ page }) => {
    // === 步骤1: 登录 ===
    await login(page)
    await show(page, '01-login', 2000)
    console.log('\n✅ 登录成功')

    // === 步骤2: 进入文档管理 ===
    await navigateTo(page, 'AI', '文档管理')
    await show(page, '02-document-list', 3000)
    console.log('📄 文档列表页面')

    // === 步骤3: 找一个有相关文档的文档，点击「查看」===
    // 先通过 API 确认哪些文档有相关文档
    const loginRes = await page.request.post(`${API}/system/auth/login`, {
      headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
      data: { username: 'admin', password: 'admin123' }
    })
    const token = (await loginRes.json()).data?.accessToken

    // 找有相关文档的 docId
    let bestDocId = 1
    let bestCount = 0
    for (const id of [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]) {
      const res = await page.request.get(`${API}/graph/related-documents?docId=${id}&limit=10`, {
        headers: { 'Authorization': `Bearer ${token}`, 'tenant-id': '1' }
      })
      const data = await res.json()
      const count = (data.data || []).length
      if (count > bestCount) {
        bestCount = count
        bestDocId = id
      }
    }
    console.log(`\n🔍 文档ID=${bestDocId} 拥有最多相关文档 (${bestCount}个)`)

    // 在列表中找到该文档并点击查看
    // 先尝试直接通过行内容找到文档
    const docRow = page.locator('table tbody tr').filter({ hasText: /安全配置|Playwright/ }).first()
    if (await docRow.isVisible()) {
      const viewBtn = docRow.locator('button').filter({ hasText: /查看/ }).first()
      if (await viewBtn.isVisible()) {
        await viewBtn.click()
      }
    } else {
      // 如果找不到，点击第一行的查看按钮
      const firstViewBtn = page.locator('table tbody tr').first().locator('button').filter({ hasText: /查看/ }).first()
      await firstViewBtn.click()
    }

    await page.waitForTimeout(2000)
    await show(page, '03-doc-detail-basic', 3000)
    console.log('📋 文档详情 — 基本信息Tab')

    // === 步骤4: 切换到「相关文档」Tab ===
    const relatedTab = page.locator('.el-tabs__item').filter({ hasText: /相关文档/ })
    if (await relatedTab.isVisible()) {
      console.log('\n👉 切换到「相关文档」Tab...')
      await relatedTab.click()
      await page.waitForTimeout(4000) // 等待 API 请求返回

      await show(page, '04-related-docs-tab', 5000)

      // 检查相关文档表格
      const dialogTable = page.locator('.el-dialog .el-table, .el-drawer .el-table')
      if (await dialogTable.isVisible()) {
        const rows = await dialogTable.locator('tbody tr').count()
        console.log(`✅ 找到 ${rows} 个相关文档（基于知识图谱关系自动推荐）`)

        // 打印相关文档信息
        for (let i = 0; i < Math.min(rows, 5); i++) {
          const row = dialogTable.locator('tbody tr').nth(i)
          const text = await row.textContent()
          console.log(`  ${i + 1}. ${text?.trim()}`)
        }
      } else {
        // 可能是空状态
        const empty = page.locator('.el-empty')
        if (await empty.isVisible()) {
          console.log('ℹ️ 该文档暂无图谱关联数据')
        }
      }

      await show(page, '05-related-docs-result', 3000)
    } else {
      console.log('⚠️ 未找到「相关文档」Tab')
    }

    // === 步骤5: 关闭弹窗，回到文档列表 ===
    const closeBtn = page.locator('.el-dialog__headerbtn, button').filter({ hasText: /关闭/ }).first()
    if (await closeBtn.isVisible()) {
      await closeBtn.click()
      await page.waitForTimeout(1000)
    }

    // === 步骤6: 导航到知识图谱页面，展示底层关系 ===
    console.log('\n🌐 展示知识图谱底层关系网络...')
    await navigateTo(page, 'AI', '知识图谱')
    await page.waitForTimeout(3000)

    // 确认图谱可视化 Tab
    const vizTab = page.locator('.el-tabs__item').filter({ hasText: /图谱可视化/ })
    if (await vizTab.isVisible()) {
      await vizTab.click()
      await page.waitForTimeout(5000)
    }

    await show(page, '06-graph-visualization', 6000)
    console.log('✅ 知识图谱力导向图 — 这些关系支撑了上面的相关文档推荐')

    // 统计信息
    const statsBar = page.locator('.stats-bar')
    if (await statsBar.isVisible()) {
      const statsText = await statsBar.textContent()
      console.log(`📊 ${statsText}`)
    }

    await show(page, '07-complete', 2000)
    console.log('\n🎉 演示完成！知识图谱的价值：用户无需直接操作图谱，系统自动利用图谱关系推荐相关文档。')
  })

})
