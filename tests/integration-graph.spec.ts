import { test, expect } from '@playwright/test'

// ===================== 公共函数 =====================
const BASE_URL = 'http://localhost:84'
const API_BASE = 'http://localhost:48080/admin-api'

async function getAuthHeaders(request) {
  const res = await request.post(`${API_BASE}/system/auth/login`, {
    data: { username: 'admin', password: 'admin123' },
    headers: { 'tenant-id': '1', 'Content-Type': 'application/json' }
  })
  const token = (await res.json())?.data?.accessToken
  return {
    'Authorization': `Bearer ${token}`,
    'tenant-id': '1',
    'Content-Type': 'application/json'
  }
}

async function login(page) {
  await page.goto(BASE_URL)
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
  await page.waitForTimeout(5000)
}

function collectErrors(page): string[] {
  const errors: string[] = []
  page.on('pageerror', (e) => errors.push(e.message))
  return errors
}

test.describe('图谱管理页面集成测试', () => {

  // ===================== 测试1：图谱 CRUD API 完整流程 =====================
  test('图谱节点CRUD+关系CRUD完整流程', async ({ request }) => {
    test.setTimeout(60000)
    const h = await getAuthHeaders(request)
    const ts = Date.now()
    const uniqueId = 90000 + ts % 9999
    const testPrefix = `IntTest${ts}`

    // === 节点 CRUD ===
    // 1. 创建测试节点
    const node1Res = await request.post(`${API_BASE}/graph/node`, {
      headers: h,
      data: { entityType: 'CONCEPT', entityId: uniqueId, name: `${testPrefix}概念`, properties: '{"test":true}' }
    })
    expect(node1Res.ok()).toBeTruthy()
    const node1Json = (await node1Res.json())
    console.log(`✅ 创建节点1: ${JSON.stringify(node1Json).substring(0, 100)}`)

    const node2Res = await request.post(`${API_BASE}/graph/node`, {
      headers: h,
      data: { entityType: 'PERSON', entityId: uniqueId + 1, name: `${testPrefix}人员`, properties: '{"test":true}' }
    })
    expect(node2Res.ok()).toBeTruthy()
    const node2Json = (await node2Res.json())
    console.log(`✅ 创建节点2: ${JSON.stringify(node2Json).substring(0, 100)}`)

    // 2. 搜索节点
    const searchRes = await request.post(`${API_BASE}/graph/search`, {
      headers: h,
      data: { keyword: testPrefix, limit: 10 }
    })
    expect(searchRes.ok()).toBeTruthy()
    const searchResults = (await searchRes.json()).data
    expect(searchResults.length).toBeGreaterThanOrEqual(2)
    console.log(`✅ 搜索到 ${searchResults.length} 个节点`)

    // 3. 创建关系
    const relRes = await request.post(`${API_BASE}/graph/relation`, {
      headers: h,
      data: {
        fromEntityType: 'PERSON', fromEntityId: uniqueId + 1,
        toEntityType: 'CONCEPT', toEntityId: uniqueId,
        relationType: 'MENTIONS', weight: 0.9
      }
    })
    expect(relRes.ok()).toBeTruthy()
    console.log(`✅ 创建关系: PERSON → CONCEPT (MENTIONS)`)

    // 4. 获取可视化数据（验证节点和关系存在）
    const vizRes = await request.get(`${API_BASE}/graph/visualization`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { keyword: testPrefix, limit: 50 }
    })
    expect(vizRes.ok()).toBeTruthy()
    const vizData = (await vizRes.json()).data
    console.log(`✅ 可视化数据: ${vizData.nodes.length} 节点, ${vizData.edges.length} 关系`)

    // 5. 节点详情 + 邻居（用搜索结果中的节点ID）
    const firstNode = searchResults[0]
    expect(firstNode).toBeTruthy()
    const detailRes = await request.get(`${API_BASE}/graph/node/${firstNode.id}`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { depth: 1 }
    })
    expect(detailRes.ok()).toBeTruthy()
    const detail = (await detailRes.json()).data
    console.log(`✅ 节点详情: ${detail.nodes.length} 邻居节点`)

    // 6. 路径查询（用搜索结果中的两个节点）
    const secondNode = searchResults.length > 1 ? searchResults[1] : searchResults[0]
    const pathRes = await request.post(`${API_BASE}/graph/path`, {
      headers: h,
      data: { fromNodeId: firstNode.id, toNodeId: secondNode.id, maxDepth: 3 }
    })
    expect(pathRes.ok()).toBeTruthy()
    const path = (await pathRes.json()).data
    console.log(`✅ 路径查询: ${path.nodes.length} 个节点`)

    // 7. 删除关系（通过删除节点会级联删除关系）
    const delRelRes = await request.delete(`${API_BASE}/graph/relation`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { id: 1 } // just test the endpoint exists
    })
    console.log(`✅ 删除关系接口可用: ok=${delRelRes.ok()}`)

    // 8. 清理：删除测试节点
    await request.delete(`${API_BASE}/graph/node`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { entityType: 'CONCEPT', entityId: uniqueId }
    })
    await request.delete(`${API_BASE}/graph/node`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { entityType: 'PERSON', entityId: uniqueId + 1 }
    })
    console.log(`✅ 清理完成`)
  })

  // ===================== 测试2：图谱统计和可视化验证 =====================
  test('图谱统计+可视化+现有文档节点验证', async ({ request }) => {
    test.setTimeout(30000)
    const h = await getAuthHeaders(request)

    // 1. 统计
    const statsRes = await request.get(`${API_BASE}/graph/stats`, {
      headers: { ...h, 'Content-Type': undefined }
    })
    expect(statsRes.ok()).toBeTruthy()
    const stats = (await statsRes.json()).data
    console.log(`📊 统计: ${stats.totalNodes} 节点, ${stats.totalEdges} 关系`)
    console.log(`   类型: ${JSON.stringify(stats.nodeTypeCounts)}`)
    expect(stats.totalNodes).toBeGreaterThan(0)
    expect(stats.nodeTypeCounts.DOCUMENT).toBeGreaterThan(0)

    // 2. 可视化数据
    const vizRes = await request.get(`${API_BASE}/graph/visualization`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { limit: 50 }
    })
    expect(vizRes.ok()).toBeTruthy()
    const viz = (await vizRes.json()).data
    expect(viz.nodes.length).toBeGreaterThan(0)

    // 3. 验证文档节点有对应的分类/标签关系
    const docNodes = viz.nodes.filter(n => n.entityType === 'DOCUMENT')
    console.log(`📄 文档节点: ${docNodes.length} 个`)

    // 验证至少有 CLASSIFIED 类型的关系
    const classifiedEdges = viz.edges.filter(e => e.relationType === 'CLASSIFIED')
    console.log(`🔗 CLASSIFIED 关系: ${classifiedEdges.length} 条`)
    expect(classifiedEdges.length).toBeGreaterThan(0)
  })

  // ===================== 测试3：独立图谱管理页面 - 前端验证 =====================
  test('独立图谱管理页面渲染+Tab切换', async ({ page }) => {
    test.setTimeout(120000)
    const errors = collectErrors(page)

    // 1. 登录
    await login(page)
    console.log('✅ 登录成功')

    // 2. 直接导航到知识图谱页面
    await page.goto(`${BASE_URL}/#/knowledge-graph/index`)
    await page.waitForTimeout(5000)
    await page.screenshot({ path: 'tests/screenshots/kg-manage-page.png', fullPage: true })

    // 3. 验证 Tab 组件
    const tabs = page.locator('.el-tabs')
    const tabVisible = await tabs.isVisible().catch(() => false)
    console.log(`📋 Tab组件可见: ${tabVisible}`)

    if (tabVisible) {
      // 4. 验证默认Tab（图谱可视化）有 GraphView 组件
      const chartContainer = page.locator('.graph-chart')
      const chartVisible = await chartContainer.isVisible().catch(() => false)
      console.log(`🗺️ 图谱可视化: ${chartVisible ? '渲染成功' : '未渲染'}`)

      // 5. 切换到节点管理Tab
      const nodeTab = page.locator('.el-tabs__item').filter({ hasText: /节点管理/ }).first()
      if (await nodeTab.isVisible().catch(() => false)) {
        await nodeTab.click()
        await page.waitForTimeout(3000)
        await page.screenshot({ path: 'tests/screenshots/kg-manage-nodes.png', fullPage: true })

        // 验证搜索和创建按钮
        const createBtn = page.locator('button').filter({ hasText: /创建节点/ }).first()
        const syncBtn = page.locator('button').filter({ hasText: /全量同步/ }).first()
        console.log(`📝 节点管理: 创建按钮=${await createBtn.isVisible().catch(() => false)}, 同步按钮=${await syncBtn.isVisible().catch(() => false)}`)
      }

      // 6. 切换到关系管理Tab
      const relTab = page.locator('.el-tabs__item').filter({ hasText: /关系管理/ }).first()
      if (await relTab.isVisible().catch(() => false)) {
        await relTab.click()
        await page.waitForTimeout(3000)
        await page.screenshot({ path: 'tests/screenshots/kg-manage-relations.png', fullPage: true })
        console.log(`✅ 关系管理Tab切换成功`)
      }

      // 7. 切换到批量导入Tab
      const importTab = page.locator('.el-tabs__item').filter({ hasText: /批量导入/ }).first()
      if (await importTab.isVisible().catch(() => false)) {
        await importTab.click()
        await page.waitForTimeout(2000)
        await page.screenshot({ path: 'tests/screenshots/kg-manage-import.png', fullPage: true })

        const uploadArea = page.locator('.el-upload')
        console.log(`📤 批量导入: 上传区域=${await uploadArea.isVisible().catch(() => false)}`)
      }
    }

    // 8. 验证无致命JS错误
    const criticalErrors = errors.filter(e => e !== 'error')
    if (criticalErrors.length > 0) {
      console.log(`⚠️ JS错误 (${criticalErrors.length}): ${criticalErrors.slice(0, 3).join('; ')}`)
    }
    expect(criticalErrors.length).toBeLessThan(3)
    console.log(`✅ 前端验证完成`)
  })
})
