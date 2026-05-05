/**
 * 知识图谱创建演示 — 有头模式
 * 聚焦：登录 → 图谱页面 → 通过API创建节点和关系 → 查看渲染结果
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
  await page.screenshot({ path: `tests/screenshots/create-${name}.png`, fullPage: false })
  console.log(`📸 ${name} — 暂停 ${pauseMs / 1000}s`)
  await page.waitForTimeout(pauseMs)
}

// 辅助：导航到知识图谱页面
async function navigateToGraph(page: Page) {
  const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI/ })
  if (await aiMenu.isVisible()) {
    await aiMenu.click()
    await page.waitForTimeout(1000)
  }
  const kgItem = page.locator('.el-menu-item').filter({ hasText: /知识图谱/ })
  await kgItem.click()
  await page.waitForTimeout(3000)
}

test.describe('知识图谱创建演示', () => {

  test('完整流程: 登录 → 创建节点关系 → 查看图谱', async ({ page }) => {
    // === 步骤1: 登录 ===
    await login(page)
    await show(page, '01-login', 2000)
    console.log('\n✅ 登录成功')

    // === 步骤2: 获取 API Token ===
    const loginRes = await page.request.post(`${API}/system/auth/login`, {
      headers: { 'Content-Type': 'application/json', 'tenant-id': '1' },
      data: { username: 'admin', password: 'admin123' }
    })
    const loginData = await loginRes.json()
    const token = loginData.data?.accessToken
    const headers = {
      'Authorization': `Bearer ${token}`,
      'tenant-id': '1',
      'Content-Type': 'application/json'
    }
    console.log('🔑 获取 Token 成功')

    // === 步骤3: 先导航到图谱页面看看当前状态 ===
    await navigateToGraph(page)

    // 确认图谱 Tab
    const vizTab = page.locator('.el-tabs__item').filter({ hasText: /图谱可视化/ })
    if (await vizTab.isVisible()) {
      await vizTab.click()
      await page.waitForTimeout(3000)
    }

    await show(page, '02-graph-before-create', 4000)
    console.log('\n📊 当前图谱状态（创建前）')

    // === 步骤4: 通过 API 创建知识图谱节点 ===
    console.log('\n🔨 开始创建知识图谱节点...')

    // 创建技术概念节点
    const concepts = [
      { entityType: 'CONCEPT', entityId: 8001, name: '知识图谱', properties: '{"conceptType":"technology","field":"AI","importance":"high"}' },
      { entityType: 'CONCEPT', entityId: 8002, name: '向量数据库', properties: '{"conceptType":"technology","field":"AI","importance":"medium"}' },
      { entityType: 'CONCEPT', entityId: 8003, name: '语义搜索', properties: '{"conceptType":"technology","field":"NLP","importance":"high"}' },
      { entityType: 'CONCEPT', entityId: 8004, name: '文档聚类', properties: '{"conceptType":"technique","field":"ML","importance":"medium"}' },
    ]

    for (const node of concepts) {
      const res = await page.request.post(`${API}/graph/node`, { headers, data: node })
      const data = await res.json()
      console.log(`  ✅ 创建节点「${node.name}」: code=${data.code}, msg=${data.msg || 'OK'}`)
    }

    await show(page, '03-nodes-created', 2000)

    // === 步骤5: 创建节点间的关系 ===
    console.log('\n🔗 创建节点间关系...')

    const relations = [
      { fromEntityType: 'CONCEPT', fromEntityId: 8001, toEntityType: 'CONCEPT', toEntityId: 8002, relationType: 'REFERENCES', weight: 0.9, properties: '{"description":"知识图谱需要向量数据库存储"}' },
      { fromEntityType: 'CONCEPT', fromEntityId: 8001, toEntityType: 'CONCEPT', toEntityId: 8003, relationType: 'SIMILAR_TO', weight: 0.85, properties: '{"description":"知识图谱与语义搜索紧密相关"}' },
      { fromEntityType: 'CONCEPT', fromEntityId: 8002, toEntityType: 'CONCEPT', toEntityId: 8003, relationType: 'REFERENCES', weight: 0.75, properties: '{"description":"向量数据库支撑语义搜索"}' },
      { fromEntityType: 'CONCEPT', fromEntityId: 8003, toEntityType: 'CONCEPT', toEntityId: 8004, relationType: 'REFERENCES', weight: 0.6, properties: '{"description":"语义搜索可辅助文档聚类"}' },
      { fromEntityType: 'CONCEPT', fromEntityId: 8001, toEntityType: 'CONCEPT', toEntityId: 8004, relationType: 'SIMILAR_TO', weight: 0.5, properties: '{"description":"知识图谱可用于文档聚类"}' },
    ]

    for (const rel of relations) {
      const res = await page.request.post(`${API}/graph/relation`, { headers, data: rel })
      const data = await res.json()
      console.log(`  ✅ ${rel.relationType}: 「${concepts.find(c => c.entityId === rel.fromEntityId)?.name}」→「${concepts.find(c => c.entityId === rel.toEntityId)?.name}」 weight=${rel.weight}`)
    }

    await show(page, '04-relations-created', 2000)

    // === 步骤6: 刷新图谱页面查看结果 ===
    console.log('\n🔄 刷新图谱页面查看新创建的数据...')
    await page.reload()
    await page.waitForTimeout(5000)

    // 确认图谱 Tab
    const vizTab2 = page.locator('.el-tabs__item').filter({ hasText: /图谱可视化/ })
    if (await vizTab2.isVisible()) {
      await vizTab2.click()
      await page.waitForTimeout(5000) // 等待 ECharts 渲染
    }

    await show(page, '05-graph-after-create', 6000)
    console.log('✅ 图谱已更新，新节点和关系应可见')

    // 检查统计栏
    const statsBar = page.locator('.stats-bar')
    if (await statsBar.isVisible()) {
      const statsText = await statsBar.textContent()
      console.log(`📊 统计栏: ${statsText}`)
    }

    // === 步骤7: 查看图谱统计 API ===
    const statsRes = await page.request.get(`${API}/graph/stats`, { headers })
    const statsData = await statsRes.json()
    if (statsData.data) {
      const s = statsData.data
      console.log('\n📈 图谱统计:')
      console.log(`  总节点: ${s.totalNodes}`)
      console.log(`  总关系: ${s.totalEdges}`)
      for (const [type, count] of Object.entries(s.nodeTypeCounts || {})) {
        console.log(`  ${type}: ${count}`)
      }
    }

    await show(page, '06-final-result', 3000)
    console.log('\n🎉 知识图谱创建演示完成！')

    // === 清理测试数据 ===
    console.log('\n🧹 清理测试数据...')
    for (const node of concepts) {
      await page.request.delete(`${API}/graph/node?entityType=CONCEPT&entityId=${node.entityId}`, { headers })
    }
    console.log('  已清理 4 个测试节点')
  })

})
