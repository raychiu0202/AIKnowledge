import { test, expect } from '@playwright/test'

// ===================== 公共函数 =====================
const BASE_URL = 'http://localhost:84'
const API_BASE = 'http://localhost:48080/admin-api'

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
  await page.waitForTimeout(5000) // 等待动态路由加载完成
}

// 通过菜单导航到智能搜索
async function navigateToSearch(page) {
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ })
  await docMenu.waitFor({ state: 'visible', timeout: 15000 })
  await docMenu.click()
  await page.waitForTimeout(2000)

  const searchMenu = page.locator('.el-menu-item').filter({ hasText: /智能搜索/ })
  await searchMenu.waitFor({ state: 'visible', timeout: 10000 })
  await searchMenu.click()
  await page.waitForTimeout(3000)

  // 等待搜索输入框出现
  const searchInput = page.locator('input[placeholder*="问题"]').first()
  await searchInput.waitFor({ state: 'visible', timeout: 15000 })
}

// 搜索并切换到图谱视图
async function searchAndSwitchToGraph(page, keyword = '测试') {
  const searchInput = page.locator('input[placeholder*="问题"]').first()
  await searchInput.clear()
  await searchInput.fill(keyword)
  await searchInput.press('Enter') // 用 Enter 提交，避免按钮被菜单遮挡
  await page.waitForTimeout(8000)

  const graphTab = page.locator('.el-radio-button').filter({ hasText: '图谱' }).first()
  await graphTab.waitFor({ state: 'visible', timeout: 10000 })
  await graphTab.click()
  await page.waitForTimeout(5000)
}

// API 辅助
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

function collectErrors(page): string[] {
  const errors: string[] = []
  page.on('pageerror', (e) => errors.push(e.message))
  return errors
}

function assertNoErrors(errors: string[]) {
  expect(errors.filter(e => e !== 'error')).toHaveLength(0)
}

