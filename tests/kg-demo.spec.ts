/**
 * 知识图谱完整演示 — 有头模式
 * 演示流程：登录 → 图谱可视化 → 创建节点和关系 → 搜索查询 → 文档详情相关文档
 */
import { test, expect, Page } from '@playwright/test'

const BASE = 'http://localhost:84'
const API = 'http://localhost:48080/admin-api'

let authToken: string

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

  // 获取 token
  const cookies = await page.context().cookies()
  const token = cookies.find(c => c.name === 'token')?.value
  if (token) authToken = token
}

// 辅助：截图并暂停
async function show(page: Page, name: string, pauseMs = 3000) {
  await page.screenshot({ path: `tests/screenshots/demo-${name}.png`, fullPage: false })
  console.log(`📸 ${name} — 暂停 ${pauseMs / 1000}s 供观察`)
  await page.waitForTimeout(pauseMs)
}

test.describe('知识图谱完整演示', () => {

  test('步骤0: 登录系统', async ({ page }) => {
    await login(page)
    await show(page, '00-login-success', 2000)
    expect(page.url()).toContain('localhost')
  })

  test('步骤1: 查看图谱可视化（独立页面）', async ({ page }) => {
    await login(page)

    // 导航到 AI知识库 → 知识图谱
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }

    const kgItem = page.locator('.el-menu-item').filter({ hasText: /知识图谱/ })
    await kgItem.click()
    await page.waitForTimeout(3000)

    await show(page, '01-kg-page-tabs', 3000)

    // 确认图谱 Tab 存在
    const vizTab = page.locator('.el-tabs__item').filter({ hasText: /图谱可视化/ })
    await expect(vizTab).toBeVisible({ timeout: 5000 })

    // 等待 ECharts 渲染
    await page.waitForTimeout(5000)

    // 截图：图谱渲染结果
    const chart = page.locator('.graph-chart')
    if (await chart.isVisible()) {
      const box = await chart.boundingBox()
      console.log(`✅ 图谱容器可见，尺寸: ${box?.width}x${box?.height}`)
    }

    await show(page, '02-graph-visualization', 5000)

    // 查看统计栏
    const statsBar = page.locator('.stats-bar')
    if (await statsBar.isVisible()) {
      const statsText = await statsBar.textContent()
      console.log(`📊 统计栏: ${statsText}`)
    }
  })

  test('步骤2: 通过 API 创建图谱节点和关系', async ({ page }) => {
    await login(page)

    // 用 API 直接创建测试数据，更可靠
    // 先获取 token（通过页面 cookie 或直接登录 API）
    const loginRes = await page.request.post(`${API}/system/auth/login`, {
      headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
      data: { username: 'admin', password: 'admin123' }
    })
    const loginData = await loginRes.json()
    const token = loginData.data?.accessToken
    const headers = { 'Authorization': `Bearer ${token}`, 'tenant-id': '1', 'Content-Type': 'application/json' }

    // 创建 3 个概念节点
    console.log('🔨 创建测试节点...')
    const nodes = [
      { entityType: 'CONCEPT', entityId: 9001, name: '机器学习', properties: '{"conceptType":"technology","frequency":10}' },
      { entityType: 'CONCEPT', entityId: 9002, name: '深度学习', properties: '{"conceptType":"technology","frequency":8}' },
      { entityType: 'CONCEPT', entityId: 9003, name: '自然语言处理', properties: '{"conceptType":"technology","frequency":6}' },
    ]

    for (const node of nodes) {
      const res = await page.request.post(`${API}/graph/node`, { headers, data: node })
      const data = await res.json()
      console.log(`  创建节点「${node.name}」: code=${data.code}`)
    }

    // 创建关系
    console.log('🔗 创建关系...')
    const relations = [
      { fromEntityType: 'CONCEPT', fromEntityId: 9001, toEntityType: 'CONCEPT', toEntityId: 9002, relationType: 'SIMILAR_TO', weight: 0.8 },
      { fromEntityType: 'CONCEPT', fromEntityId: 9001, toEntityType: 'CONCEPT', toEntityId: 9003, relationType: 'SIMILAR_TO', weight: 0.6 },
      { fromEntityType: 'CONCEPT', fromEntityId: 9002, toEntityType: 'CONCEPT', toEntityId: 9003, relationType: 'REFERENCES', weight: 0.7 },
    ]

    for (const rel of relations) {
      const res = await page.request.post(`${API}/graph/relation`, { headers, data: rel })
      const data = await res.json()
      console.log(`  创建关系 ${rel.relationType}: code=${data.code}`)
    }

    await show(page, '03-api-created', 2000)

    // 刷新图谱页面查看新增数据
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }
    const kgItem = page.locator('.el-menu-item').filter({ hasText: /知识图谱/ })
    await kgItem.click()
    await page.waitForTimeout(5000)

    await show(page, '04-graph-with-new-nodes', 5000)
  })

  test('步骤3: 图谱节点管理（Tab2）', async ({ page }) => {
    await login(page)

    // 进入知识图谱页面
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }
    const kgItem = page.locator('.el-menu-item').filter({ hasText: /知识图谱/ })
    await kgItem.click()
    await page.waitForTimeout(3000)

    // 切换到节点管理 Tab
    const nodeTab = page.locator('.el-tabs__item').filter({ hasText: /节点管理/ })
    await nodeTab.click()
    await page.waitForTimeout(2000)

    await show(page, '05-node-management', 4000)

    // 搜索节点
    const searchInput = page.locator('.table-toolbar input[placeholder*="搜索节点"]')
    if (await searchInput.isVisible()) {
      await searchInput.fill('机器学习')
      await page.locator('.table-toolbar button:has-text("搜索")').click()
      await page.waitForTimeout(2000)
      await show(page, '06-search-node', 3000)
    }

    // 清空搜索
    await searchInput.clear()
    await page.locator('.table-toolbar button:has-text("搜索")').click()
    await page.waitForTimeout(1000)
  })

  test('步骤4: 图谱搜索 — 在搜索页查看图谱视图', async ({ page }) => {
    await login(page)

    // 进入智能搜索页
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }
    const searchItem = page.locator('.el-menu-item').filter({ hasText: /智能搜索/ })
    await searchItem.click()
    await page.waitForTimeout(3000)

    // 搜索关键词
    const searchInput = page.locator('input[placeholder*="搜索"]')
    await searchInput.fill('安全')
    await page.locator('button:has-text("搜索")').first().click()
    await page.waitForTimeout(3000)

    await show(page, '07-search-list-view', 3000)

    // 切换到图谱视图
    const graphTab = page.locator('.el-tabs__item, .view-toggle, [class*="tab"]').filter({ hasText: /图谱/ }).first()
    if (await graphTab.isVisible()) {
      await graphTab.click()
      await page.waitForTimeout(5000)
      await show(page, '08-search-graph-view', 5000)
    } else {
      console.log('⚠️ 未找到图谱视图切换按钮')
    }
  })

  test('步骤5: 文档详情 — 相关文档 Tab（核心新功能）', async ({ page }) => {
    await login(page)

    // 进入文档管理
    const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
    if (await aiMenu.isVisible()) {
      await aiMenu.click()
      await page.waitForTimeout(1000)
    }
    const docItem = page.locator('.el-menu-item').filter({ hasText: /文档管理/ })
    await docItem.click()
    await page.waitForTimeout(3000)

    await show(page, '09-document-list', 3000)

    // 点击第一个有标签的文档的「查看」按钮
    const viewBtn = page.locator('tr').filter({ hasText: /Playwright|安全配置/ }).first().locator('button:has-text("查看")')
    if (await viewBtn.isVisible()) {
      await viewBtn.click()
      await page.waitForTimeout(2000)

      await show(page, '10-doc-detail-basic', 3000)

      // 切换到「相关文档」Tab
      const relatedTab = page.locator('.el-tabs__item').filter({ hasText: /相关文档/ })
      if (await relatedTab.isVisible()) {
        await relatedTab.click()
        await page.waitForTimeout(4000) // 等待 API 请求

        await show(page, '11-related-docs-tab', 5000)

        // 检查是否有相关文档
        const table = page.locator('.el-dialog .el-table')
        if (await table.isVisible()) {
          const rows = await table.locator('tbody tr').count()
          console.log(`✅ 找到 ${rows} 个相关文档`)

          // 如果有相关文档，点击第一个的「查看」
          if (rows > 0) {
            const firstViewBtn = table.locator('tbody tr').first().locator('button:has-text("查看")')
            if (await firstViewBtn.isVisible()) {
              console.log('👉 点击查看第一个相关文档...')
              // 不实际点击，避免弹窗嵌套，仅展示
              await show(page, '12-related-doc-ready', 3000)
            }
          }
        } else {
          const empty = page.locator('.el-empty')
          if (await empty.isVisible()) {
            console.log('ℹ️ 该文档暂无图谱关联数据')
          }
        }
      } else {
        console.log('⚠️ 未找到「相关文档」Tab')
      }

      // 关闭弹窗
      await page.locator('.el-dialog button:has-text("关闭")').click()
      await page.waitForTimeout(1000)
    }
  })

  test('步骤6: 查看图谱统计信息', async ({ page }) => {
    await login(page)

    // 获取 token
    const loginRes = await page.request.post(`${API}/system/auth/login`, {
      headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
      data: { username: 'admin', password: 'admin123' }
    })
    const loginData = await loginRes.json()
    const token = loginData.data?.accessToken
    const headers = { 'Authorization': `Bearer ${token}`, 'tenant-id': '1' }

    // 查询统计
    const statsRes = await page.request.get(`${API}/graph/stats`, { headers })
    const statsData = await statsRes.json()
    console.log('\n📊 图谱统计:')
    if (statsData.data) {
      const s = statsData.data
      console.log(`  总节点: ${s.totalNodes}`)
      console.log(`  总关系: ${s.totalEdges}`)
      for (const [type, count] of Object.entries(s.nodeTypeCounts || {})) {
        console.log(`  ${type}: ${count}`)
      }
    }

    // 清理测试数据
    console.log('\n🧹 清理测试数据...')
    await page.request.delete(`${API}/graph/node?entityType=CONCEPT&entityId=9001`, { headers })
    await page.request.delete(`${API}/graph/node?entityType=CONCEPT&entityId=9002`, { headers })
    await page.request.delete(`${API}/graph/node?entityType=CONCEPT&entityId=9003`, { headers })
    console.log('  已清理 3 个测试概念节点')

    await show(page, '13-complete', 2000)
  })

})