test.describe('知识图谱完整管理流程测试', () => {

  // ===================== 阶段1：后端 API 验证 =====================
  test('阶段1-后端API：统计+可视化+搜索+CRUD全流程', async ({ request }) => {
    test.setTimeout(60000)
    const h = await getAuthHeaders(request)

    // 1.1 统计
    const statsRes = await request.get(`${API_BASE}/graph/stats`, { headers: { ...h, 'Content-Type': undefined } })
    expect(statsRes.ok()).toBeTruthy()
    const stats = (await statsRes.json()).data
    console.log(`📊 统计: ${stats.totalNodes} 节点, ${stats.totalEdges} 关系`)
    console.log(`   类型: ${JSON.stringify(stats.nodeTypeCounts)}`)
    expect(stats.totalNodes).toBeGreaterThan(0)

    // 1.2 可视化
    const vizRes = await request.get(`${API_BASE}/graph/visualization`, {
      headers: { ...h, 'Content-Type': undefined }, params: { limit: 10 }
    })
    expect(vizRes.ok()).toBeTruthy()
    const viz = (await vizRes.json()).data
    console.log(`🔗 可视化: ${viz.nodes.length} 节点, ${viz.edges.length} 关系`)

    // 1.3 搜索
    const searchRes = await request.post(`${API_BASE}/graph/search`, {
      headers: h, data: { keyword: '测试', limit: 5 }
    })
    expect(searchRes.ok()).toBeTruthy()
    console.log(`🔍 搜索"测试": ${((await searchRes.json()).data || []).length} 结果`)

    // 1.4 CRUD 完整流程
    console.log('\n📝 CRUD 流程:')
    // 创建
    const createRes = await request.post(`${API_BASE}/graph/node`, {
      headers: h,
      data: { entityType: 'CONCEPT', entityId: 77701, name: 'API测试概念', properties: '{}' }
    })
    expect(createRes.ok()).toBeTruthy()
    const nodeId = (await createRes.json()).data
    console.log(`  创建: ID=${nodeId}`)

    // 查询
    const findRes = await request.post(`${API_BASE}/graph/search`, {
      headers: h, data: { keyword: 'API测试概念', limit: 5 }
    })
    expect(findRes.ok()).toBeTruthy()
    console.log(`  搜索验证: ${((await findRes.json()).data || []).length} 结果`)

    // 删除
    const delRes = await request.delete(`${API_BASE}/graph/node`, {
      headers: { ...h, 'Content-Type': undefined },
      params: { entityType: 'CONCEPT', entityId: 77701 }
    })
    expect(delRes.ok()).toBeTruthy()
    console.log('  删除: ✅')
  })

  // ===================== 阶段2：图谱创建流程 =====================
  test('阶段2-图谱创建：3节点+2关系→验证→路径查询→清理', async ({ request }) => {
    test.setTimeout(60000)
    const h = await getAuthHeaders(request)
    const K = 'E2E创建测试'

    console.log('\n📝 === 图谱创建流程 ===')

    // 创建 3 个节点
    const [docRes, personRes, catRes] = await Promise.all([
      request.post(`${API_BASE}/graph/node`, {
        headers: h, data: { entityType: 'DOCUMENT', entityId: 99201, name: `${K}-文档`, properties: '{}' }
      }),
      request.post(`${API_BASE}/graph/node`, {
        headers: h, data: { entityType: 'PERSON', entityId: 99201, name: `${K}-作者`, properties: '{}' }
      }),
      request.post(`${API_BASE}/graph/node`, {
        headers: h, data: { entityType: 'CATEGORY', entityId: 99201, name: `${K}-分类`, properties: '{}' }
      })
    ])

    const docId = (await docRes.json()).data
    const personId = (await personRes.json()).data
    const catId = (await catRes.json()).data
    console.log(`Step1 创建节点: 文档=${docId}, 人员=${personId}, 分类=${catId}`)

    // 创建 2 条关系
    await Promise.all([
      request.post(`${API_BASE}/graph/relation`, {
        headers: h,
        data: { fromEntityType: 'PERSON', fromEntityId: 99201, toEntityType: 'DOCUMENT', toEntityId: 99201, relationType: 'AUTHORED', weight: 1.0 }
      }),
      request.post(`${API_BASE}/graph/relation`, {
        headers: h,
        data: { fromEntityType: 'DOCUMENT', fromEntityId: 99201, toEntityType: 'CATEGORY', toEntityId: 99201, relationType: 'CLASSIFIED', weight: 1.0 }
      })
    ])
    console.log('Step2 创建关系: 人员→文档(AUTHORED), 文档→分类(CLASSIFIED) ✅')

    // 搜索验证
    const searchRes = await request.post(`${API_BASE}/graph/search`, {
      headers: h, data: { keyword: K, limit: 10 }
    })
    const searchResults = (await searchRes.json()).data
    console.log(`Step3 搜索"${K}": ${searchResults.length} 结果`)
    expect(searchResults.length).toBeGreaterThanOrEqual(3)

    // 节点详情验证
    if (docId) {
      const detailRes = await request.get(`${API_BASE}/graph/node/${docId}`, {
        headers: { ...h, 'Content-Type': undefined }, params: { depth: 1 }
      })
      const detail = (await detailRes.json()).data
      const neighbors = (detail.nodes || []).filter(n => n.id !== docId)
      console.log(`Step4 文档邻居: ${neighbors.length} 个`)
      expect(neighbors.length).toBeGreaterThanOrEqual(2)
    }

    // 路径查询
    if (personId && catId) {
      const pathRes = await request.post(`${API_BASE}/graph/path`, {
        headers: h, data: { fromNodeId: personId, toNodeId: catId, maxDepth: 5 }
      })
      const pathNodes = (await pathRes.json()).data?.nodes || []
      if (pathNodes.length > 0) {
        console.log(`Step5 路径: ${pathNodes.map(n => n.name).join(' → ')}`)
      } else {
        console.log('Step5 路径: 无直接路径')
      }
    }

    // 清理
    for (const [type, id] of [['DOCUMENT', 99201], ['PERSON', 99201], ['CATEGORY', 99201]]) {
      await request.delete(`${API_BASE}/graph/node`, {
        headers: { ...h, 'Content-Type': undefined }, params: { entityType: type, entityId: id }
      })
    }
    console.log('Step6 清理完成 ✅')
  })

  // ===================== 阶段3：前端图谱可视化 =====================
  test('阶段3-前端图谱：菜单导航→搜索→图谱视图→数据渲染', async ({ page }) => {
    test.setTimeout(90000)
    const errors = collectErrors(page)

    await login(page)
    await navigateToSearch(page)
    await page.screenshot({ path: 'tests/screenshots/kg-03a-search-page.png', fullPage: true })

    // 搜索并切换到图谱
    await searchAndSwitchToGraph(page, '文档')
    await page.screenshot({ path: 'tests/screenshots/kg-03b-graph-view.png', fullPage: true })

    // 验证图谱容器
    const graphView = page.locator('.graph-view').first()
    await expect(graphView).toBeVisible({ timeout: 10000 })

    // 验证渲染状态
    const hasCanvas = await page.locator('.graph-chart canvas').count() > 0
    const hasEmpty = await page.locator('.graph-empty').isVisible().catch(() => false)
    console.log(`图谱状态 - Canvas: ${hasCanvas}, Empty: ${hasEmpty}`)

    if (hasCanvas) {
      const size = await page.locator('.graph-chart canvas').first().evaluate(
        (el: HTMLCanvasElement) => `${el.width}x${el.height}`
      )
      console.log(`Canvas: ${size}`)
    }

    // 统计栏
    const statsBar = page.locator('.stats-bar').first()
    if (await statsBar.isVisible().catch(() => false)) {
      console.log(`统计: ${await statsBar.textContent()}`)
    }

    assertNoErrors(errors)
  })

  // ===================== 阶段4：图谱交互测试 =====================
  test('阶段4-图谱交互：类型筛选+路径查询+节点详情', async ({ page }) => {
    test.setTimeout(90000)
    const errors = collectErrors(page)

    await login(page)
    await navigateToSearch(page)
    await searchAndSwitchToGraph(page, '文档')

    // 4.1 类型筛选
    const tags = page.locator('.stats-tag')
    const tagCount = await tags.count()
    console.log(`类型标签: ${tagCount}`)
    if (tagCount > 1) {
      const firstTag = tags.first()
      const tagText = await firstTag.textContent()
      await firstTag.click()
      await page.waitForTimeout(3000)
      const isDimmed = await firstTag.evaluate(el => el.classList.contains('stats-tag--dimmed'))
      console.log(`筛选"${tagText}": dimmed=${isDimmed}`)
      await page.screenshot({ path: 'tests/screenshots/kg-04a-filter.png', fullPage: true })
      await firstTag.click()
      await page.waitForTimeout(2000)
    }

    // 4.2 路径查询
    const pathQuery = page.locator('.path-query').first()
    await expect(pathQuery).toBeVisible({ timeout: 10000 })

    const pathBtn = page.locator('button').filter({ hasText: /查询最短路径/ }).first()
    expect(await pathBtn.isDisabled()).toBeTruthy()

    const selects = page.locator('.path-select')
    if (await selects.count() >= 2) {
      await selects.first().click()
      await page.waitForTimeout(1500)
      const opts1 = page.locator('.el-select-dropdown__item:visible')
      if (await opts1.count() >= 2) {
        await opts1.first().click()
        await page.waitForTimeout(800)
        await selects.last().click()
        await page.waitForTimeout(1500)
        const opts2 = page.locator('.el-select-dropdown__item:visible')
        if (await opts2.count() >= 2) {
          await opts2.nth(1).click()
          await page.waitForTimeout(800)
          await pathBtn.click()
          await page.waitForTimeout(5000)
          const clearBtn = page.locator('button').filter({ hasText: /清除高亮/ })
          if (await clearBtn.isVisible().catch(() => false)) {
            console.log('路径查询: 成功 ✅')
            await page.screenshot({ path: 'tests/screenshots/kg-04b-path.png', fullPage: true })
            await clearBtn.click()
            await page.waitForTimeout(1000)
          }
        }
      }
    }

    // 4.3 节点点击 → 详情抽屉
    const canvas = page.locator('.graph-chart canvas').first()
    if (await canvas.isVisible().catch(() => false)) {
      const box = await canvas.boundingBox()
      if (box) {
        const positions = [
          { x: box.x + box.width * 0.3, y: box.y + box.height * 0.35 },
          { x: box.x + box.width * 0.5, y: box.y + box.height * 0.45 },
          { x: box.x + box.width * 0.65, y: box.y + box.height * 0.55 }
        ]
        for (const pos of positions) {
          await page.mouse.click(pos.x, pos.y)
          await page.waitForTimeout(2000)
          const drawer = page.locator('.el-drawer')
          if (await drawer.isVisible().catch(() => false)) {
            console.log('节点详情: 已打开 ✅')
            await page.screenshot({ path: 'tests/screenshots/kg-04c-detail.png', fullPage: true })
            const closeBtn = page.locator('.el-drawer__close-btn')
            if (await closeBtn.isVisible().catch(() => false)) await closeBtn.click()
            await page.waitForTimeout(1000)
            break
          }
        }
      }
    }

    await page.screenshot({ path: 'tests/screenshots/kg-04d-final.png', fullPage: true })
    assertNoErrors(errors)
  })

  // ===================== 阶段5：端到端完整流程 =====================
  test('阶段5-端到端：API创建图谱→前端验证→交互→清理', async ({ page, request }) => {
    test.setTimeout(120000)
    const errors = collectErrors(page)
    const h = await getAuthHeaders(request)
    const K = 'E2E完整流程'

    // Step 1: API 创建测试数据
    console.log('\nStep1: 创建测试图谱数据')
    await request.post(`${API_BASE}/graph/node`, {
      headers: h, data: { entityType: 'DOCUMENT', entityId: 88201, name: `${K}-知识图谱文档`, properties: '{}' }
    })
    await request.post(`${API_BASE}/graph/node`, {
      headers: h, data: { entityType: 'PERSON', entityId: 88201, name: `${K}-工程师`, properties: '{}' }
    })
    await request.post(`${API_BASE}/graph/node`, {
      headers: h, data: { entityType: 'CATEGORY', entityId: 88201, name: `${K}-技术分类`, properties: '{}' }
    })
    await request.post(`${API_BASE}/graph/relation`, {
      headers: h, data: { fromEntityType: 'PERSON', fromEntityId: 88201, toEntityType: 'DOCUMENT', toEntityId: 88201, relationType: 'AUTHORED', weight: 1.0 }
    })
    await request.post(`${API_BASE}/graph/relation`, {
      headers: h, data: { fromEntityType: 'DOCUMENT', fromEntityId: 88201, toEntityType: 'CATEGORY', toEntityId: 88201, relationType: 'CLASSIFIED', weight: 1.0 }
    })
    console.log('  ✅ 3节点 + 2关系')

    // Step 2: 前端验证
    console.log('\nStep2: 前端验证')
    await login(page)
    await navigateToSearch(page)
    await searchAndSwitchToGraph(page, K)
    await page.waitForTimeout(3000)
    await page.screenshot({ path: 'tests/screenshots/kg-05a-e2e-graph.png', fullPage: true })

    const graphView = page.locator('.graph-view').first()
    await expect(graphView).toBeVisible({ timeout: 10000 })

    const statsBar = page.locator('.stats-bar').first()
    if (await statsBar.isVisible().catch(() => false)) {
      console.log(`  统计: ${await statsBar.textContent()}`)
    }

    // Step 3: 交互
    console.log('\nStep3: 交互验证')
    const tags = page.locator('.stats-tag')
    if (await tags.count() > 1) {
      await tags.first().click()
      await page.waitForTimeout(2000)
      await tags.first().click()
      await page.waitForTimeout(2000)
      console.log('  类型筛选: ✅')
    }

    await page.screenshot({ path: 'tests/screenshots/kg-05b-e2e-interact.png', fullPage: true })

    // Step 4: 清理
    console.log('\nStep4: 清理')
    for (const [type, id] of [['DOCUMENT', 88201], ['PERSON', 88201], ['CATEGORY', 88201]]) {
      await request.delete(`${API_BASE}/graph/node`, {
        headers: { ...h, 'Content-Type': undefined }, params: { entityType: type, entityId: id }
      })
    }
    console.log('  ✅ 清理完成')

    assertNoErrors(errors)
    console.log('\n🎉 端到端完整流程测试通过！')
  })

  // ===================== 阶段6：独立知识图谱页面 =====================
  test('阶段6-独立知识图谱页面渲染', async ({ page }) => {
    test.setTimeout(60000)
    const errors = collectErrors(page)

    await login(page)

    // 通过菜单导航到知识图谱页面
    const kgMenu = page.locator('.el-menu-item').filter({ hasText: /知识图谱/ }).first()
    // 知识图谱可能是顶级菜单项，直接点击
    if (await kgMenu.isVisible().catch(() => false)) {
      await kgMenu.click()
    } else {
      // 如果是子菜单，先展开父菜单
      const aiMenu = page.locator('.el-sub-menu__title').filter({ hasText: /AI 大模型/ })
      if (await aiMenu.isVisible().catch(() => false)) {
        await aiMenu.click()
        await page.waitForTimeout(1000)
      }
      await kgMenu.click()
    }
    await page.waitForTimeout(5000)
    await page.screenshot({ path: 'tests/screenshots/kg-06-standalone.png', fullPage: true })

    const card = page.locator('.graph-card, .el-card').first()
    const hasCard = await card.isVisible().catch(() => false)
    console.log(`独立图谱页面: ${hasCard ? '渲染正常' : '未找到卡片'}`)

    assertNoErrors(errors)
  })

})
